package com.capeops.engine
import com.capeops.engine.model.*
import com.capeops.data.SeedDatabase
import kotlin.math.*
object ShiftSimulator {
 private fun random(s: ShiftState): Pair<ShiftState,Double> { val n=(s.random*1664525L+1013904223L) and 0xffffffffL;return s.copy(random=n) to (n.toDouble()/4294967296.0) }
 fun prepareDice(state: ShiftState,mission: Mission,choiceIndex: Int?=null): ShiftState {
  if(state.pendingDice!=null)return state
  var s=state;var m=mission
  if(choiceIndex==null && !m.rageChecked){
   m=m.copy(rageChecked=true);s=s.copy(missions=s.missions.map{if(it.config.id==m.config.id)m else it})
   val titan=s.heroes.firstOrNull{it.id=="hero_titan_rex" && it.id in m.squad}
   val partners=s.heroes.filter{it.id in m.squad && it.id!=titan?.id && "perk_invulnerable" !in it.perks}
   if(titan!=null && partners.isNotEmpty() && !(m.config.cityZone==CityZone.FINANCIAL && m.config.boss==null)){
    val(next,roll)=random(s);s=next
    if(roll<.2){
     val target=partners[((roll/.2)*partners.size).toInt().coerceAtMost(partners.lastIndex)]
     s=s.copy(assistantArt="system_titan_loss_of_control",assistantNotice="Ассистент: Титан Рекс потерял контроль и травмировал ${target.name}. Пострадавший эвакуирован. Рекс просит прощения; оставшиеся продолжают операцию.",heroes=s.heroes.map{if(it.id==target.id)it.copy(statuses=it.statuses+HeroStatus.INJURED,deployment=DeploymentState.BENCHED,timer=0.0)else it})
     m=m.copy(squad=m.squad-target.id,incomingSquad=m.incomingSquad-target.id);s=s.copy(missions=s.missions.map{if(it.config.id==m.config.id)m else it})
    }
   }
  }
  val squad=s.heroes.filter{it.id in m.squad}
  if(squad.isEmpty())return finish(s,m,false,injuryAllowed=false)
  val choice=choiceIndex?.let{(m.dilemma?:SeedDatabase.legacyDilemma(m.config.id)).choices.getOrNull(it)}
  val pair=choice?.let{DiceMath.dilemma(squad,config(m),it,s.hq,s.agencyLevels)}
  val forecast=pair?.first?:DiceMath.forecast(squad,config(m),s.pairs,s.hq,m.dilemmaMod<0,s.day,s.mode,agency=s.agencyLevels)
  val automatic=pair?.second?:forecast.guaranteed
  val count=if(forecast.advantage==0)1 else 2
  val faces=mutableListOf<Int>()
  if(!automatic)repeat(count){val(next,roll)=random(s);s=next;faces+=1+(roll*20).toInt()}
  if(m.config.id=="tutorial_02" && choiceIndex==null){faces.clear();faces+=12}
  val face=if(automatic)20 else if(forecast.advantage<0)faces.min()else faces.max()
  return s.copy(pendingDice=DiceCheck(m.config.id,faces,face,forecast.modifier,forecast.dc,forecast.advantage,choiceIndex,automatic,lines=forecast.lines))
 }
 fun rerollDice(s: ShiftState): ShiftState {
  val check=s.pendingDice?:return s
  if(s.inspiration<=0 || check.rerolled || check.automatic || check.presentationRemaining>1.5 || check.presentationRemaining<=0)return s
  val m=s.missions.firstOrNull{it.config.id==check.missionId}?:return s
  val regenerated=prepareDice(s.copy(pendingDice=null),m,check.choiceIndex)
  return regenerated.copy(inspiration=s.inspiration-1,pendingDice=regenerated.pendingDice?.copy(rerolled=true))
 }
 fun resolveDice(state: ShiftState): ShiftState {
  val check=state.pendingDice?:return state
  val m=state.missions.firstOrNull{it.config.id==check.missionId}?:return state.copy(pendingDice=null)
  val degree=DiceMath.result(check)
  val success=degree in setOf(DiceOutcome.SUCCESS,DiceOutcome.CRITICAL_SUCCESS)
  var s=state.copy(pendingDice=null)
  if(check.choiceIndex!=null){
   val c=(m.dilemma?:SeedDatabase.legacyDilemma(m.config.id)).choices.getOrNull(check.choiceIndex)?:return s
   val candidates=s.heroes.filter{it.id in m.squad && "perk_invulnerable" !in it.perks}
   var injured: String?=null
   if(!success && (degree in setOf(DiceOutcome.FAILURE,DiceOutcome.CRITICAL_FAILURE)) && !m.config.powers.bastion && candidates.isNotEmpty()){
    val(next,roll)=random(s);s=next;val candidate=candidates[(roll*candidates.size).toInt()]
    if(roll<DistrictBalance.injury(config(m),candidate,degree==DiceOutcome.CRITICAL_FAILURE))injured=candidate.id
   }
   s=s.copy(pendingDilemma=s.dilemmaQueue.firstOrNull(),dilemmaQueue=s.dilemmaQueue.drop(1),
    events=s.events+ShiftEvent(s.elapsed,ShiftEventType.DILEMMA_RESOLVED,m.config.id,config(m).title,m.squad,m.stage,choiceTitle=c.title,checkPassed=success,injuredHeroId=injured,dice=check,diceOutcome=degree),
    missions=s.missions.map{if(it.config.id==m.config.id)it.copy(dilemmaMod=if(success)0.0 else -1.0,squad=it.squad.filterNot{h->h==injured},incomingSquad=it.incomingSquad.filterNot{h->h==injured})else it},
    heroes=s.heroes.map{if(it.id==injured)it.copy(statuses=it.statuses+HeroStatus.INJURED,deployment=DeploymentState.BENCHED,timer=0.0)else it})
   if(s.missions.first{it.config.id==m.config.id}.squad.isEmpty())s=finish(s,s.missions.first{it.config.id==m.config.id},false,injuryAllowed=false)
   return s
  }
  if((success || degree==DiceOutcome.PARTIAL_SUCCESS) && m.stage==1 && m.config.chain!=null){
   val next=m.copy(stage=2,state=MissionState.STAGE2_WAIT,remaining=m.config.chain.wait,dilemmaChecked=m.config.boss!=null,dilemma=m.config.boss?.let{SeedDatabase.bossDilemma(it)},dilemmaMod=if(degree==DiceOutcome.PARTIAL_SUCCESS)-1.0 else 0.0)
   s=s.copy(heroes=s.heroes.map{if(degree==DiceOutcome.PARTIAL_SUCCESS && it.id in m.squad && "perk_stress_proof" !in it.perks)it.copy(stress=(HeroMissionRules.stress(it)+1).coerceAtMost(3),statuses=it.statuses+HeroStatus.STRESSED)else it},missions=s.missions.map{if(it.config.id==m.config.id)next else it},events=s.events+ShiftEvent(s.elapsed,ShiftEventType.STAGE_COMPLETED,m.config.id,config(m).title,m.squad,m.stage,dice=check,diceOutcome=degree))
   if(m.config.boss!=null)s=if(s.pendingDilemma==null)s.copy(pendingDilemma=m.config.id)else s.copy(dilemmaQueue=s.dilemmaQueue+m.config.id)
   return s
  }
  val resolved=finish(s,m,success,reason=if(success || degree==DiceOutcome.PARTIAL_SUCCESS)null else ResolutionReason.ROLL_FAILED,successPercent=if(check.automatic)100 else DiceMath.probability(check.modifier,check.dc,check.advantage).times(100).roundToInt(),successRoll=if(check.automatic)null else check.face.toDouble(),dice=check)
  return if(m.config.id=="tutorial_01")resolved.copy(missions=resolved.missions.map{if(it.config.id=="tutorial_02")it.copy(spawnAt=minOf(it.spawnAt,resolved.elapsed+2.0))else it})else resolved
 }
 /** Successful phase transitions are informational; surviving crew continues automatically. */
 fun autoContinueStages(state: ShiftState): ShiftState {
  var s=state
  val check=s.pendingDice
  val mission=check?.let{c->s.missions.firstOrNull{it.config.id==c.missionId}}
  if(check!=null && check.choiceIndex==null && mission?.stage==1 && mission.config.chain!=null && DiceMath.result(check) in setOf(DiceOutcome.SUCCESS,DiceOutcome.CRITICAL_SUCCESS,DiceOutcome.PARTIAL_SUCCESS))s=resolveDice(s)
  if(s.finished || s.pendingDice!=null || s.pendingDilemma!=null || s.assistantNotice!=null)return s
  s.missions.filter{it.state==MissionState.STAGE2_WAIT}.forEach{m->s=dispatch(s,m.config.id,emptyList())}
  return s
 }
 fun start(c: CampaignState): ShiftState {
 require(c.active.isNotEmpty() && c.active.distinct().size==c.active.size && c.active.size<=5 && c.active.all{id->c.roster.any{it.id==id}}) { "На смену нужно выбрать от 1 до 5 героев" }
 val hs=c.active.map{id->c.roster.first{it.id==id}}.map{it.copy(statuses=it.statuses-HeroStatus.FATIGUED,deployment=if(HeroStatus.INJURED in it.statuses)DeploymentState.BENCHED else DeploymentState.READY,timer=0.0,consecutive=0,signatureUsed=false,signatureUses=0,deploymentsToday=0,fatigue=0,intercepted=false)}
 val plan=PacingDirector.plan(c,hs)
 return ShiftState(hs,plan.calls,duration=plan.duration,intakeEndsAt=plan.intakeEndsAt,pacingVersion=1,defeatedDistrictBosses=c.defeatedDistrictBosses,rulesVersion=3,day=c.day,mode=c.mode,inspiration=DiceMath.configuration.inspirationCharges+c.inspirationBonus,cityReputation=CityProgress.peak(c),opening=ShiftOpening(c.cash,c.reputation,c.safety),cash=c.cash,reputation=c.reputation,safety=c.safety,pairs=c.pairs,reputationFactor=if(c.mode==Mode.ENDLESS)Math.pow(1.5,((c.day-1)/9).toDouble()) else 1.0,random=c.day.toLong()*917,hq=if(AgencyEngine.levels(c).isNotEmpty())"standard" else c.hq,dispatcher=if(AgencyEngine.levels(c).isNotEmpty())c.dispatcher-setOf("helicopters","negotiator")else c.dispatcher,agencyLevels=AgencyEngine.levels(c),agencyFunding=false,economyVersion=2,bossIntel=c.bossIntel,lastInterceptionDay=c.lastInterceptionDay,awaitingBoss=if(c.isDemo)c.day>=3 else BossFlow.enraged(c),bossRepTargets=c.bossRepTargets,cheatUnlocks=c.cheatUnlocks,cheatZone=c.cheatZone,isDemo=c.isDemo,headquartersLevel=AgencyEngine.hqLevel(c))
 }
 fun config(m: Mission)=MissionMath.stage(m.config,m.stage)
 fun dispatch(s: ShiftState,id: String,ids: List<String>): ShiftState {
 val m=s.missions.find{it.config.id==id}?:return s
 if(s.finished || s.pendingDilemma!=null || s.pendingDice!=null || s.assistantNotice!=null || (s.elapsed>=s.duration && m.state==MissionState.WAITING) || m.spawnAt>s.elapsed || m.remaining<=0.0 || m.state !in listOf(MissionState.WAITING,MissionState.STAGE2_WAIT))return s
 if(m.state==MissionState.STAGE2_WAIT && ids.any{it !in m.squad})return s
 val onSite=m.squad.filter{id->s.heroes.any{it.id==id && HeroStatus.INJURED !in it.statuses}}
 val merged=(onSite+ids).distinct();if(merged.isEmpty()||merged.size>m.config.maxSlots)return s
 if(merged.any{id->s.heroes.none{it.id==id && HeroStatus.INJURED !in it.statuses}})return s
 val new=merged.filter{it !in m.squad}
 if(new.any{k->s.heroes.none{it.id==k && HeroRules.deployable(it)}})return s
 if(new.any{k->HeroMissionRules.blocked(s.heroes.first{it.id==k},m.config)!=null})return s
 var rng=s
 for(k in new){val h=s.heroes.first{it.id==k};val chance=HeroMissionRules.refusal(h)
   if(chance>0){val(next,roll)=random(rng);rng=next
     if(roll<chance)return rng.copy(assistantArt="system_hero_refusal",assistantNotice="${h.name} отказывается от выезда: усталость ${h.fatigue}%. Герой отправлен отдыхать на 45 секунд. Остальной отряд не отправлен.",events=rng.events+ShiftEvent(s.elapsed,ShiftEventType.HERO_REFUSED,id,h.name,listOf(h.id)),heroes=s.heroes.map{if(it.id==k)it.copy(deployment=DeploymentState.RESTING,timer=45.0)else it})
   }
 }
 val squad=s.heroes.filter{it.id in merged}
 val conflict=!HeroRules.hasLux(squad) && squad.any{it.temperament==Temperament.SKEPTIC}&&squad.any{it.temperament==Temperament.BERSERKER}
 val flight=if(new.isEmpty())0.0 else TravelMath.duration(squad.filter{it.id in new},m.config.district,s.hq,s.dispatcher,m.config,s.agencyLevels)
 val updated=m.copy(squad=merged,incomingSquad=new,flightDuration=flight,state=if(flight==0.0)MissionState.EXECUTING else MissionState.EN_ROUTE,remaining=if(flight==0.0)config(m).execution else flight)
 return rng.copy(events=s.events+ShiftEvent(s.elapsed,ShiftEventType.DISPATCHED,id,config(m).title,merged,m.stage,duration=flight),missions=s.missions.map{if(it==m)updated else it},heroes=s.heroes.map{h->if(h.id in m.squad && h.id !in merged)h.copy(deployment=DeploymentState.BENCHED,timer=0.0)else if(h.id in merged)h.copy(stress=if(s.rulesVersion>=3 && h.id in new && conflict && h.temperament in setOf(Temperament.SKEPTIC,Temperament.BERSERKER) && "perk_stress_proof" !in h.perks)(HeroMissionRules.stress(h)+1).coerceAtMost(3)else h.stress,fatigue=if(s.rulesVersion>=3 && h.id in new)(h.fatigue+HeroMissionRules.fatigueCost(h,s.agencyLevels)).coerceAtMost(100)else h.fatigue,deploymentsToday=h.deploymentsToday+if(h.id in new)1 else 0,deployment=if(flight==0.0 || h.id !in new)DeploymentState.EXECUTING else DeploymentState.EN_ROUTE,timer=updated.remaining,statuses=if(conflict && h.temperament in listOf(Temperament.SKEPTIC,Temperament.BERSERKER) && "perk_stress_proof" !in h.perks)h.statuses+HeroStatus.STRESSED else h.statuses)else h})
 }
 fun rest(s: ShiftState,id: String): ShiftState {
 val h=s.heroes.find{it.id==id && HeroRules.deployable(it) && (HeroStatus.FATIGUED in it.statuses || it.fatigue>0)}?:return s
 if(s.finished)return s
 val duration=(if("perk_quick_recovery" in h.perks)22.5 else 45.0)*AgencyEngine.rest(s.agencyLevels)
 return s.copy(events=s.events+ShiftEvent(s.elapsed,ShiftEventType.REST_STARTED,title=h.name,heroIds=listOf(id),duration=duration),
 heroes=s.heroes.map{if(it.id==id)it.copy(deployment=DeploymentState.RESTING,timer=duration)else it})
 }

