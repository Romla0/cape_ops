package com.capeops.engine
import com.capeops.engine.model.*
import com.capeops.data.SeedDatabase
import kotlin.math.*
object ShiftSimulator {
 private fun random(s: ShiftState): Pair<ShiftState,Double> { val n=(s.random*1664525L+1013904223L) and 0xffffffffL;return s.copy(random=n) to (n.toDouble()/4294967296.0) }
 fun start(c: CampaignState): ShiftState {
 val hs=c.roster.filter{it.id in c.active}.map{it.copy(deployment=if(HeroStatus.INJURED in it.statuses)DeploymentState.BENCHED else DeploymentState.READY,timer=0.0,consecutive=0,signatureUsed=false)}
 return ShiftState(hs,WaveDirector.schedule(hs,c.day,c.mode,c.hq,c.dispatcher,CityProgress.peak(c)),cityReputation=CityProgress.peak(c),opening=ShiftOpening(c.cash,c.reputation,c.safety),cash=c.cash,reputation=c.reputation,safety=c.safety,pairs=c.pairs,reputationFactor=if(c.mode==Mode.ENDLESS)Math.pow(1.5,((c.day-1)/9).toDouble()) else 1.0,random=c.day.toLong()*917,hq=c.hq,dispatcher=c.dispatcher)
 }
 fun config(m: Mission)=MissionMath.stage(m.config,m.stage)
 fun dispatch(s: ShiftState,id: String,ids: List<String>): ShiftState {
 val m=s.missions.find{it.config.id==id}?:return s
 if(s.finished || s.pendingDilemma!=null || (s.elapsed>=180.0 && m.state==MissionState.WAITING) || m.spawnAt>s.elapsed || m.remaining<=0.0 || m.state !in listOf(MissionState.WAITING,MissionState.STAGE2_WAIT))return s
 val onSite=m.squad.filter{id->s.heroes.any{it.id==id && HeroStatus.INJURED !in it.statuses}}
 val merged=(onSite+ids).distinct();if(merged.isEmpty()||merged.size>m.config.maxSlots)return s
 if(merged.any{id->s.heroes.none{it.id==id && HeroStatus.INJURED !in it.statuses}})return s
 val new=merged.filter{it !in m.squad}
 if(new.any{k->s.heroes.none{it.id==k && HeroRules.deployable(it)}})return s
 val squad=s.heroes.filter{it.id in merged}
 val conflict=!HeroRules.hasLux(squad) && squad.any{it.temperament==Temperament.SKEPTIC}&&squad.any{it.temperament==Temperament.BERSERKER}
 val flight=if(new.isEmpty())0.0 else TravelMath.duration(squad.filter{it.id in new},m.config.district,s.hq,s.dispatcher,m.config)
 val updated=m.copy(squad=merged,incomingSquad=new,flightDuration=flight,state=if(flight==0.0)MissionState.EXECUTING else MissionState.EN_ROUTE,remaining=if(flight==0.0)config(m).execution else flight)
 return s.copy(events=s.events+ShiftEvent(s.elapsed,ShiftEventType.DISPATCHED,id,config(m).title,merged,m.stage,duration=flight),missions=s.missions.map{if(it==m)updated else it},heroes=s.heroes.map{h->if(h.id in m.squad && h.id !in merged)h.copy(deployment=DeploymentState.BENCHED,timer=0.0)else if(h.id in merged)h.copy(deployment=if(flight==0.0 || h.id !in new)DeploymentState.EXECUTING else DeploymentState.EN_ROUTE,timer=updated.remaining,statuses=if(conflict && h.temperament in listOf(Temperament.SKEPTIC,Temperament.BERSERKER) && "perk_stress_proof" !in h.perks)h.statuses+HeroStatus.STRESSED else h.statuses)else h})
 }
 fun rest(s: ShiftState,id: String): ShiftState {
 val h=s.heroes.find{it.id==id && HeroRules.deployable(it) && HeroStatus.FATIGUED in it.statuses}?:return s
 if(s.finished)return s
 val duration=if("perk_quick_recovery" in h.perks)22.5 else 45.0
 return s.copy(events=s.events+ShiftEvent(s.elapsed,ShiftEventType.REST_STARTED,title=h.name,heroIds=listOf(id),duration=duration),
 heroes=s.heroes.map{if(it.id==id)it.copy(deployment=DeploymentState.RESTING,timer=duration)else it})
 }

