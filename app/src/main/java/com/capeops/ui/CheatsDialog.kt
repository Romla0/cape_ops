package com.capeops.ui
import androidx.compose.runtime.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.ui.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.capeops.*
import com.capeops.engine.BossFlow
import com.capeops.engine.model.*
@Composable fun CheatsDialog(u: GameUi,vm: GameViewModel,onClose:()->Unit){
 if(!BuildConfig.ENABLE_CHEATS)return
 val live=u.shift?.takeIf{!it.finished}
 AlertDialog(onDismissRequest=onClose,containerColor=Panel,title={Text("ЧИТЫ",color=Paper,fontWeight=FontWeight.Bold)},text={
  Column(Modifier.fillMaxWidth().heightIn(max=490.dp).verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(12.dp)){
   Text("$${live?.cash?:u.campaign.cash}   ·   ${live?.reputation?:u.campaign.reputation} REP",color=Cyan,fontSize=18.sp)
   Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
    Button(onClick={vm.cheatGrant(cash=1000)},modifier=Modifier.weight(1f).heightIn(min=48.dp),shape=RoundedCornerShape(10.dp)){Text("+$1 000")}
    Button(onClick={vm.cheatGrant(cash=10000)},modifier=Modifier.weight(1f).heightIn(min=48.dp),shape=RoundedCornerShape(10.dp)){Text("+$10 000")}
   }
   Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
    Button(onClick={vm.cheatGrant(rep=100)},modifier=Modifier.weight(1f).heightIn(min=48.dp),shape=RoundedCornerShape(10.dp)){Text("+100 REP")}
    Button(onClick={vm.cheatGrant(rep=1000)},modifier=Modifier.weight(1f).heightIn(min=48.dp),shape=RoundedCornerShape(10.dp)){Text("+1 000 REP")}
   }
   HorizontalDivider(color=Cyan.copy(alpha=.2f))
   listOf("heroes" to "Все герои","bosses" to "Все злодеи","districts" to "Все районы","all" to "Открыть всё").forEach{(key,label)->
    OutlinedButton(onClick={vm.cheatUnlock(key)},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp),shape=RoundedCornerShape(10.dp)){Text((if(key in u.campaign.cheatUnlocks || (key=="all" && u.campaign.cheatUnlocks.size==3))"✓ " else "")+label,color=Paper)}
   }
   if("districts" in u.campaign.cheatUnlocks){
    val lockedByBoss=live?.isBossEncounter==true
    Text(if(lockedByBoss)"Нельзя менять район во время боя с боссом." else if(live!=null)"Перейти в другой район текущей смены" else "Район следующей смены",color=PaperDark,fontSize=12.sp)
    CityZone.entries.forEach{zone->OutlinedButton(onClick={vm.cheatDistrict(zone)},enabled=!lockedByBoss,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp),shape=RoundedCornerShape(9.dp)){
     Text((if(BossFlow.current(u.campaign)==zone)"✓ " else "")+zone.title,color=if(!lockedByBoss)Cyan else PaperDark)
    }}
   }
  }
 },confirmButton={TextButton(onClick=onClose,modifier=Modifier.heightIn(min=48.dp)){Text("ЗАКРЫТЬ",color=Cyan)}})
}
