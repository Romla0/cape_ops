package com.capeops.ui
import androidx.compose.runtime.Composable
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.ui.*
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.*
import com.capeops.engine.*
import com.capeops.engine.model.*
@Composable fun MissionConditionBadge(hero: Hero,config: MissionConfig,modifier: Modifier=Modifier){
 val relevant=config.conditions.filter{HeroMissionRules.relevant(hero,it)}
 if(relevant.isEmpty())return
 val blocked=HeroMissionRules.blocked(hero,config)!=null
 val benefit=relevant.all{it==MissionCondition.STEALTH}
 val color=if(blocked)Red else if(benefit)Cyan else Amber
 Box(modifier.size(19.dp).background(color,CircleShape).border(1.dp,Bg,CircleShape).semantics{contentDescription=if(blocked)"Не может участвовать"else if(benefit)"Преимущество от условий"else"Условия ослабляют героя"},contentAlignment=Alignment.Center){Text(if(blocked)"×"else if(benefit)"+"else"!",color=Bg,fontSize=13.sp)}
}