 fun dilemma(s: ShiftState)=s.pendingDilemma?.let{id->s.missions.find{it.config.id==id}}?.let{it.dilemma?:SeedDatabase.legacyDilemma(it.config.id)}
 fun locked(squad: List<Hero>, c: DilemmaChoice)=DilemmaMath.locked(squad,c)
 fun choice(s: ShiftState,index: Int,forceWin: Boolean=false): ShiftState {
 val m=s.missions.find{it.config.id==s.pendingDilemma}?:return s
 val c=dilemma(s)?.choices?.getOrNull(index)?:return s
 val squad=s.heroes.filter{it.id in m.squad};if(!forceWin && locked(squad,c))return s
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
 private fun finish(s: ShiftState,m: Mission,success: Boolean,ignored: Boolean=false,reason: ResolutionReason?=null,successPercent: Int?=null,successRoll: Double?=null,injuryAllowed: Boolean=true): ShiftState {
 val squad=s.heroes.filter{it.id in m.squad};val pairs=s.pairs.toMutableMap()
 if(success)for(i in squad.indices)for(j in i+1 until squad.size){val k=pairKey(squad[i].id,squad[j].id);pairs[k]=(pairs[k]?:0)+1}
 val (rng,roll)=random(s);val vulnerable=squad.filter{"perk_invulnerable" !in it.perks}
 val injured=if(injuryAllowed && !success && !ignored && !m.config.powers.bastion && m.config.type!=MissionType.PATROL && vulnerable.isNotEmpty())vulnerable[(roll*vulnerable.size).toInt()].id else null
 val flight=if(squad.isNotEmpty())TravelMath.duration(squad,m.config.district,s.hq,s.dispatcher,m.config)else 0.0
 val reward=if(success)RewardMath.cash(m.config,squad,s.hq)else 0
 val repChange=if(success)RewardMath.reputation(m.config,squad,s.reputationFactor)else (-3*s.reputationFactor).roundToInt()
 val nextSafety=(s.safety+if(success)(m.config.boss?.safetyReward?:2.0)+m.config.powers.safetyBonus else if(m.config.powers.bastion)0.0 else -(if(ignored)m.config.safetyIgnore else m.config.safetyFail)*(if("negotiator" in s.dispatcher).75 else 1.0)).coerceIn(0.0,100.0)
 val result=ShiftEvent(s.elapsed,if(success)ShiftEventType.MISSION_SUCCEEDED else if(ignored)ShiftEventType.MISSION_IGNORED else ShiftEventType.MISSION_FAILED,
 m.config.id,config(m).title,m.squad,m.stage,reward,repChange,nextSafety-s.safety,successPercent,successRoll,reason,injuredHeroId=injured)
 return rng.copy(events=s.events+result,cityReputation=maxOf(s.cityReputation,s.reputation+repChange),cash=s.cash+reward,reputation=s.reputation+repChange,safety=nextSafety,pairs=pairs,successes=s.successes+if(success)1 else 0,failures=s.failures+if(success)0 else 1,
 missions=s.missions.map{if(it.config.id==m.config.id)m.copy(state=if(squad.isNotEmpty())MissionState.RETURNING else if(ignored)MissionState.IGNORED else if(success)MissionState.SUCCESS else MissionState.FAILED,remaining=flight,flightDuration=flight,successful=success)else it},
 heroes=s.heroes.map{h->if(h.id in m.squad){var nh=h.copy(deployment=DeploymentState.RETURNING,timer=flight,statuses=h.statuses+if(h.id==injured)setOf(HeroStatus.INJURED)else emptySet());if(success){val xp=nh.xp+10;val lv=1+xp/30;nh=nh.copy(xp=xp,level=lv,statPoints=nh.statPoints+lv-nh.level,perkPoints=nh.perkPoints+(nh.level+1..lv).count{it in listOf(3,6,9)})};nh}else h})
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
    var s=state.copy(pendingDilemma=null,dilemmaQueue=emptyList(),waitFreezeRemaining=0.0,frozenMissionIds=emptySet())
    for(id in s.missions.map{it.config.id}){
       val m=s.missions.first{it.config.id==id}
       if(m.state in setOf(MissionState.WAITING,MissionState.EN_ROUTE,MissionState.EXECUTING,MissionState.STAGE2_WAIT))
          s=finish(s,m,false,ignored=m.state==MissionState.WAITING,reason=ResolutionReason.DAY_ENDED_EARLY,injuryAllowed=false)
    }
    return s.copy(finished=true,endedEarly=true,missions=s.missions.map{m->if(m.state==MissionState.RETURNING)m.copy(state=if(m.successful)MissionState.SUCCESS else MissionState.FAILED,remaining=0.0)else m},
       heroes=s.heroes.map{h->h.copy(timer=0.0,deployment=if(HeroStatus.INJURED in h.statuses)DeploymentState.BENCHED else DeploymentState.READY)})
 }
 fun tick(state: ShiftState,dtSeconds: Double): ShiftState {
 require(dtSeconds.isFinite()&&dtSeconds>0 && dtSeconds<=1.0)
 if(state.finished || state.pendingDilemma!=null)return state
 val nextTime=state.elapsed+dtSeconds
 var s=state.copy(waitFreezeRemaining=(state.waitFreezeRemaining-dtSeconds).coerceAtLeast(0.0),frozenMissionIds=if(state.waitFreezeRemaining<=dtSeconds)emptySet()else state.frozenMissionIds,elapsed=if(abs(nextTime-180.0)<1e-9)180.0 else if(abs(nextTime-155.0)<1e-9)155.0 else nextTime)
 s=s.copy(events=s.events+s.heroes.filter{it.deployment==DeploymentState.RESTING && it.timer<=dtSeconds+1e-9}.map{ShiftEvent(s.elapsed,ShiftEventType.REST_COMPLETED,title=it.name,heroIds=listOf(it.id))},heroes=s.heroes.map{h->if(h.deployment==DeploymentState.RESTING){val t=(h.timer-dtSeconds).let{if(it<1e-9)0.0 else it};h.copy(timer=t,deployment=if(t==0.0)DeploymentState.READY else h.deployment,statuses=if(t==0.0)h.statuses-HeroStatus.FATIGUED else h.statuses,consecutive=if(t==0.0)0 else h.consecutive)}else h})
 // Scheduled records are not visible until spawnAt. Enforce queue after revealing this tick's arrivals.
 var waiting=s.missions.filter{it.spawnAt<=s.elapsed && it.state==MissionState.WAITING}.sortedBy{it.spawnAt}
 while(waiting.size>CityProgress.queueLimit(s)){s=finish(s,waiting.first(),false,true,ResolutionReason.QUEUE_OVERFLOW);waiting=waiting.drop(1)}
 for(id in s.missions.map{it.config.id}){
 var m=s.missions.first{it.config.id==id};if(m.spawnAt>s.elapsed)continue
 if(m.state in listOf(MissionState.SUCCESS,MissionState.FAILED,MissionState.IGNORED))continue
 if(m.state==MissionState.WAITING && s.elapsed>=180.0){s=finish(s,m,false,true,ResolutionReason.SHIFT_ENDED);continue}
 val step=if(m.spawnAt>state.elapsed)(s.elapsed-m.spawnAt).coerceAtMost(dtSeconds)else dtSeconds
 val waitStep=if(m.state in setOf(MissionState.WAITING,MissionState.STAGE2_WAIT) && id in state.frozenMissionIds)(step-state.waitFreezeRemaining.coerceAtMost(step)).coerceAtLeast(0.0)else step
 val old=m.remaining;m=m.copy(remaining=(m.remaining-waitStep).let{if(it<1e-9)0.0 else it})
 s=s.copy(missions=s.missions.map{if(it.config.id==id)m else it})
 if(m.state==MissionState.WAITING && m.remaining==0.0){s=finish(s,m,false,true,ResolutionReason.WAIT_TIMEOUT);continue}
 if(m.state==MissionState.STAGE2_WAIT && m.remaining==0.0){s=finish(s,m,false,reason=ResolutionReason.STAGE2_TIMEOUT);continue}
 if(m.state==MissionState.EN_ROUTE && m.remaining==0.0){s=s.copy(events=s.events+ShiftEvent(s.elapsed,ShiftEventType.ARRIVED,m.config.id,config(m).title,if(m.incomingSquad.isEmpty())m.squad else m.incomingSquad,m.stage));m=m.copy(state=MissionState.EXECUTING,remaining=config(m).execution,incomingSquad=emptyList());s=s.copy(missions=s.missions.map{if(it.config.id==id)m else it})}
 if(m.state==MissionState.EXECUTING && !m.dilemmaChecked && old>config(m).execution*.5 && m.remaining<=config(m).execution*.5){val(rng,roll)=random(s);m=m.copy(dilemmaChecked=true,dilemma=if(roll<.4)SeedDatabase.dilemmaFor(config(m))else m.dilemma);s=rng.copy(missions=rng.missions.map{if(it.config.id==id)m else it},pendingDilemma=if(roll<.4 && rng.pendingDilemma==null)id else rng.pendingDilemma,dilemmaQueue=if(roll<.4 && rng.pendingDilemma!=null)rng.dilemmaQueue+id else rng.dilemmaQueue)}
 if(m.state==MissionState.EXECUTING && m.remaining==0.0){
 val squad=s.heroes.filter{it.id in m.squad};val(rng,roll)=random(s);s=rng
 val percent=RadarMath.calculate(squad,config(m),s.pairs,s.hq,m.dilemmaMod).percent
 var pass=roll*100<percent
 var rewound=false
 val chronos=squad.firstOrNull{it.id=="hero_chronos_rex" && (!it.signatureUsed || m.config.powers.rewindArmed)}
 if(!pass && chronos!=null){pass=true;rewound=true;m=m.copy(config=m.config.copy(powers=m.config.powers.copy(rewindArmed=false)));s=s.copy(missions=s.missions.map{if(it.config.id==m.config.id)m else it},heroes=s.heroes.map{if(it.id==chronos.id)it.copy(signatureUsed=true)else it},events=s.events+ShiftEvent(s.elapsed,ShiftEventType.SIGNATURE_USED,m.config.id,"Петля Времени",listOf(chronos.id),m.stage,successPercent=percent,roll=roll*100))}

 if(pass && m.stage==1 && m.config.chain!=null){s=s.copy(events=s.events+ShiftEvent(s.elapsed,ShiftEventType.STAGE_COMPLETED,m.config.id,config(m).title,m.squad,m.stage,successPercent=percent,roll=roll*100));m=m.copy(stage=2,state=MissionState.STAGE2_WAIT,remaining=m.config.chain.wait,dilemmaChecked=m.config.boss!=null,dilemma=m.config.boss?.let{SeedDatabase.bossDilemma(it)},dilemmaMod=0.0);s=s.copy(missions=s.missions.map{if(it.config.id==id)m else it});if(m.config.boss!=null)s=if(s.pendingDilemma==null)s.copy(pendingDilemma=id)else s.copy(dilemmaQueue=s.dilemmaQueue+id)}else {s=finish(s,m,pass,reason=if(rewound)ResolutionReason.CHRONO_REWIND else if(pass)null else ResolutionReason.ROLL_FAILED,successPercent=if(rewound)100 else percent,successRoll=roll*100);m=s.missions.first{it.config.id==id}}
 }
 if(m.state==MissionState.RETURNING && m.remaining==0.0){s=s.copy(events=s.events+ShiftEvent(s.elapsed,ShiftEventType.RETURNED,m.config.id,config(m).title,m.squad,m.stage),heroes=s.heroes.map{h->if(h.id in m.squad){val n=h.consecutive+1;h.copy(deployment=if(HeroStatus.INJURED in h.statuses)DeploymentState.BENCHED else DeploymentState.READY,timer=0.0,consecutive=n,statuses=if(n>=HeroRules.fatigueLimit(h))h.statuses+HeroStatus.FATIGUED else h.statuses)}else h},missions=s.missions.map{if(it.config.id==id)m.copy(state=if(m.successful)MissionState.SUCCESS else MissionState.FAILED)else it})}
 else if(m.squad.isNotEmpty()) {val dep=when(m.state){MissionState.EN_ROUTE->DeploymentState.EN_ROUTE;MissionState.RETURNING->DeploymentState.RETURNING;else->DeploymentState.EXECUTING};s=s.copy(heroes=s.heroes.map{if(it.id in m.squad)it.copy(deployment=if(dep==DeploymentState.EN_ROUTE && m.incomingSquad.isNotEmpty() && it.id !in m.incomingSquad)DeploymentState.EXECUTING else dep,timer=m.remaining)else it})}
 }
 if(CityProgress.unlocked(CityProgress.peak(s)).size>CityProgress.unlocked(CityProgress.peak(state)).size)s=s.copy(missions=s.missions.map{m->if(m.config.cityZone!=null && m.spawnAt>s.elapsed && m.state==MissionState.WAITING)CityProgress.assign(listOf(m),CityProgress.peak(s)).first()else m})
 return s.copy(finished=s.elapsed>=180.0 && s.missions.none{it.state in listOf(MissionState.EN_ROUTE,MissionState.EXECUTING,MissionState.STAGE2_WAIT,MissionState.RETURNING)})
 }
}
object CampaignEngine {
 fun hasProgress(c: CampaignState,hasShift: Boolean): Boolean {
 val initial=initial()
 return c.outcome==Outcome.PLAYING && (hasShift || c.day>1 || c.cash!=initial.cash || c.reputation!=0 || c.safety!=initial.safety || c.debtDays!=0 || c.roster!=initial.roster || c.active!=initial.active || c.capacity!=initial.capacity || c.pairs.isNotEmpty())
 }

