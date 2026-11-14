package com.capeops.ui
import androidx.compose.runtime.Composable
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.*
import androidx.compose.ui.window.Dialog
import com.capeops.engine.*
import com.capeops.engine.model.*
@Composable fun DilemmaModal(s: ShiftState,onChoice:(Int)->Unit){
 val m=s.missions.firstOrNull{it.config.id==s.pendingDilemma}?:return
 val d=ShiftSimulator.dilemma(s)?:return;val squad=s.heroes.filter{it.id in m.squad}
 val team=RadarMath.calculate(squad,ShiftSimulator.config(m),s.pairs,s.hq).team
 val best=d.choices.indices.filter{!ShiftSimulator.locked(squad,d.choices[it])}.maxByOrNull{idx->val c=d.choices[idx];if(c.perk!=null&&squad.any{c.perk in it.perks})100.0 else c.axis?.let{team[it]-c.threshold}?:0.0}
 Dialog(onDismissRequest={}){Surface(color=Panel,shape=RoundedCornerShape(20.dp)){
 Column(Modifier.padding(20.dp),verticalArrangement=Arrangement.spacedBy(14.dp)){
 Text("ДИЛЕММА • АВТОПАУЗА",color=Amber,fontSize=11.sp)
 Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){squad.forEach{HeroAvatar(it,40.dp)}}
 Text(d.title,color=Color.White,style=MaterialTheme.typography.titleLarge)
 d.choices.forEachIndexed{i,c->val locked=ShiftSimulator.locked(squad,c);val recommended=squad.any{"perk_telepathy" in it.perks}&&i==best
 Surface(color=if(recommended)Green.copy(alpha=.15f)else Bg,shape=RoundedCornerShape(12.dp),modifier=Modifier.fillMaxWidth().clickable(enabled=!locked){onChoice(i)}){
 Column(Modifier.padding(15.dp),verticalArrangement=Arrangement.spacedBy(5.dp)){
 Text((if(locked)"🔒 " else "")+c.title,color=if(locked)Red else if(recommended)Green else Color.White)
 Text(if(locked)"Стресс / Берсерк: выбор заблокирован" else "${c.axis?.label()} ≥ ${c.threshold} • ${c.perk?.let{perkLabel(it)}?:"проверка стата"}",color=Color.Gray,fontSize=10.sp)
 if(recommended)Text("Рекомендация телепата",color=Green,fontSize=10.sp)
 }
 }
 }
 }
 }}
}