 fun dilemma(s: ShiftState)=s.pendingDilemma?.let{id->s.missions.find{it.config.id==id}}?.let{it.dilemma?:SeedDatabase.legacyDilemma(it.config.id)}
 fun locked(squad: List<Hero>, c: DilemmaChoice)=DilemmaMath.locked(squad,c)
 fun choice(s: ShiftState,index: Int,forceWin: Boolean=false): ShiftState {
 val m=s.missions.find{it.config.id==s.pendingDilemma}?:return s
 val c=dilemma(s)?.choices?.getOrNull(index)?:return s
 val squad=s.heroes.filter{it.id in m.squad};if(!forceWin && locked(squad,c))return s
 if(s.rulesVersion>=3 && !forceWin)return prepareDice(s,m,index)
 val pass=forceWin || DilemmaMath.assess(squad,config(m),c,s.pairs,s.hq).passes
 val vulnerable=squad.filter{"perk_invulnerable" !in it.perks};val (rng,roll)=random(s)
 val injured=if(!pass && c.force && !m.config.powers.bastion && vulnerable.isNotEmpty())vulnerable[(roll*vulnerable.size).toInt()].id else null
 var resolved=rng.copy(events=s.events+ShiftEvent(s.elapsed,ShiftEventType.DILEMMA_RESOLVED,m.config.id,config(m).title,m.squad,m.stage,choiceTitle=c.title,checkPassed=pass,probabilityMod=if(pass)c.successMod else c.failureMod,injuredHeroId=injured),pendingDilemma=s.dilemmaQueue.firstOrNull(),dilemmaQueue=s.dilemmaQueue.drop(1),missions=rng.missions.map{if(it==m)it.copy(dilemmaMod=it.dilemmaMod+if(pass)c.successMod else c.failureMod)else it},heroes=rng.heroes.map{h->if(!pass && h.id in m.squad)h.copy(statuses=h.statuses+(if("perk_stress_proof" !in h.perks)setOf(HeroStatus.STRESSED)else emptySet())+(if(h.id==injured)setOf(HeroStatus.INJURED)else emptySet()))else h})
 if(injured!=null){
    val remainingSquad=m.squad-injured
    resolved=resolved.copy(heroes=resolved.heroes.map{if(it.id==injured)it.copy(deployment=DeploymentState.BENCHED,timer=0.0)else it},
       missions=resolved.missions.map{if(it.config.id==m.config.id)it.copy(squad=remainingSquad,incomingSquad=it.incomingSquad-injured)else it})
    if(remainingSquad.isEmpty()){
       val failed=resolved.missions.first{it.config.id==m.config.id}
       resolved=finish(resolved,failed,false,reason=ResolutionReason.SQUAD_EVACUATED,injuryAllowed=false)
    }
 }
 return resolved
 }
 private fun finish(s: ShiftState,m: Mission,success: Boolean,ignored: Boolean=false,reason: ResolutionReason?=null,successPercent: Int?=null,successRoll: Double?=null,injuryAllowed: Boolean=true,dice: DiceCheck?=null): ShiftState {
 val degree=dice?.let{DiceMath.result(it)}
 val partial=degree==DiceOutcome.PARTIAL_SUCCESS;val critical=degree==DiceOutcome.CRITICAL_SUCCESS;val fumble=degree==DiceOutcome.CRITICAL_FAILURE
 val squad=s.heroes.filter{it.id in m.squad};val pairs=s.pairs.toMutableMap()
 if(success)for(i in squad.indices)for(j in i+1 until squad.size){val k=pairKey(squad[i].id,squad[j].id);pairs[k]=(pairs[k]?:0)+1}
 val (rng,roll)=random(s);val vulnerable=squad.filter{"perk_invulnerable" !in it.perks}
 val victim=vulnerable.minByOrNull{it.stats[StatAxis.ENDURANCE]}
 val injured=if(injuryAllowed && !success && !partial && !ignored && !m.config.powers.bastion && m.config.type!=MissionType.PATROL && victim!=null && (if(s.rulesVersion>=3)roll<DistrictBalance.injury(config(m),victim.copy(stats=Stats(victim.stats.values.mapIndexed{i,v->v+AgencyEngine.stat(s.agencyLevels,StatAxis.entries[i])})),fumble)else true))if(dice!=null)victim.id else vulnerable[(roll*vulnerable.size).toInt()].id else null
 val flight=if(squad.isNotEmpty())TravelMath.duration(squad,m.config.district,s.hq,s.dispatcher,m.config,s.agencyLevels)else 0.0
 val reward=if(success || partial)(RewardMath.cash(m.config,squad,s.hq,s.agencyLevels)*(if(critical)1.5 else if(partial).5 else 1.0)).roundToInt()else 0
 val repChange=if(success || partial)(RewardMath.reputation(m.config,squad,s.reputationFactor)*(if(partial).5 else 1.0)).roundToInt()+if(critical)1 else 0 else (-3*s.reputationFactor).roundToInt()
 val nextSafety=(s.safety+if(partial)1.0 else if(success)(m.config.boss?.safetyReward?:if(dice!=null)3.0 else 2.0)+m.config.powers.safetyBonus+(if(critical)1.0 else 0.0) else if(m.config.powers.bastion)0.0 else -(if(ignored)m.config.safetyIgnore else m.config.safetyFail)*AgencyEngine.safety(s.agencyLevels)*(if("negotiator" in s.dispatcher).75 else 1.0)*(if(fumble)2.0 else 1.0)).coerceIn(0.0,100.0)
 val result=ShiftEvent(s.elapsed,if(success || partial)ShiftEventType.MISSION_SUCCEEDED else if(ignored)ShiftEventType.MISSION_IGNORED else ShiftEventType.MISSION_FAILED,
 m.config.id,config(m).title,m.squad,m.stage,reward,repChange,nextSafety-s.safety,successPercent,successRoll,reason,injuredHeroId=injured,dice=dice,diceOutcome=degree)
 val intel=if(success && m.config.intelTarget!=null)s.bossIntel+(m.config.intelTarget to ((s.bossIntel[m.config.intelTarget]?:0)+1).coerceAtMost(BossIntel.REQUIRED))else s.bossIntel
 return rng.copy(bossIntel=intel,events=s.events+result,cityReputation=maxOf(s.cityReputation,s.reputation+repChange),cash=s.cash+reward,reputation=s.reputation+repChange,safety=nextSafety,pairs=pairs,successes=s.successes+if(success)1 else 0,partials=s.partials+if(partial)1 else 0,failures=s.failures+if(success || partial)0 else 1,
 missions=s.missions.map{if(it.config.id==m.config.id)m.copy(state=if(squad.isNotEmpty())MissionState.RETURNING else if(ignored)MissionState.IGNORED else if(success || partial)MissionState.SUCCESS else MissionState.FAILED,remaining=flight,flightDuration=flight,successful=success || partial)else it},
 heroes=s.heroes.map{h->if(h.id in m.squad){var nh=h.copy(stress=if(partial && "perk_stress_proof" !in h.perks)(HeroMissionRules.stress(h)+1).coerceAtMost(3)else h.stress,fatigue=if(s.rulesVersion>=3)(h.fatigue+HeroMissionRules.fatigueCost(h,s.agencyLevels)).coerceAtMost(100)else h.fatigue,deployment=DeploymentState.RETURNING,timer=flight,statuses=h.statuses+(if(h.id==injured)setOf(HeroStatus.INJURED)else emptySet())+(if(partial && "perk_stress_proof" !in h.perks)setOf(HeroStatus.STRESSED)else emptySet()));if(success){val xp=nh.xp+10;val lv=1+xp/30;nh=nh.copy(xp=xp,level=lv,statPoints=nh.statPoints+lv-nh.level,perkPoints=nh.perkPoints+(nh.level+1..lv).count{it in listOf(3,6,9)})};nh}else h})
 }
 /** Upgrade active legacy saves to the injury exclusion rule without touching historical reports. */
 fun evacuateInjured(state: ShiftState): ShiftState {
    if(state.finished)return state
    val injured=state.heroes.filter{HeroStatus.INJURED in it.statuses}.map{it.id}.toSet()
    if(injured.isEmpty())return state
    var s=state.copy(heroes=state.heroes.map{if(it.id in injured)it.copy(deployment=DeploymentState.BENCHED,timer=0.0)else it})
    for(id in state.missions.filter{m->m.state in setOf(MissionState.EN_ROUTE,MissionState.EXECUTING,MissionState.STAGE2_WAIT) && m.squad.any{it in injured}}.map{it.config.id}){
       val m=s.missions.first{it.config.id==id}.let{it.copy(squad=it.squad.filterNot{h->h in injured},incomingSquad=it.incomingSquad.filterNot{h->h in injured})}
       s=s.copy(missions=s.missions.map{if(it.config.id==id)m else it})
       if(m.squad.isEmpty()){
          s=finish(s,m,false,reason=ResolutionReason.SQUAD_EVACUATED,injuryAllowed=false)
          val queue=s.dilemmaQueue.filter{it!=id}
          s=if(s.pendingDilemma==id)s.copy(pendingDilemma=queue.firstOrNull(),dilemmaQueue=queue.drop(1))else s.copy(dilemmaQueue=queue)
       }
    }
    return s
 }
 /** Closing early resolves every scheduled obligation once, then skips travel/rest animation. */
 fun endEarly(state: ShiftState): ShiftState {
    if(state.finished)return state
    var s=state.copy(pendingDice=null,assistantNotice=null,assistantArt=null,pendingDilemma=null,dilemmaQueue=emptyList(),waitFreezeRemaining=0.0,frozenMissionIds=emptySet())
    for(id in s.missions.map{it.config.id}){
       val m=s.missions.first{it.config.id==id}
       if(m.interception){s=s.copy(missions=s.missions.map{if(it.config.id==id)it.copy(state=MissionState.SUCCESS,remaining=0.0)else it});continue}
       // Calls that have not appeared on the map are cancelled silently. They
       // were never offered to the player and therefore are not "missed".
       if(m.spawnAt>s.elapsed){
          s=s.copy(missions=s.missions.map{if(it.config.id==id)it.copy(state=MissionState.IGNORED,remaining=0.0)else it})
          continue
       }
       if(m.state in setOf(MissionState.WAITING,MissionState.EN_ROUTE,MissionState.EXECUTING,MissionState.STAGE2_WAIT))
          s=finish(s,m,false,ignored=m.state==MissionState.WAITING,reason=ResolutionReason.DAY_ENDED_EARLY,injuryAllowed=false)
    }
    return s.copy(finished=true,endedEarly=true,missions=s.missions.map{m->if(m.state==MissionState.RETURNING)m.copy(state=if(m.successful)MissionState.SUCCESS else MissionState.FAILED,remaining=0.0)else m},
       heroes=s.heroes.map{h->h.copy(timer=0.0,intercepted=false,deployment=if(HeroStatus.INJURED in h.statuses)DeploymentState.BENCHED else DeploymentState.READY)})
 }
 fun tick(state: ShiftState,dtSeconds: Double): ShiftState {
 require(dtSeconds.isFinite()&&dtSeconds>0 && dtSeconds<=1.0)
 if(state.finished || state.pendingDilemma!=null || state.pendingDice!=null || state.assistantNotice!=null)return state
 val nextTime=state.elapsed+dtSeconds
 var s=state.copy(waitFreezeRemaining=(state.waitFreezeRemaining-dtSeconds).coerceAtLeast(0.0),frozenMissionIds=if(state.waitFreezeRemaining<=dtSeconds)emptySet()else state.frozenMissionIds,elapsed=if(abs(nextTime-state.duration)<1e-9)state.duration else if(abs(nextTime-state.intakeEndsAt)<1e-9)state.intakeEndsAt else nextTime)
 s=s.copy(events=s.events+s.heroes.filter{it.deployment==DeploymentState.RESTING && it.timer<=dtSeconds+1e-9}.map{ShiftEvent(s.elapsed,ShiftEventType.REST_COMPLETED,title=it.name,heroIds=listOf(it.id))},heroes=s.heroes.map{h->if(h.deployment==DeploymentState.RESTING){val t=(h.timer-dtSeconds).let{if(it<1e-9)0.0 else it};h.copy(timer=t,deployment=if(t==0.0)DeploymentState.READY else h.deployment,statuses=if(t==0.0)h.statuses-HeroStatus.FATIGUED else h.statuses,fatigue=if(t==0.0)(h.fatigue-60).coerceAtLeast(0)else h.fatigue,consecutive=if(t==0.0)0 else h.consecutive)}else h})
 // Scheduled records are not visible until spawnAt. Enforce queue after revealing this tick's arrivals.
 var waiting=s.missions.filter{it.spawnAt<=s.elapsed && it.state==MissionState.WAITING}.sortedBy{it.spawnAt}
 while(waiting.size>CityProgress.queueLimit(s)){s=finish(s,waiting.first(),false,true,ResolutionReason.QUEUE_OVERFLOW);waiting=waiting.drop(1)}
 for(id in s.missions.map{it.config.id}){
 var m=s.missions.first{it.config.id==id};if(m.spawnAt>s.elapsed)continue
 if(m.interception){
  val remaining=(m.remaining-dtSeconds).coerceAtLeast(0.0)
  val ended=remaining<=1e-8
  s=s.copy(missions=s.missions.map{if(it.config.id==id)it.copy(remaining=if(ended)0.0 else remaining,state=if(ended)MissionState.SUCCESS else MissionState.EXECUTING)else it},
   heroes=s.heroes.map{if(it.id in m.squad)it.copy(intercepted=!ended,deployment=if(ended)DeploymentState.READY else DeploymentState.EXECUTING,timer=if(ended)0.0 else remaining)else it},
   events=if(ended)s.events+ShiftEvent(s.elapsed,ShiftEventType.RETURNED,id,"Герой вырвался из схватки",m.squad)else s.events)
  continue
 }

 if(m.state in listOf(MissionState.SUCCESS,MissionState.FAILED,MissionState.IGNORED))continue
 if(m.state==MissionState.WAITING && s.elapsed>=s.duration){s=finish(s,m,false,true,ResolutionReason.SHIFT_ENDED);continue}
 val step=if(m.spawnAt>state.elapsed)(s.elapsed-m.spawnAt).coerceAtMost(dtSeconds)else dtSeconds
 val waitStep=if(m.state in setOf(MissionState.WAITING,MissionState.STAGE2_WAIT) && id in state.frozenMissionIds)(step-state.waitFreezeRemaining.coerceAtMost(step)).coerceAtLeast(0.0)else step
 if(s.rulesVersion>=3 && !s.isBossEncounter && !s.interceptionUsed && s.day>=3 && s.day-s.lastInterceptionDay>=3 && !m.interceptionChecked && m.state==MissionState.EN_ROUTE && m.stage==1 && m.remaining<=(m.flightDuration?:m.remaining)*.55 && m.squad.isNotEmpty()){
    val(rng,hiddenRoll)=random(s)
    val hiddenD20=1+(hiddenRoll*20).toInt()
    m=m.copy(interceptionChecked=true)
    s=rng.copy(missions=rng.missions.map{if(it.config.id==id)m else it})
    if(InterceptionRules.intercepted(hiddenD20)){
     val(villainRng,villainRoll)=random(s)
     val local=com.capeops.data.VoidLeague.get(m.config.cityZone?:BossFlow.current(s.defeatedDistrictBosses)).villain
     val villain=if(villainRoll<.35 && (m.config.cityZone?:BossFlow.current(s.defeatedDistrictBosses)) !in s.defeatedDistrictBosses)local else local.copy(id="local_bandits",name="Бандиты района")
     val originalCrew=m.squad
     val crewName=s.heroes.filter{it.id in originalCrew}.joinToString{it.name}
     val destination=m.config.id
     val responseTime=maxOf(15.0,m.config.wait-(s.elapsed-m.spawnAt))
     m=m.copy(spawnAt=s.elapsed,state=MissionState.WAITING,squad=emptyList(),incomingSquad=emptyList(),remaining=responseTime,flightDuration=null,interceptionChecked=false)
     val fightId="intercept_${destination}_${s.events.size}"
     val fightConfig=m.config.copy(id=fightId,title="Схватка: ${villain.name}",type=MissionType.BOSS_VILLAIN,boss=villain,chain=null,execution=45.0,wait=45.0,cash=0,reputation=0,safetyFail=0.0,safetyIgnore=0.0,briefing="Отряд удерживает противника. Исходный вызов ждёт замену.")
     val fight=Mission(fightConfig,s.elapsed,MissionState.EXECUTING,remaining=45.0,squad=originalCrew,dilemmaChecked=true,rageChecked=true,interceptionChecked=true,interception=true,interceptionTarget=destination)
     s=villainRng.copy(interceptionUsed=true,assistantArt="system_villain_interception",assistantNotice="${villain.name}: перехвачен весь отряд — $crewName. На карте появилась отдельная схватка. Все участники заняты на 45 секунд. Исходный вызов доступен: отправьте другой отряд.",
      heroes=s.heroes.map{if(it.id in originalCrew)it.copy(deployment=DeploymentState.EXECUTING,timer=45.0,intercepted=true,fatigue=(it.fatigue+10).coerceAtMost(100))else it},
      events=s.events+ShiftEvent(s.elapsed,ShiftEventType.HERO_INTERCEPTED,fightId,villain.name,originalCrew),missions=s.missions.map{if(it.config.id==id)m else it}+fight)
     return s
    }
 }

 val old=m.remaining;m=m.copy(remaining=(m.remaining-waitStep).let{if(it<1e-9)0.0 else it})
 s=s.copy(missions=s.missions.map{if(it.config.id==id)m else it})
 if(m.state==MissionState.WAITING && m.remaining==0.0){s=finish(s,m,false,true,ResolutionReason.WAIT_TIMEOUT);continue}
 if(m.state==MissionState.STAGE2_WAIT && m.remaining==0.0){s=finish(s,m,false,reason=ResolutionReason.STAGE2_TIMEOUT);continue}
 if(m.state==MissionState.EN_ROUTE && m.remaining==0.0){s=s.copy(events=s.events+ShiftEvent(s.elapsed,ShiftEventType.ARRIVED,m.config.id,config(m).title,if(m.incomingSquad.isEmpty())m.squad else m.incomingSquad,m.stage));m=m.copy(state=MissionState.EXECUTING,remaining=config(m).execution,incomingSquad=emptyList());s=s.copy(missions=s.missions.map{if(it.config.id==id)m else it})}
 if(m.state==MissionState.EXECUTING && !m.dilemmaChecked && old>config(m).execution*.5 && m.remaining<=config(m).execution*.5){val(rng,roll)=random(s);m=m.copy(dilemmaChecked=true,dilemma=if(m.config.id.startsWith("demo_") || roll<.4)DemoRules.dilemmaFor(m.config)?:SeedDatabase.dilemmaFor(config(m))else m.dilemma);s=rng.copy(missions=rng.missions.map{if(it.config.id==id)m else it},pendingDilemma=if((m.config.id.startsWith("demo_") || roll<.4) && rng.pendingDilemma==null)id else rng.pendingDilemma,dilemmaQueue=if((m.config.id.startsWith("demo_") || roll<.4) && rng.pendingDilemma!=null)rng.dilemmaQueue+id else rng.dilemmaQueue)}
 if(m.state==MissionState.EXECUTING && m.remaining==0.0){
 if(s.rulesVersion>=3){
  if(s.pendingDice==null)s=prepareDice(s,m)
  val crew=s.missions.first{it.config.id==id}.squad
  s=s.copy(heroes=s.heroes.map{if(it.id in crew)it.copy(timer=0.0)else it})
  continue
 }
 val squad=s.heroes.filter{it.id in m.squad};val(rng,roll)=random(s);s=rng
 val percent=RadarMath.calculate(squad,config(m),s.pairs,s.hq,m.dilemmaMod,s.agencyLevels).percent
 var pass=roll*100<percent
 var rewound=false
 val chronos=squad.firstOrNull{it.id=="hero_chronos_rex" && (!it.signatureUsed || m.config.powers.rewindArmed)}
 if(!pass && chronos!=null){pass=true;rewound=true;m=m.copy(config=m.config.copy(powers=m.config.powers.copy(rewindArmed=false)));s=s.copy(missions=s.missions.map{if(it.config.id==m.config.id)m else it},heroes=s.heroes.map{if(it.id==chronos.id)it.copy(signatureUsed=true)else it},events=s.events+ShiftEvent(s.elapsed,ShiftEventType.SIGNATURE_USED,m.config.id,"Петля Времени",listOf(chronos.id),m.stage,successPercent=percent,roll=roll*100))}

 if(pass && m.stage==1 && m.config.chain!=null){s=s.copy(events=s.events+ShiftEvent(s.elapsed,ShiftEventType.STAGE_COMPLETED,m.config.id,config(m).title,m.squad,m.stage,successPercent=percent,roll=roll*100));m=m.copy(stage=2,state=MissionState.STAGE2_WAIT,remaining=m.config.chain.wait,dilemmaChecked=m.config.boss!=null,dilemma=m.config.boss?.let{SeedDatabase.bossDilemma(it)},dilemmaMod=0.0);s=s.copy(missions=s.missions.map{if(it.config.id==id)m else it});if(m.config.boss!=null)s=if(s.pendingDilemma==null)s.copy(pendingDilemma=id)else s.copy(dilemmaQueue=s.dilemmaQueue+id)}else {s=finish(s,m,pass,reason=if(rewound)ResolutionReason.CHRONO_REWIND else if(pass)null else ResolutionReason.ROLL_FAILED,successPercent=if(rewound)100 else percent,successRoll=roll*100);m=s.missions.first{it.config.id==id}}
 }
 if(m.state==MissionState.RETURNING && m.remaining==0.0){s=s.copy(events=s.events+ShiftEvent(s.elapsed,ShiftEventType.RETURNED,m.config.id,config(m).title,m.squad,m.stage),heroes=s.heroes.map{h->if(h.id in m.squad){val n=h.consecutive+1;h.copy(deployment=if(HeroStatus.INJURED in h.statuses)DeploymentState.BENCHED else DeploymentState.READY,timer=0.0,consecutive=n,statuses=if(h.fatigue>=40 || n>=HeroRules.fatigueLimit(h))h.statuses+HeroStatus.FATIGUED else h.statuses)}else h},missions=s.missions.map{if(it.config.id==id)m.copy(state=if(m.successful)MissionState.SUCCESS else MissionState.FAILED)else it})}
 else if(m.squad.isNotEmpty()) {val dep=when(m.state){MissionState.EN_ROUTE->DeploymentState.EN_ROUTE;MissionState.RETURNING->DeploymentState.RETURNING;else->DeploymentState.EXECUTING};s=s.copy(heroes=s.heroes.map{if(it.id in m.squad)it.copy(deployment=if(dep==DeploymentState.EN_ROUTE && m.incomingSquad.isNotEmpty() && it.id !in m.incomingSquad)DeploymentState.EXECUTING else dep,timer=m.remaining)else it})}
 }
 if(CityProgress.unlocked(s).size>CityProgress.unlocked(state).size)s=s.copy(missions=s.missions.map{m->if(m.config.cityZone!=null && m.spawnAt>s.elapsed && m.state==MissionState.WAITING)CityProgress.assign(listOf(m),CityProgress.peak(s),if(s.rulesVersion>=3)s.defeatedDistrictBosses else null).first()else m})
 return s.copy(finished=!s.awaitingBoss && ((s.isDemo && s.day==0 && s.missions.all{it.state in setOf(MissionState.SUCCESS,MissionState.FAILED,MissionState.IGNORED)}) || s.elapsed>=s.duration || (s.pacingVersion>=1 && s.elapsed>=s.intakeEndsAt)) && s.missions.none{it.state in listOf(MissionState.EN_ROUTE,MissionState.EXECUTING,MissionState.STAGE2_WAIT,MissionState.RETURNING) || (it.state==MissionState.WAITING && it.spawnAt>s.elapsed) || it.state==MissionState.WAITING})
 }
}
object CampaignEngine {
 fun hasProgress(c: CampaignState,hasShift: Boolean): Boolean {
 val initial=initial()
 return (c.outcome!=Outcome.PLAYING || c.bossHistory.isNotEmpty() || hasShift || c.day>1 || c.cash!=initial.cash || c.reputation!=0 || c.safety!=initial.safety || c.debtDays!=0 || c.roster!=initial.roster || c.active!=initial.active || c.capacity!=initial.capacity || c.pairs.isNotEmpty())
 }

