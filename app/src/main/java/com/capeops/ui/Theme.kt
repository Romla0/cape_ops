package com.capeops.ui
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.sp
val Bg=Color(0xFF071F26);val Panel=Color(0xFF102F35);val Cyan=Color(0xFF77C8BD);val Red=Color(0xFFEF4444);val Green=Color(0xFF10B981);val Amber=Color(0xFFF59E0B);val Purple=Color(0xFFAE91B1)
val Numbers=TextStyle(fontFeatureSettings="tnum",fontSize=12.sp)
fun clock(t: Double)=java.lang.String.format(java.util.Locale.US,"%04.1fs",t)

fun com.capeops.engine.model.Temperament.label()=when(this){com.capeops.engine.model.Temperament.TEAM_PLAYER->"Лидер: аура от 3 героев";com.capeops.engine.model.Temperament.LONER->"Одиночка: +2.5 соло, штраф в группе";com.capeops.engine.model.Temperament.BERSERKER->"Берсерк: силовые решения, конфликт со скептиком";com.capeops.engine.model.Temperament.SKEPTIC->"Скептик: интеллект в паре"}
fun com.capeops.engine.model.StatAxis.label()=listOf("Сила","Ловкость","Интеллект","Харизма","Стойкость")[ordinal]
fun perkLabel(id: String)=com.capeops.data.SeedDatabase.perks.find{it.id==id}?.name?:id

fun com.capeops.engine.model.MissionType.label()=when(this){com.capeops.engine.model.MissionType.BOSS_VILLAIN->"БОСС";com.capeops.engine.model.MissionType.STANDARD->"ВЫЗОВ";com.capeops.engine.model.MissionType.URGENT->"СРОЧНО";com.capeops.engine.model.MissionType.PATROL->"ПАТРУЛЬ";com.capeops.engine.model.MissionType.CHAIN->"ЦЕПОЧКА"}
fun com.capeops.engine.model.MissionState.label()=when(this){com.capeops.engine.model.MissionState.WAITING->"Ожидает отряд";com.capeops.engine.model.MissionState.EN_ROUTE->"Отряд в пути";com.capeops.engine.model.MissionState.EXECUTING->"Выполняется";com.capeops.engine.model.MissionState.STAGE2_WAIT->"Ожидает второй этап";com.capeops.engine.model.MissionState.RETURNING->"Возвращается";com.capeops.engine.model.MissionState.SUCCESS->"Выполнено";com.capeops.engine.model.MissionState.FAILED->"Провалено";com.capeops.engine.model.MissionState.IGNORED->"Пропущено"}
