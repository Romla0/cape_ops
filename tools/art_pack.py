#!/usr/bin/env python3
"""Deterministic lossless art catalog. Originals never enter the APK.
Large art remains independently compressed; small images may share 1024px atlas pages.
"""
import argparse,hashlib,io,json,re,shutil
from pathlib import Path
from PIL import Image,ImageOps
ROOT=Path(__file__).resolve().parents[1]
def webp(im):
 b=io.BytesIO();im.save(b,format='WEBP',lossless=True,method=6,exact=True);return b.getvalue()
def build(source,output):
 stage=output.with_name(output.name+'.staging');shutil.rmtree(stage,ignore_errors=True)
 assets=stage/'assets/art';res=stage/'res';assets.mkdir(parents=True);(res/'values').mkdir(parents=True);(res/'drawable-nodpi').mkdir()
 records={};original=0;small=[];encoded={};aliases=[]
 for p in sorted(source.rglob('*')):
  if not p.is_file() or p.suffix.lower()not in {'.png','.webp','.jpg','.jpeg'}:continue
  key=p.stem
  if not re.fullmatch('[a-z][a-z0-9_]*',key):raise ValueError('Invalid stable art ID: '+key)
  if key in records:raise ValueError('Duplicate art ID: '+key)
  raw=p.read_bytes();original+=len(raw)
  with Image.open(p)as image:
   im=ImageOps.exif_transpose(image).convert('RGBA');size=im.size
   data=raw if image.format=='WEBP'and image.getexif().get(274,1)==1 else webp(im)
  if key=='cape_ops_launcher_art':
   (res/'drawable-nodpi'/f'{key}.webp').write_bytes(data)
   records[key]={'systemResource':True,'width':size[0],'height':size[1],'sourceSha256':hashlib.sha256(raw).hexdigest()};continue
  name=hashlib.sha256(data).hexdigest()[:20]+'.webp';(assets/name).write_bytes(data)
  records[key]={'file':name,'x':0,'y':0,'width':size[0],'height':size[1],'sourceSha256':hashlib.sha256(raw).hexdigest()}
  aliases.append(key);encoded[key]=data
  if max(size)<=500:small.append((key,im))
 # Shelf packing with extruded gutters prevents filtering pixels from adjacent sprites.
 pages=[];page=[];x=y=row=0
 for key,im in small:
  w,h=im.size;w+=4;h+=4
  if x+w>1024:x=0;y+=row;row=0
  if y+h>1024:pages.append(page);page=[];x=y=row=0
  page.append((key,im,x+2,y+2));x+=w;row=max(row,h)
 if page:pages.append(page)
 atlas_count=0
 for index,page in enumerate(pages):
  width=max(x+im.width+2 for _,im,x,y in page);height=max(y+im.height+2 for _,im,x,y in page)
  area=sum(im.width*im.height for _,im,x,y in page)
  if len(page)<2 or width*height>area*1.5:continue
  atlas=Image.new('RGBA',(width,height))
  for key,im,x,y in page:
   atlas.paste(im,(x,y))
   atlas.paste(im.crop((0,0,1,im.height)).resize((2,im.height)),(x-2,y));atlas.paste(im.crop((im.width-1,0,im.width,im.height)).resize((2,im.height)),(x+im.width,y))
   atlas.paste(im.crop((0,0,im.width,1)).resize((im.width,2)),(x,y-2));atlas.paste(im.crop((0,im.height-1,im.width,im.height)).resize((im.width,2)),(x,y+im.height))
  data=webp(atlas)
  if len(data)>=sum(len(encoded[key])for key,_,_,_ in page):continue
  name='atlas_'+hashlib.sha256(data).hexdigest()[:20]+'.webp';(assets/name).write_bytes(data);atlas_count+=1
  for key,im,x,y in page:records[key].update(file=name,x=x,y=y)
 used={r['file']for r in records.values()if'file'in r}
 for p in assets.glob('*.webp'):
  if p.name not in used:p.unlink()
 manifest={'version':1,'entries':records}
 (assets/'catalog.json').write_text(json.dumps(manifest,sort_keys=True,separators=(',',':'))+'\n')
 alias='<resources>\n'+''.join(f' <item name="{key}" type="drawable">@android:color/transparent</item>\n'for key in aliases)+'</resources>\n'
 (res/'values/art_aliases.xml').write_text(alias)
 packed=sum(p.stat().st_size for p in assets.glob('*'))+sum(p.stat().st_size for p in(res/'drawable-nodpi').glob('*'))
 report={'images':len(records),'atlasPages':atlas_count,'sourceBytes':original,'packagedBytes':packed,'savedPercent':round(100*(1-packed/original),1),'maxAtlasSide':1024,'lossless':True}
 (stage/'report.json').write_text(json.dumps(report,indent=2)+'\n')
 shutil.rmtree(output,ignore_errors=True);stage.rename(output);print(json.dumps(report))
def verify(source,output):
 manifest=json.loads((output/'assets/art/catalog.json').read_text())['entries'];pages={}
 for p in sorted(source.rglob('*')):
  if p.suffix.lower()not in{'.png','.webp','.jpg','.jpeg'}:continue
  rec=manifest[p.stem]
  if rec.get('systemResource'):path=output/'res/drawable-nodpi'/f'{p.stem}.webp';box=None
  else:path=output/'assets/art'/rec['file'];box=(rec['x'],rec['y'],rec['x']+rec['width'],rec['y']+rec['height'])
  if path not in pages:pages[path]=Image.open(path).convert('RGBA')
  actual=pages[path].crop(box)if box else pages[path]
  expected=ImageOps.exif_transpose(Image.open(p)).convert('RGBA')
  # Hidden RGB in fully transparent pixels is not visual data; compare composited visible pixels and alpha.
  for bg in ['black','white']:
   a=Image.new('RGBA',expected.size,bg);a.alpha_composite(expected)
   b=Image.new('RGBA',actual.size,bg);b.alpha_composite(actual)
   if a.tobytes()!=b.tobytes():raise AssertionError('Pixel mismatch: '+p.stem)
 print('Verified lossless visible pixels and alpha for',len(manifest),'images')
if __name__=='__main__':
 a=argparse.ArgumentParser();a.add_argument('--source',type=Path,default=ROOT/'art/source');a.add_argument('--output',type=Path,default=ROOT/'app/build/generated/art');a.add_argument('--verify',action='store_true');args=a.parse_args()
 build(args.source,args.output)
 if args.verify:verify(args.source,args.output)
