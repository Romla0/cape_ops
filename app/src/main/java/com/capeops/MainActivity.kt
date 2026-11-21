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
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.*
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.ui.platform.LocalDensity
import com.capeops.ui.*
import com.capeops.ui.Text
import com.capeops.engine.ArchiveMath
class MainActivity: ComponentActivity(){
 private val vm: GameViewModel by viewModels()
 private var music: android.media.MediaPlayer?=null
 private var musicRequested=false
 private fun music(active: Boolean){musicRequested=active;music?.let{player->if(active && !player.isPlaying)player.start()else if(!active && player.isPlaying)player.pause()}}
 override fun onResume(){super.onResume();vm.foreground(true);if(musicRequested)music?.start()}
 override fun onPause(){UiLocale.dump(this);vm.foreground(false);music?.takeIf{it.isPlaying}?.pause();super.onPause();vm.pause()}
 override fun onDestroy(){music?.release();music=null;super.onDestroy()}
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState)
 UiLocale.initialize(this)
 music=android.media.MediaPlayer.create(this,R.raw.priority_response)?.apply{isLooping=true;setVolume(.18f,.18f)}
 window.setBackgroundDrawable(android.graphics.drawable.ColorDrawable(Bg.toArgb()))
 if(android.os.Build.VERSION.SDK_INT>=28)window.attributes=window.attributes.apply{layoutInDisplayCutoutMode=if(android.os.Build.VERSION.SDK_INT>=30)android.view.WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS else android.view.WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES}
 window.decorView.setBackgroundColor(Bg.toArgb())
 androidx.core.view.WindowCompat.setDecorFitsSystemWindows(window,false)
 androidx.core.view.WindowInsetsControllerCompat(window,window.decorView).apply{hide(androidx.core.view.WindowInsetsCompat.Type.systemBars());systemBarsBehavior=androidx.core.view.WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE}
 setContent{
 MaterialTheme(typography=operationsTypography(),colorScheme=darkColorScheme(primary=Amber,onPrimary=Ink,secondary=Cyan,background=Bg,surface=Panel,onSurface=Paper,outline=Frame),shapes=Shapes(extraSmall=androidx.compose.foundation.shape.RoundedCornerShape(1.dp),small=androidx.compose.foundation.shape.RoundedCornerShape(2.dp),medium=androidx.compose.foundation.shape.RoundedCornerShape(3.dp),large=androidx.compose.foundation.shape.RoundedCornerShape(4.dp),extraLarge=androidx.compose.foundation.shape.RoundedCornerShape(4.dp))){
 val u by vm.ui.collectAsState()
 LaunchedEffect(u.screen){music(u.screen in setOf("agency","morning","quests","districts","boss_result","boss_journal","boss","evening","journal","shift","demo_end"))}
 var debugMenu by remember{mutableStateOf(false)}
 val density=LocalDensity.current
 var inspectedHero by remember{mutableStateOf<String?>(null)}
 BackHandler(enabled=u.screen in setOf("archive","archive_report","archive_journal")){vm.archiveBack()}
 BackHandler(enabled=u.screen in setOf("districts","quests","agency","morning","settings","demo_end")){vm.screen("menu")}
 BackHandler(enabled=u.screen=="boss_journal"){vm.screen("boss_result")}
 BackHandler(enabled=u.screen=="journal"){vm.screen(if(u.shift?.finished==true)"evening" else "shift")}
 // An active day is intentionally self-contained. Back may close an overlay,
 // but cannot leave the game until the day-result screen is shown.
 BackHandler(enabled=u.screen=="shift"){if(u.open!=null)vm.close()}
 Surface(Modifier.fillMaxSize().pointerInput(density){
   val top=with(density){120.dp.toPx()};val distance=with(density){70.dp.toPx()}
   awaitEachGesture {
    var origin: Map<PointerId,androidx.compose.ui.geometry.Offset>?=null
    var fired=false
    do {
     val event=awaitPointerEvent(PointerEventPass.Initial)
     val pressed=event.changes.filter{it.pressed}
     if(origin==null && pressed.size==3 && pressed.all{it.position.y<top})origin=pressed.associate{it.id to it.position}
     val starts=origin
     if(BuildConfig.ENABLE_CHEATS && !fired && starts!=null && pressed.size==3 && pressed.all{p->starts[p.id]?.let{p.position.y-it.y>distance}==true}){
      debugMenu=true;vm.pause();fired=true;event.changes.forEach{it.consume()}
     }
    }while(event.changes.any{it.pressed})
   }
 },color=Bg){
 Column(Modifier.fillMaxSize().opsBackdrop(frame=false).safeDrawingPadding()){
 if(u.screen !in setOf("shift","boss"))ResourceHeader(u)
 Box(Modifier.weight(1f).fillMaxWidth().clipToBounds()){
 when(u.screen){
 "settings"->SettingsScreen{vm.screen("menu")}
 "demo_end"->DemoEndScreen(u,vm)
 "archive"->ArchiveScreen(u.campaign,vm::openArchived,vm::archiveBack)
 "archive_report"->u.campaign.archive.find{it.day==u.archiveDay}?.let{entry->EveningReportContent(ArchiveMath.view(entry),entry.shift,{vm.screen("archive_journal")},vm::archiveBack,archived=true)}
 "archive_journal"->u.campaign.archive.find{it.day==u.archiveDay}?.let{entry->ShiftJournalScreen(entry.shift,entry.day,vm::archiveBack)}
 "agency"->AgencyScreen(u,vm)
 "morning"->DeckScreen(u,vm)
 "quests"->QuestsScreen()
 "districts"->DistrictsScreen(u,vm)
 "boss_result"->BossResultScreen(u,vm)
 "boss_journal"->u.shift?.let{ShiftJournalScreen(it,u.campaign.day){vm.screen("boss_result")}}
 "boss"->u.shift?.let{s->BossBattleScreen(s,u.speed,vm::speed,{vm.signature(s.missions.single().config.id,it)},vm::continueBoss,vm::retreatBoss);if(s.pendingDilemma!=null && s.pendingDice==null)DilemmaModal(s,vm::choice,{vm.signature(s.missions.single().config.id,it)})}
 "evening"->EveningReportScreen(u,vm)
 "journal"->u.shift?.let{s->ShiftJournalScreen(s,u.campaign.day){vm.screen(if(s.finished)"evening" else "shift")}}
 "shift"->u.shift?.let{s->ShiftScreen(s,u.campaign.day,u.speed,vm::speed,vm::rest,vm::open,onHero={vm.pause();inspectedHero=it},onEnd=vm::finishDay,onJournal={vm.screen("journal")},campaign=u.campaign,onSkipTutorial=vm::skipTutorial);u.open?.let{id->s.missions.find{it.config.id==id}?.let{m->DispatchModal(s,m,vm::close,vm::dispatch,{vm.signature(m.config.id,it)})}};if(u.open=="district_boss")MapBossDialog(u.campaign,s,vm::close,vm::challengeBoss,{vm.close();vm.screen("morning")});if(s.pendingDilemma!=null && s.pendingDice==null)DilemmaModal(s,vm::choice,{hero->s.pendingDilemma?.let{vm.signature(it,hero)}})}
 else->MainMenuScreen(u,vm)
 }
 }
 if(u.screen=="menu")PlayAction(u,vm)
 if(u.screen !in setOf("shift","boss"))AgencyNavigation(u.screen,vm::screen)
 }
 if(debugMenu && BuildConfig.ENABLE_CHEATS)AlertDialog(onDismissRequest={debugMenu=false},title={Text("МЕНЮ РАЗРАБОТЧИКА")},text={Column{
  TextButton(onClick={vm.campaign{it.copy(unlocks=it.unlocks+"endless")}}){Text("Открыть бесконечную смену")}
  TextButton(enabled=u.shift?.finished!=false,onClick={vm.campaign{it.copy(cash=it.cash+1000)}}){Text("Добавить $1000 на базу")}
  TextButton(enabled=u.shift?.finished!=false,onClick={vm.campaign{it.copy(reputation=it.reputation+50,cityReputation=maxOf(it.cityReputation,it.reputation+50))}}){Text("Добавить 50 REP на базу")}
 }},confirmButton={TextButton(onClick={debugMenu=false}){Text("ЗАКРЫТЬ")}})
 u.shift?.let{shift->if(shift.pendingDice!=null && shift.assistantNotice==null)DiceRollDialog(shift,vm::rerollDice,vm::acceptDice)}
 if(u.screen !in setOf("shift","boss"))u.shift?.let{s->if(s.pendingDilemma!=null && s.pendingDice==null)DilemmaModal(s,vm::choice,{hero->s.pendingDilemma?.let{vm.signature(it,hero)}})}
 u.shift?.assistantNotice?.let{notice->AssistantNoticeDialog(notice,u.shift?.assistantArt,vm::acknowledgeAssistant)}
 if(inspectedHero!=null)HeroCardDialog(u.campaign.copy(cash=u.shift?.takeIf{!it.finished}?.cash?:u.campaign.cash,roster=u.shift?.heroes?:u.campaign.roster),inspectedHero!!,{inspectedHero=null},onHeal={vm.healHero(inspectedHero!!)})
 }
 }
 }}
}