 fun initial()=CampaignState(roster=SeedDatabase.heroes.take(5),active=SeedDatabase.heroes.take(5).map{it.id})
 fun evening(c: CampaignState,s: ShiftState): CampaignState {
 require(s.finished)
 if(c.archive.any{it.day==c.day && it.mode==c.mode})return c
 val settlement=ReportMath.settlement(c,s)
 val perfect=settlement.perfect
 val cash=settlement.closingCash
 val rep=settlement.closingReputation;val debt=if(cash<0)c.debtDays+1 else 0
 val result=when{ s.safety<=0 || debt>=2->Outcome.DEFEAT;c.mode==Mode.CONTRACT && c.day>=14->if(rep>=250)Outcome.VICTORY else Outcome.DEFEAT;else->Outcome.PLAYING }
 val roster=c.roster.map{h->s.heroes.find{it.id==h.id}?.let{it.copy(deployment=DeploymentState.READY,timer=0.0,statuses=if(perfect)it.statuses-HeroStatus.FATIGUED else it.statuses)}?:h.copy(statuses=emptySet(),deployment=DeploymentState.BENCHED)}
 val earned=if(result!=Outcome.PLAYING)c.day*10+floor(rep.coerceAtLeast(0)*.5).toInt()+if(result==Outcome.VICTORY)100 else 0 else 0
 val closed=c.copy(cityReputation=maxOf(c.cityReputation,s.cityReputation,rep),cash=cash,reputation=rep,safety=s.safety,debtDays=debt,roster=roster,pairs=s.pairs,outcome=result,alp=c.alp+earned,unlocks=if(result==Outcome.VICTORY)c.unlocks+"endless" else c.unlocks)
 return ArchiveMath.record(closed,s)
 }
 fun next(c: CampaignState)=c.copy(day=c.day+1)
}
