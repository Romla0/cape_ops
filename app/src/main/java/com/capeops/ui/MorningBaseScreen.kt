package com.capeops.ui
import androidx.compose.runtime.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.*
import com.capeops.*
import com.capeops.engine.*
import com.capeops.engine.model.*
import com.capeops.data.SeedDatabase
@Composable fun MorningBaseScreen(u: GameUi,vm: GameViewModel){
 val c=u.campaign
 var upgrade by remember{mutableStateOf<String?>(null)}
 var comparison by remember{mutableStateOf<Hero?>(null)}
 var scout by remember{mutableStateOf(false)}
 LaunchedEffect(c.day,c.roster.map{it.id}){vm.market()}
 Column(Modifier.fillMaxSize().background(Bg).verticalScroll(rememberScrollState()).padding(18.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
 Text("УТРО / ДЕНЬ ${c.day}",color=Cyan,style=MaterialTheme.typography.headlineMedium)
 Text("$${c.cash} • ${c.reputation} REP • ${c.safety.toInt()}% безопасность",color=Color.White,style=Numbers)
 if(c.mode==Mode.ENDLESS)Text("Кризис ${((c.day-1)/3)}: ${if(c.day>=4)"преступность " else ""}${if(c.day>=7)"техносбой " else ""}${if(c.day>=10)"медиа-истерия" else ""}",color=Amber,fontSize=12.sp)
 val payroll=c.roster.sumOf{it.salary}
 Text("Зарплаты: $$payroll/день • После зарплат: $${c.cash-payroll}",style=Numbers,color=if(c.cash>=payroll)Color.Gray else Amber)
 Text("НА СМЕНУ: ${c.active.size}/5 • РОСТЕР ${c.roster.size}/${c.capacity}",color=Amber)
 c.roster.forEach{h->Surface(color=Panel,shape=RoundedCornerShape(12.dp)){
 Column(Modifier.padding(12.dp),verticalArrangement=Arrangement.spacedBy(6.dp)){
 Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)){
 HeroAvatar(h,64.dp)
 Column(Modifier.weight(1f)){Text(h.name,color=Color.White);Text("${h.rarity.label()} • УР ${h.level} • XP ${h.xp} • $${h.salary}/день",style=Numbers,color=Color.Gray);Text(h.temperament.label(),fontSize=10.sp,color=rarityColor(h.rarity))}
 Checkbox(checked=h.id in c.active,onCheckedChange={vm.campaign{BaseEngine.active(it,h.id)}})
 }
 Text("СИЛ ${h.stats.values[0]}   ЛОВ ${h.stats.values[1]}   ИНТ ${h.stats.values[2]}   ХАР ${h.stats.values[3]}   СТО ${h.stats.values[4]}",style=Numbers.copy(fontSize=10.sp),color=Color.Gray)
 Text(h.perks.joinToString(" • "){perkLabel(it)},fontSize=10.sp,color=Green)
 h.statuses.forEach{status->if(status!=HeroStatus.FATIGUED)TextButton(onClick={vm.campaign{BaseEngine.treat(it,h.id,status)}},enabled=c.cash>=250){Text("${if(status==HeroStatus.INJURED)"Медотсек" else "Психолог"}: $250",color=Amber)}else Text("Усталость: отдых во время смены",color=Amber,fontSize=11.sp)}
 if(h.statPoints>0){Text("Распределить +${h.statPoints}",color=Cyan);Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){StatAxis.entries.forEach{a->TextButton(onClick={vm.campaign{BaseEngine.stat(it,h.id,a)}},enabled=h.stats[a]<10 ,contentPadding=PaddingValues(0.dp),modifier=Modifier.weight(1f)){Text(a.label().take(3)+if(h.stats[a]<10)"+" else "10",fontSize=10.sp)}}}}
 if(h.perkPoints>0)TextButton(onClick={upgrade=h.id}){Text("Выбрать перк (${h.perkPoints})",color=Green)}
 }
 }}
 Text("РЫНОК НАЙМА",color=Cyan,style=MaterialTheme.typography.titleLarge)
 val available=MarketEngine.available(c).size
 if(u.marketNote.isNotEmpty())Text(u.marketNote,color=Amber,fontSize=12.sp,lineHeight=16.sp)
 if(available<=3)Text(if(available==0)"Все доступные герои уже в агентстве." else "Осталось кандидатов: $available. Все показаны бесплатно.",color=Color.Gray,fontSize=12.sp)
 if(c.roster.size>=c.capacity)Text("Штаб заполнен: расширьте ростер, чтобы нанять героя.",color=Amber,fontSize=12.sp)
 Row{TextButton(onClick={vm.market(true)},enabled=c.cash>=100 && available>3){Text("Реролл $100")};TextButton(onClick={scout=true},enabled=c.cash>=300 && available>3){Text("Скаут $300")}}
 u.market.mapNotNull{id->SeedDatabase.heroes.find{it.id==id}}.filter{h->c.roster.none{it.id==h.id}}.forEach{h->Surface(color=Panel,shape=RoundedCornerShape(10.dp)){
 Row(Modifier.fillMaxWidth().padding(10.dp),verticalAlignment=Alignment.CenterVertically){HeroAvatar(h,64.dp);Column(Modifier.weight(1f).padding(start=10.dp)){Text(h.name,color=Color.White);Text("${h.rarity.label()} • $${h.salary}/день",style=Numbers,color=Color.Gray);Text("СИЛ / ЛОВ / ИНТ / ХАР / СТО",fontSize=8.sp,color=Color.Gray);Text(h.stats.values.joinToString(" / "){it.toInt().toString()},style=Numbers.copy(fontSize=10.sp),color=Cyan);Text(h.perks.joinToString{perkLabel(it)},fontSize=10.sp,color=Green);TextButton(onClick={comparison=h},contentPadding=PaddingValues(0.dp)){Text("СРАВНИТЬ",fontSize=11.sp)}};TextButton(onClick={vm.recruit(h.id)},enabled=c.cash>=h.hire && c.roster.size<c.capacity){Text("$${h.hire}")}}
 }}
 TextButton(onClick=vm::elite,enabled=c.cash>=500){Text("Элитный поиск $500 • Легенды",color=Amber)}
 Text("Легенды: от 120 REP или после элитного поиска.",color=Color.Gray,fontSize=11.sp)
 if(c.capacity<12)OutlinedButton(onClick={vm.campaign{BaseEngine.expand(it)}},enabled=c.cash>=if(c.capacity==6)1000 else 2000){Text("Расширить штаб ${c.capacity} → ${if(c.capacity==6)9 else 12}: $${if(c.capacity==6)1000 else 2000}")}
 Text("Герои в резерве восстанавливают травму и стресс за полный день.",color=Color.Gray,fontSize=12.sp)
 Button(onClick=vm::begin,enabled=c.active.size==5,modifier=Modifier.fillMaxWidth(),colors=ButtonDefaults.buttonColors(containerColor=Amber)){Text("НАЧАТЬ СМЕНУ • 5 ГЕРОЕВ",color=Bg)}
 OutlinedButton(onClick=vm::openArchive,modifier=Modifier.fillMaxWidth()){Text("АРХИВ КАМПАНИИ")}
 TextButton(onClick={vm.screen("menu")}){Text("ГЛАВНОЕ МЕНЮ")}
 }
 if(comparison!=null)HeroComparisonDialog(comparison!!,c,{comparison=null}){vm.recruit(comparison!!.id);comparison=null}
 if(upgrade!=null)AlertDialog(containerColor=Panel,onDismissRequest={upgrade=null},title={Text("Перк уровня 3 / 6 / 9")},text={Column(Modifier.verticalScroll(rememberScrollState())){val h=c.roster.first{it.id==upgrade};SeedDatabase.perks.filter{it.id !in h.perks}.forEach{p->TextButton(onClick={vm.campaign{BaseEngine.perk(it,h.id,p.id)};upgrade=null}){Text(p.name)}}}},confirmButton={TextButton(onClick={upgrade=null}){Text("Закрыть")}})
 if(scout)AlertDialog(containerColor=Panel,onDismissRequest={scout=false},title={Text("Целевой стат")},text={Column{StatAxis.entries.forEach{a->TextButton(onClick={vm.market(axis=a);scout=false}){Text(a.label())}}}},confirmButton={})
}
