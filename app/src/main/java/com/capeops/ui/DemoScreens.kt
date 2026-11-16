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
import com.capeops.engine.model.*
@Composable fun TutorialDoneScreen(onContinue:()->Unit){
 Column(Modifier.fillMaxSize().background(Bg).padding(24.dp),verticalArrangement=Arrangement.spacedBy(20.dp),horizontalAlignment=Alignment.CenterHorizontally){
  Spacer(Modifier.weight(1f));Text("ОБУЧЕНИЕ ЗАВЕРШЕНО",color=Cyan,fontSize=25.sp,fontWeight=FontWeight.Bold)
  Text("Вот так работает d20. Дальше — как повезёт.",color=Paper,fontSize=21.sp,lineHeight=29.sp)
  Text("Все требования закрыты — успех без броска. Не хватает характеристики или герой устал — проверка d20. Состав отряда влияет на шанс.",color=PaperDark,fontSize=16.sp,lineHeight=24.sp)
  Spacer(Modifier.weight(1f));Button(onClick=onContinue,modifier=Modifier.fillMaxWidth().height(56.dp),shape=RoundedCornerShape(14.dp)){Text("Начать день 1")}
 }
}
@Composable fun DemoEndScreen(u: GameUi,vm: GameViewModel){
 Column(Modifier.fillMaxSize().background(Bg).padding(24.dp),verticalArrangement=Arrangement.spacedBy(18.dp),horizontalAlignment=Alignment.CenterHorizontally){
  Spacer(Modifier.weight(1f));Text("CAPE / OPS",color=Cyan,fontSize=36.sp,fontWeight=FontWeight.Bold)
  Text("ДЕМКА ПРОЙДЕНА",color=Green,fontSize=25.sp,fontWeight=FontWeight.Bold)
  Text("Вы освободили Нулевой квартал.",color=Paper,fontSize=20.sp)
  Text("В полной игре — восемь новых районов, новые боссы и тринадцать героев.",color=PaperDark,fontSize=16.sp,lineHeight=24.sp)
  Spacer(Modifier.weight(1f));Button(onClick={vm.newGame(Mode.CONTRACT)},modifier=Modifier.fillMaxWidth().height(54.dp),shape=RoundedCornerShape(12.dp)){Text("Играть снова")}
  OutlinedButton(onClick={vm.practiceBoss(CityZone.FINANCIAL)},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text("Повторить бой без наград")}
  TextButton(onClick={vm.screen("menu")}){Text("В меню")}
 }
}
@Composable fun SettingsScreen(onBack:()->Unit){
 val context=androidx.compose.ui.platform.LocalContext.current
 Column(Modifier.fillMaxSize().background(Bg).padding(20.dp),verticalArrangement=Arrangement.spacedBy(20.dp)){
  Row(verticalAlignment=Alignment.CenterVertically){TextButton(onClick=onBack){Text("‹",fontSize=28.sp)};Text("Настройки",color=Paper,fontSize=26.sp,fontWeight=FontWeight.Bold)}
  Text("Язык",color=Paper,fontSize=18.sp)
  Row(horizontalArrangement=Arrangement.spacedBy(12.dp)){
   listOf("ru" to "Русский","en" to "English").forEach{(code,label)->Button(onClick={UiLocale.set(context,code)},modifier=Modifier.weight(1f).heightIn(min=52.dp),colors=ButtonDefaults.buttonColors(containerColor=if(UiLocale.language==code)Cyan else Panel,contentColor=if(UiLocale.language==code)Bg else Paper)){Text(label)}}
  }
  Text("Версия ${BuildConfig.VERSION_NAME}",color=PaperDark,fontSize=14.sp)
  Text(if(BuildConfig.IS_DEMO)"Демо · один район · один босс · четыре героя" else "Полная версия прототипа",color=PaperDark,fontSize=14.sp)
 }
}
