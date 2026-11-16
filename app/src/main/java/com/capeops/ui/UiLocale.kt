package com.capeops.ui
import android.content.Context
import android.content.res.Configuration
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.*
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.*
import com.capeops.R
import java.util.Locale
/** Compatibility adapter for dynamic engine messages; all UI translations live in Android resources. */
object UiLocale {
 var language by mutableStateOf("ru");private set
 private data class Entry(val original: String,val translated: String,val pattern: Regex?,val indexes: List<Int>)
 private var entries: List<Entry> = emptyList()
 private var exact: Map<String,String> = emptyMap()
 private var replacements: List<Pair<String,String>> = emptyList()
 val missing=linkedSetOf<String>()
 fun initialize(context: Context){language=context.getSharedPreferences("cape_settings",0).getString("language","ru")?:"ru";load(context)}
 fun set(context: Context,value: String){if(value !in setOf("ru","en"))return;context.getSharedPreferences("cape_settings",0).edit().putString("language",value).apply();language=value;load(context)}
 private fun load(context: Context){
  fun resources(code: String)=context.createConfigurationContext(Configuration(context.resources.configuration).apply{setLocale(Locale.forLanguageTag(code))}).resources
  val ru=resources("ru");val en=resources("en");val ids=context.resources.obtainTypedArray(R.array.localized_index)
  val placeholder=Regex("%([0-9]+)\\\$s")
  entries=(0 until ids.length()).mapNotNull{i->val id=ids.getResourceId(i,0);if(id==0)return@mapNotNull null;val a=normalize(ru.getString(id));val b=en.getString(id);if(a==b)return@mapNotNull null
   val matches=placeholder.findAll(a).toList();var start=0;val regex=StringBuilder("^")
   matches.forEach{m->regex.append(Regex.escape(a.substring(start,m.range.first)));regex.append("(.*?)");start=m.range.last+1};regex.append(Regex.escape(a.substring(start))).append("$")
   Entry(a,b,if(matches.isEmpty())null else Regex(regex.toString(),setOf(RegexOption.DOT_MATCHES_ALL)),matches.map{it.groupValues[1].toInt()})
  }.sortedByDescending{it.original.replace(placeholder,"").length};ids.recycle();exact=entries.filter{it.pattern==null}.associate{it.original to it.translated};replacements=exact.entries.sortedByDescending{it.key.length}.map{it.key to it.value}
 }
 private fun normalize(value: String)=value.replace(Regex("\\s+")," ").trim()
 fun dump(context: Context){if(com.capeops.BuildConfig.DEBUG)java.io.File(context.filesDir,"localization_missing.txt").writeText(missing.joinToString("\n"))}
 fun translate(text: String,depth: Int=0): String {
  if(language!="en" || depth>3)return text
  val normalized=normalize(text)
  exact[normalized]?.let{return it}
  for(e in entries){val m=e.pattern?.matchEntire(normalized)?:continue;val arguments=e.indexes.zip(m.groupValues.drop(1)).toMap()
   return Regex("%([0-9]+)\\\$s").replace(e.translated){slot->translate(arguments[slot.groupValues[1].toInt()]?:"",depth+1)}
  }
  var result=normalized
  replacements.forEach{(a,b)->if(a.length>=3)result=Regex("(?<![\\p{L}\\p{N}_])"+Regex.escape(a)+"(?![\\p{L}\\p{N}_])").replace(result){b}}
  if(result.any{it in 'А'..'я'} && result!=text)return result
  if(result.any{it in 'А'..'я'} && text.length<500)missing+=text
  return result
 }
}
@Composable fun Text(text: String,modifier: Modifier=Modifier,color: Color=Color.Unspecified,fontSize: TextUnit=TextUnit.Unspecified,fontStyle: FontStyle?=null,fontWeight: FontWeight?=null,fontFamily: FontFamily?=null,letterSpacing: TextUnit=TextUnit.Unspecified,textDecoration: TextDecoration?=null,textAlign: TextAlign?=null,lineHeight: TextUnit=TextUnit.Unspecified,overflow: TextOverflow=TextOverflow.Clip,softWrap: Boolean=true,maxLines: Int=Int.MAX_VALUE,minLines: Int=1,onTextLayout: ((TextLayoutResult)->Unit)?=null,style: TextStyle=androidx.compose.material3.LocalTextStyle.current){
 val lang=UiLocale.language
 androidx.compose.material3.Text(if(lang=="en")UiLocale.translate(text)else text,modifier,color,fontSize,fontStyle,fontWeight,fontFamily,letterSpacing,textDecoration,textAlign,lineHeight,overflow,softWrap,maxLines,minLines,onTextLayout,style)
}
