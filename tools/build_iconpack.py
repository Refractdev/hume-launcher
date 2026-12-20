"""Build Hume's 5:3 artwork from versioned vector logos. Run with Pillow and CairoSVG."""
from pathlib import Path
import urllib.request, concurrent.futures, json, io
import cairosvg
from PIL import Image, ImageDraw, ImageFont
ROOT=Path(__file__).resolve().parents[1]
(ROOT/'docs/iconpack').mkdir(parents=True,exist_ok=True)
OUT=ROOT/'assets/iconpack'; SRC=OUT/'sources'; SRC.mkdir(parents=True,exist_ok=True)
# id, brand mark, colors, packages. Logos remain proportional; geometry is authored for TV.
SPECS=[
('apple-tv','appletv','#292a2d','#060608','#ffffff',['com.apple.atve.androidtv.appletv']),
('netflix','netflix','#fafaf8','#e8e8e5','#e50914',['com.netflix.ninja','com.netflix.mediaclient']),
('youtube','youtube','#fafaf8','#e8e8e5','#ff0033',['com.google.android.youtube.tv','com.google.android.youtube','org.smarttube.stable','org.smarttube.beta']),
('prime-video','primevideo','#11a9f4','#0063c9','#ffffff',['com.amazon.amazonvideo.livingroom','com.amazon.avod.thirdpartyclient']),
('disney-plus','disneyplus','#053b65','#00162e','#ffffff',['com.disney.disneyplus']),
('spotify','spotify','#202322','#080a09','#1ed760',['com.spotify.tv.android','com.spotify.music']),
('plex','plex','#252628','#08090b','#e5a00d',['com.plexapp.android']),
('vlc','vlcmediaplayer','#ffb43c','#f1760a','#ffffff',['org.videolan.vlc']),
('kodi','kodi','#21b7e6','#087aab','#ffffff',['org.xbmc.kodi']),
('jellyfin','jellyfin','#27223f','#101324','#b995ff',['org.jellyfin.androidtv']),
('twitch','twitch','#a270ff','#7137c8','#ffffff',['tv.twitch.android.app']),
('paramount','paramountplus','#1687ff','#0750bc','#ffffff',['com.cbs.ott']),
('crunchyroll','crunchyroll','#ff9b35','#ed5b0c','#ffffff',['com.crunchyroll.crunchyroid']),
('hulu','hulu','#163b2f','#071a13','#1ce783',['com.hulu.livingroomplus']),
('tidal','tidal','#2c3036','#080b0f','#ffffff',['com.aspiro.tidal']),
('stremio','stremio','#a87cff','#6245cc','#ffffff',['com.stremio.one','com.stremio.two']),

('apple-music','applemusic','#ff6173','#ed174a','#ffffff',['com.apple.android.music']),
('amazon-music','amazonmusic','#3c72de','#2544a5','#ffffff',['com.amazon.mp3']),
('dazn','dazn','#252525','#080808','#ffffff',['com.dazn']),
('hbo','hbo','#3b286c','#131020','#ffffff',['com.hbo.hbonow','com.hbo.hbogo']),
('bbc-iplayer','bbciplayer','#ff507e','#cc1b5b','#ffffff',['bbc.iplayer.android']),
('ted','ted','#fafaf8','#e8e8e5','#e62b1e',['com.ted.android']),
('nvidia','nvidia','#334923','#101a0b','#76b900',['com.nvidia.geforcenow']),
('steam','steam','#1c4b73','#0b1829','#ffffff',['com.valvesoftware.steamlink']),
('xbox','xbox','#35b33b','#107c10','#ffffff',['com.microsoft.xboxone.smartglass']),
('playstation','playstation','#318aff','#00439c','#ffffff',['com.playstation.remoteplay']),
('emby','emby','#273326','#101910','#52b54b',['tv.emby.embyatv']),
('google-play','googleplay','#fafaf8','#e8e8e5','#36a9d8',['com.android.vending']),
('google-photos','googlephotos','#fafaf8','#e8e8e5','#4285f4',['com.google.android.apps.photos']),
('google-drive','googledrive','#fafaf8','#e8e8e5','#249f58',['com.google.android.apps.docs']),
('firefox','firefoxbrowser','#5423a8','#25134b','#ff9d36',['org.mozilla.tv.firefox','org.mozilla.firefox']),
('chrome','googlechrome','#fafaf8','#e8e8e5','#4285f4',['com.android.chrome']),
('brave','brave','#ff7b37','#e63d18','#ffffff',['com.brave.browser']),
('opera','opera','#fb566c','#cf1737','#ffffff',['com.opera.browser']),
('vimeo','vimeo','#35c2ee','#1479af','#ffffff',['com.vimeo.android.videoapp']),
('dailymotion','dailymotion','#3b7aff','#1545aa','#ffffff',['com.dailymotion.dailymotion']),
('soundcloud','soundcloud','#ffaf55','#f36a17','#ffffff',['com.soundcloud.android']),
('deezer','deezer','#a269fb','#5431bd','#ffffff',['deezer.android.tv','deezer.android.app']),
('tunein','tunein','#25c7c9','#05888d','#ffffff',['tunein.player']),
('bandcamp','bandcamp','#46bed1','#197f97','#ffffff',['com.bandcamp.android']),
('nordvpn','nordvpn','#4f8cff','#274ca8','#ffffff',['com.nordvpn.android.tv','com.nordvpn.android']),
('protonvpn','protonvpn','#9d80f5','#6249bb','#ffffff',['ch.protonvpn.android']),
('wireguard','wireguard','#b52c30','#731317','#ffffff',['com.wireguard.android']),
('tailscale','tailscale','#fafaf8','#e8e8e5','#343a40',['com.tailscale.ipn']),
('openvpn','openvpn','#2268aa','#123657','#f7941d',['net.openvpn.openvpn']),
('synology','synology','#fafaf8','#e8e8e5','#303237',['com.synology.dsvideo']),
('home-assistant','homeassistant','#41c7fa','#1384bd','#ffffff',['io.homeassistant.companion.android']),
]
def build(s):
 ident,slug,top,bottom,fg,packages=s
 source=SRC/(slug+'.svg')
 if not source.exists():
  u='https://cdn.jsdelivr.net/npm/simple-icons@11.15.0/icons/'+slug+'.svg'
  try: source.write_bytes(urllib.request.urlopen(u,timeout=20).read())
  except Exception as exc:return {'id':ident,'error':str(exc)}
 svg=source.read_text().replace('<svg ','<svg fill="'+fg+'" ',1)
 logo=Image.open(io.BytesIO(cairosvg.svg2png(bytestring=svg.encode(),output_width=520,output_height=520))).convert('RGBA')
 bbox=logo.getbbox();logo=logo.crop(bbox)
 logo.thumbnail((470,235),Image.Resampling.LANCZOS)
 im=Image.new('RGB',(800,480));d=ImageDraw.Draw(im)
 a=tuple(bytes.fromhex(top[1:]));b=tuple(bytes.fromhex(bottom[1:]))
 for y in range(480):
  t=y/479;d.line((0,y,799,y),fill=tuple(round(a[k]*(1-t)+b[k]*t) for k in range(3)))
 im=im.convert('RGBA');im.alpha_composite(logo,((800-logo.width)//2,(480-logo.height)//2));im.convert('RGB').save(OUT/(ident+'.png'),optimize=True)
 return {'id':ident,'file':ident+'.png','packages':packages,'source':'https://github.com/simple-icons/simple-icons/tree/11.15.0','logo':slug}
with concurrent.futures.ThreadPoolExecutor(max_workers=6) as ex:results=list(ex.map(build,SPECS))
valid=[r for r in results if 'error' not in r]
for ident,color,url,packages,labels in [
 ('trybox',('#272327','#0a090c'),'https://trybox.app',[],['TryBox','TryBox TV']),
 ('everycine',('#10bec1','#078fc5'),'https://everycine.com/download',['com.android.everycine.tv','com.android.everycine.mob'],[])]:
 logo=Image.open(SRC/(ident+'.png')).convert('RGBA')
 logo=logo.crop(logo.getbbox())
 logo.thumbnail((460,250),Image.Resampling.LANCZOS)
 im=Image.new('RGB',(800,480));draw=ImageDraw.Draw(im)
 a=tuple(bytes.fromhex(color[0][1:]));b=tuple(bytes.fromhex(color[1][1:]))
 for y in range(480):
  t=y/479;draw.line((0,y,799,y),fill=tuple(round(a[k]*(1-t)+b[k]*t) for k in range(3)))
 im=im.convert('RGBA');im.alpha_composite(logo,((800-logo.width)//2,(480-logo.height)//2))
 im.convert('RGB').save(OUT/(ident+'.png'),optimize=True)
 valid.append({'id':ident,'file':ident+'.png','packages':packages,'labels':labels,'source':url,'logo':ident})

from native_artwork import build_native
from extra_artwork import build_extra
additions=build_native(ROOT)+build_extra(ROOT)
replacement_ids={i['id'] for i in additions}
valid=[i for i in valid if i['id'] not in replacement_ids]+additions

from polish_native import polish
polish(ROOT,valid)

for item in valid:
 if item['id']=='app-store':item['packages']=['com.android.vending']
 if item['id']=='google-play':item['packages']=[]
 if item['id']=='apple-tv':item['collection']='native'
valid.sort(key=lambda item: item.get('collection')!='native')

(OUT/'manifest.json').write_text(json.dumps({'version':5,'width':800,'height':480,'cornerRadiusRatio':0.10,'target':'tvOS 18 inspired','icons':valid},indent=2))
font=ImageFont.truetype(str(ROOT/'assets/fonts/Inter-Medium.ttf'),22)
sheet=Image.new('RGB',(1440,((len(valid)+3)//4)*255),(22,25,32));d=ImageDraw.Draw(sheet)
for i,r in enumerate(valid):
 x=(i%4)*360+20;y=(i//4)*255+15
 tile=Image.open(OUT/r['file']).resize((320,192),Image.Resampling.LANCZOS);mask=Image.new('L',tile.size);ImageDraw.Draw(mask).rounded_rectangle((0,0,319,191),radius=32,fill=255);sheet.paste(tile,(x,y),mask);d.text((x,y+201),r['id'],font=font,fill='white')
sheet.save(ROOT/'docs/iconpack/preview.png')
print(json.dumps({'count':len(valid),'unresolved':[r for r in results if 'error' in r and r['id'] not in {item['id'] for item in valid}]},indent=2))
