package com.capeops
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.activity.viewModels
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Modifier
import com.capeops.ui.*
class MainActivity: ComponentActivity(){
 private val vm: GameViewModel by viewModels()
 override fun onPause(){super.onPause();vm.pause()}
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);setContent{
 MaterialTheme(colorScheme=darkColorScheme(primary=Cyan,background=Bg,surface=Panel)){
 val u by vm.ui.collectAsState()
 BackHandler(enabled=u.screen=="journal"){vm.screen(if(u.shift?.finished==true)"evening" else "shift")}
 BackHandler(enabled=u.screen=="shift" && u.shift?.pendingDilemma==null){if(u.open!=null)vm.close()else vm.screen("menu")}
 Surface(Modifier.fillMaxSize().safeDrawingPadding(),color=Bg){
 when(u.screen){
 "morning"->MorningBaseScreen(u,vm)
 "evening"->EveningReportScreen(u,vm)
 "journal"->u.shift?.let{s->ShiftJournalScreen(s,u.campaign.day){vm.screen(if(s.finished)"evening" else "shift")}}
 "shift"->u.shift?.let{s->ShiftScreen(s,u.campaign.day,u.speed,vm::speed,vm::rest,vm::open,{vm.screen("menu")});u.open?.let{id->s.missions.find{it.config.id==id}?.let{m->DispatchModal(s,m,vm::close,vm::dispatch)}};if(s.pendingDilemma!=null)DilemmaModal(s,vm::choice)}
 else->MainMenuScreen(u,vm)
 }
 }
 }
 }}
}
