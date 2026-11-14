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
import com.capeops.engine.ArchiveMath
class MainActivity: ComponentActivity(){
 private val vm: GameViewModel by viewModels()
 override fun onPause(){super.onPause();vm.pause()}
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);setContent{
 MaterialTheme(colorScheme=darkColorScheme(primary=Cyan,background=Bg,surface=Panel)){
 val u by vm.ui.collectAsState()
 BackHandler(enabled=u.screen in setOf("archive","archive_report","archive_journal")){vm.archiveBack()}
 BackHandler(enabled=u.screen=="journal"){vm.screen(if(u.shift?.finished==true)"evening" else "shift")}
 BackHandler(enabled=u.screen=="shift" && u.shift?.pendingDilemma==null){if(u.open!=null)vm.close()else vm.screen("menu")}
 Surface(Modifier.fillMaxSize().safeDrawingPadding(),color=Bg){
 when(u.screen){
 "archive"->ArchiveScreen(u.campaign,vm::openArchived,vm::archiveBack)
 "archive_report"->u.campaign.archive.find{it.day==u.archiveDay}?.let{entry->EveningReportContent(ArchiveMath.view(entry),entry.shift,{vm.screen("archive_journal")},vm::archiveBack,archived=true)}
 "archive_journal"->u.campaign.archive.find{it.day==u.archiveDay}?.let{entry->ShiftJournalScreen(entry.shift,entry.day,vm::archiveBack)}
 "morning"->MorningBaseScreen(u,vm)
 "evening"->EveningReportScreen(u,vm)
 "journal"->u.shift?.let{s->ShiftJournalScreen(s,u.campaign.day){vm.screen(if(s.finished)"evening" else "shift")}}
 "shift"->u.shift?.let{s->ShiftScreen(s,u.campaign.day,u.speed,vm::speed,vm::rest,vm::open,{vm.screen("menu")});u.open?.let{id->s.missions.find{it.config.id==id}?.let{m->DispatchModal(s,m,vm::close,vm::dispatch,{vm.signature(m.config.id,it)})}};if(s.pendingDilemma!=null)DilemmaModal(s,vm::choice,{hero->s.pendingDilemma?.let{vm.signature(it,hero)}})}
 else->MainMenuScreen(u,vm)
 }
 }
 }
 }}
}
