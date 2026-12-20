"""Additional TV brands: sourced vector where available, explicit custom wordmark otherwise."""
import io,concurrent.futures,urllib.request
from PIL import Image,ImageDraw,ImageFont
import cairosvg
SPECS=[
('disney-plus','Disney+','#073e66','#00192e','#ffffff',['com.disney.disneyplus'],[]),
('hulu','hulu','#19382c','#071710','#1ce783',['com.hulu.livingroomplus'],[]),
('stremio','Stremio','#a17bf9','#6243bc','#ffffff',['com.stremio.one','com.stremio.two'],[]),
('max','max','#2355f8','#0c208c','#ffffff',['com.wbd.stream','com.hbo.hbomax'],[]),
('hayu','hayu','#ff7083','#f32658','#ffffff',['com.nbcu.hayu'],[]),
('crave','crave','#092947','#000d2d','#35cbed',['ca.bellmedia.cravetv'],[]),
('cnn','CNN','#fa5f49','#b7191c','#ffffff',['com.cnn.mobile.android.tv'],[]),
('citytv','Citytv','#ffbd4b','#f48b16','#ffffff',[],['Citytv']),
('tsn','TSN','#fafaf7','#dfe4e5','#d32c27',['ca.tsn.mobile.android'],[]),
('fxnow','FXNOW','#27394b','#080e19','#ffffff',[],['FXNOW','FXNOW Canada']),
('speedtest','SPEEDTEST','#212e51','#0b142d','#ffffff',['org.zwanoo.android.speedtest'],[]),
('peacock','peacock','#25272c','#060609','#ffffff',['com.peacocktv.peacockandroid'],[]),
('pluto-tv','pluto tv','#24252b','#09090e','#ffffff',['tv.pluto.android'],[]),
('tubi','tubi','#ffe36a','#efc928','#19151d',['com.tubitv'],[]),
('discovery-plus','discovery+','#ef8852','#a3316a','#ffffff',['com.discovery.discoveryplus.mobile'],[]),
('rakuten-tv','Rakuten TV','#fb626a','#d81745','#ffffff',['tv.wuaki'],[]),
('viki','viki','#36caf4','#1679be','#ffffff',['com.viki.android'],[]),
('globoplay','globoplay','#fb7a3a','#ef1745','#ffffff',['com.globo.globoplay'],[]),
('rtp-play','RTP play','#398dde','#164489','#ffffff',['pt.rtp.play'],[]),
('sport-tv','SPORT TV','#ffeb62','#e9c72d','#171b22',[],['SPORT TV','Sport TV']),
('nos-tv','NOS TV','#f8fafb','#dfe5eb','#141b25',[],['NOS TV']),
('meo','MEO','#242831','#080b12','#ffffff',[],['MEO']),
('vodafone-tv','vodafone tv','#f4584d','#c21f19','#ffffff',[],['Vodafone TV']),
('bbc-iplayer','BBC iPlayer','#ff658a','#b81855','#ffffff',['bbc.iplayer.android'],[]),
('deezer','DEEZER','#a27ff6','#5234b1','#ffffff',['deezer.android.tv','deezer.android.app'],[]),
]
def build_extra(root):
 out=root/'assets/iconpack';src=out/'sources';font=root/'assets/fonts/InterDisplay-Bold.ttf'
 def one(s):
  ident,title,top,bottom,fg,pkgs,aliases=s
  slug={'disney-plus':'disneyplus','pluto-tv':'plutotv','rakuten-tv':'rakutentv','discovery-plus':'discoveryplus'}.get(ident,ident.replace('-',''))
  path=src/(('disneyplus-original' if ident=='disney-plus' else slug)+'.svg');mark=None
  if not path.exists():
   try:path.write_bytes(urllib.request.urlopen('https://cdn.jsdelivr.net/npm/simple-icons@11.15.0/icons/'+slug+'.svg',timeout=12).read())
   except Exception:pass
  if path.exists():
   svg=path.read_text().replace('<svg ','<svg fill="'+fg+'" ',1)
   mark=Image.open(io.BytesIO(cairosvg.svg2png(bytestring=svg.encode(),output_width=1041 if ident=='disney-plus' else 600,output_height=565 if ident=='disney-plus' else 600))).convert('RGBA');mark=mark.crop(mark.getbbox());mark.thumbnail((500,235),Image.Resampling.LANCZOS)
  im=Image.new('RGB',(800,480));d=ImageDraw.Draw(im);a=tuple(bytes.fromhex(top[1:]));b=tuple(bytes.fromhex(bottom[1:]))
  for y in range(480):
   t=y/479;d.line((0,y,799,y),fill=tuple(round(a[k]*(1-t)+b[k]*t) for k in range(3)))
  if ident=='disney-plus' and mark is not None:
   alpha=mark.getchannel('A');mark=Image.new('RGBA',mark.size,'white');mark.putalpha(alpha)
  if mark is None:
   size=112
   while d.textbbox((0,0),title,font=ImageFont.truetype(str(font),size))[2]>570:size-=2
   f=ImageFont.truetype(str(font),size);box=d.textbbox((0,0),title,font=f);d.text(((800-(box[2]-box[0]))/2,(480-(box[3]-box[1]))/2-box[1]),title,font=f,fill=fg)
  else:
   im=im.convert('RGBA');im.alpha_composite(mark,((800-mark.width)//2,(480-mark.height)//2))
  im.convert('RGB').save(out/(ident+'.png'),optimize=True)
  return dict(id=ident,title=title,file=ident+'.png',packages=pkgs,labels=aliases,source='https://commons.wikimedia.org/wiki/File:Disney%2B_logo.svg' if ident=='disney-plus' else 'Simple Icons 11.15.0 vector' if mark else 'Original Hume typographic variant; not official brand artwork',collection='entertainment')
 with concurrent.futures.ThreadPoolExecutor(max_workers=8) as ex:return list(ex.map(one,SPECS))
