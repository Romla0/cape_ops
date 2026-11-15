package com.capeops.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import org.json.JSONObject

/** Stable art IDs resolve to a region of a small atlas or to an independent compressed scene. */
object GameArtStore {
 data class Region(val file: String,val x: Int,val y: Int,val width: Int,val height: Int)
 private var catalog: Map<String,Region>?=null
 private val cache=object:LruCache<String,Bitmap>(32*1024){override fun sizeOf(key: String,value: Bitmap)=value.allocationByteCount/1024}
 @Synchronized fun region(context: Context,key: String): Region? {
  if(catalog==null){
   val entries=JSONObject(context.assets.open("art/catalog.json").bufferedReader().use{it.readText()}).getJSONObject("entries")
   catalog=entries.keys().asSequence().mapNotNull{id->val r=entries.getJSONObject(id);if(!r.has("file"))null else id to Region(r.getString("file"),r.getInt("x"),r.getInt("y"),r.getInt("width"),r.getInt("height"))}.toMap()
  }
  return catalog?.get(key)
 }
 @Synchronized fun page(context: Context,file: String): Bitmap=cache.get(file)?:context.assets.open("art/$file").use{BitmapFactory.decodeStream(it)?:error("Cannot decode art: $file")}.also{cache.put(file,it)}
 fun bitmap(context: Context,key: String): Bitmap?=region(context,key)?.let{r->val page=page(context,r.file);if(r.x==0 && r.y==0 && r.width==page.width && r.height==page.height)page else Bitmap.createBitmap(page,r.x,r.y,r.width,r.height)}
}
@Composable fun gameArtPainter(resource: Int): Painter {
 val context=LocalContext.current
 val key=remember(resource){context.resources.getResourceEntryName(resource)}
 val region=remember(key){GameArtStore.region(context,key)}
 return if(region==null)painterResource(resource)else remember(key){BitmapPainter(GameArtStore.page(context,region.file).asImageBitmap(),IntOffset(region.x,region.y),IntSize(region.width,region.height))}
}
@Composable fun gameArtBitmap(resource: Int): ImageBitmap? {
 val context=LocalContext.current
 return remember(resource){GameArtStore.bitmap(context,context.resources.getResourceEntryName(resource))?.asImageBitmap()}
}
