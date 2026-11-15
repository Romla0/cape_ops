import contextlib,hashlib,io,json,tempfile,unittest
from pathlib import Path
from PIL import Image
from art_pack import build,verify
class CatalogUpdateTest(unittest.TestCase):
 def test_deterministic_lossless_update_add_replace_remove(self):
  with tempfile.TemporaryDirectory()as temp:
   root=Path(temp);src=root/'source';src.mkdir();out=root/'pack'
   Image.new('RGBA',(90,70),(20,180,190,255)).save(src/'first.png')
   Image.new('RGBA',(60,90),(30,120,180,128)).save(src/'second.png')
   with contextlib.redirect_stdout(io.StringIO()):build(src,out);verify(src,out)
   def snapshot():return {str(p.relative_to(out)):hashlib.sha256(p.read_bytes()).hexdigest()for p in out.rglob('*')if p.is_file()}
   original=snapshot()
   with contextlib.redirect_stdout(io.StringIO()):build(src,out)
   self.assertEqual(original,snapshot())
   Image.new('RGBA',(80,60),(250,180,20,255)).save(src/'third.png')
   Image.new('RGBA',(100,70),(240,10,10,255)).save(src/'first.png');(src/'second.png').unlink()
   with contextlib.redirect_stdout(io.StringIO()):build(src,out);verify(src,out)
   entries=json.loads((out/'assets/art/catalog.json').read_text())['entries']
   self.assertEqual({'first','third'},set(entries));self.assertEqual(100,entries['first']['width'])
   self.assertEqual({r['file']for r in entries.values()},{p.name for p in(out/'assets/art').glob('*.webp')})
if __name__=='__main__':unittest.main()