 fun continueAfterLegacyEarlyDefeat(c: CampaignState)=if(c.outcome!=Outcome.PLAYING && c.manualClosures<3)c.copy(outcome=Outcome.PLAYING,milestoneDay=c.milestoneDay?:if(c.outcome==Outcome.VICTORY || c.reputation>=250)c.day else null)else c
 fun initial()=CampaignState(territoryVersion=1,roster=SeedDatabase.heroes.take(3),active=SeedDatabase.heroes.take(3).map{it.id})
 fun evening(c: CampaignState,s: ShiftState): CampaignState {
 require(s.finished)
 if(c.isDemo && c.day==0)return DemoRules.settleTutorial(c,s)
 if(c.archive.any{it.day==c.day && it.mode==c.mode})return c
 val settlement=ReportMath.settlement(c,s)
 val perfect=settlement.perfect
 val cash=settlement.closingCash
 val rep=settlement.closingReputation;val debt=if(cash<0)c.debtDays+1 else 0
 val manualClosures=c.manualClosures+if(s.endedEarly && !s.isBossEncounter)1 else 0
 val result=if(manualClosures>=3)Outcome.DEFEAT else Outcome.PLAYING
 val roster=c.roster.map{h->s.heroes.find{it.id==h.id}?.let{it.copy(deployment=DeploymentState.READY,timer=0.0,statuses=if(perfect)it.statuses-HeroStatus.FATIGUED else it.statuses)}?:if(s.endedEarly)h.copy(deployment=DeploymentState.BENCHED,timer=0.0)else h.copy(statuses=emptySet(),stress=0,fatigue=0,deployment=DeploymentState.BENCHED)}
 val milestone=c.milestoneDay==null && rep>=250
 val earned=0
 val closed=c.copy(manualClosures=manualClosures,lastInterceptionDay=if(s.interceptionUsed)maxOf(c.lastInterceptionDay,s.day)else c.lastInterceptionDay,bossIntel=BossIntel.merge(c.bossIntel,s.bossIntel),milestoneDay=if(milestone)c.day else c.milestoneDay,bossCooldowns=if(s.endedEarly)c.bossCooldowns else c.bossCooldowns.mapValues{(_,days)->(days-1).coerceAtLeast(0)},defeatedDistrictBosses=c.defeatedDistrictBosses+s.defeatedDistrictBosses,cityReputation=maxOf(c.cityReputation,s.cityReputation,rep),cash=cash+earned,reputation=rep,inspirationBonus=if(perfect)1 else 0,safety=s.safety,debtDays=debt,roster=roster,pairs=s.pairs,outcome=result,alp=c.alp,unlocks=if(milestone)c.unlocks+"endless" else c.unlocks)
 return ArchiveMath.record(closed,s)
 }
 fun next(c: CampaignState)=DemoRules.prepareDay(c.copy(day=c.day+1))
}
