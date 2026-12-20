"""Original TV compositions drawn as vectors; not extracted Apple app resources."""
import math,io
import cairosvg
from PIL import Image,ImageDraw,ImageFont

def build_native(root):
 out=root/'assets/iconpack';src=out/'sources/native';src.mkdir(parents=True,exist_ok=True)
 records=[]
 def add(ident,title,colors,body,packages=(),aliases=()):
  svg=f'''<svg xmlns="http://www.w3.org/2000/svg" width="800" height="480" viewBox="0 0 800 480"><defs><linearGradient id="bg" x2="0" y2="1"><stop stop-color="{colors[0]}"/><stop offset="1" stop-color="{colors[1]}"/></linearGradient><linearGradient id="metal" x2="0.3" y2="1"><stop stop-color="#fff"/><stop offset="1" stop-color="#c8cbd0"/></linearGradient></defs><path fill="url(#bg)" d="M0 0h800v480H0z"/>{body}</svg>'''
  (src/(ident+'.svg')).write_text(svg)
  cairosvg.svg2png(bytestring=svg.encode(),write_to=str(out/(ident+'.png')))
  records.append(dict(id=ident,title=title,file=ident+'.png',packages=list(packages),labels=list(aliases),collection='native',source='Original Hume vector composition inspired by supplied tvOS references'))
 white='fill="url(#metal)"'
 petals=''
 colors=['#f5b919','#ed8b1c','#ef5c43','#ed4478','#b953a6','#6266b3','#52a0cf','#65b367']
 for i,c in enumerate(colors):petals+=f'<ellipse cx="400" cy="165" rx="52" ry="87" fill="{c}" fill-opacity=".84" transform="rotate({i*45} 400 240)"/>'
 add('photos','Photos / Galeria',('#fff','#f2f1ed'),petals,['com.android.gallery3d','com.android.gallery','com.google.android.gallery3d'])
 note=f'<path {white} d="M367 147v169c0 22-21 39-46 39s-43-13-43-31 21-34 45-34c7 0 14 1 20 4V144l180-38v172c0 22-21 39-46 39s-43-13-43-31 21-34 45-34c7 0 14 1 20 4V161l-132 28z"/>'
 add('apple-music','Music',('#ff687a','#ec1245'),note,['com.apple.android.music','com.android.music'])
 add('facetime','FaceTime',('#7cf345','#11bb40'),f'<rect x="253" y="154" width="207" height="172" rx="35" {white}/><path d="M477 197l77-44v174l-77-44z" {white}/>')
 joystick=f'<path d="M253 275l144-74 155 74v24l-155 77-144-77z" fill="#d71960"/><path d="M253 257l144-74 155 74-155 77z" fill="#fff"/><path d="M278 267l119 57 129-57" fill="none" stroke="#ffd4dc" stroke-width="10"/><ellipse cx="400" cy="252" rx="36" ry="17" fill="#ffb8ca"/><path d="M400 154v99" stroke="url(#metal)" stroke-width="18"/><circle cx="400" cy="139" r="35" fill="url(#metal)"/>'
 add('arcade','Arcade',('#ff8d63','#f61772'),joystick)
 rings=''
 for r,c,w in [(116,'#f72765',28),(79,'#b0f428',27),(42,'#37dfef',25)]:rings+=f'<circle cx="400" cy="240" r="{r}" fill="none" stroke="{c}" stroke-width="{w}"/>'
 add('fitness','Fitness',('#242327','#07070a'),rings)
 add('app-store','App Store',('#23baff','#0754d8'),'<g fill="none" stroke="url(#metal)" stroke-width="25" stroke-linecap="round"><path d="M338 348l137-231M349 118l130 228M281 288h240"/></g>')
 gear=''
 for i in range(30):gear+=f'<path d="M391 112h18v24h-18z" fill="#41454a" transform="rotate({i*12} 400 240)"/>'
 gear+='<circle cx="400" cy="240" r="112" fill="none" stroke="#45494e" stroke-width="17"/><circle cx="400" cy="240" r="85" fill="none" stroke="#747a81" stroke-width="11"/><circle cx="400" cy="240" r="62" fill="none" stroke="#45494e" stroke-width="12"/>'
 for i in range(3):gear+=f'<path d="M400 233l-8-81 22-1 15 82z" fill="#45494e" transform="rotate({i*120} 400 240)"/>'
 add('settings','Settings',('#f2f3ed','#b8bcb8'),gear,['com.android.tv.settings','com.android.settings'])
 podcast='<g fill="none" stroke="#fff" stroke-width="13"><path d="M341 331a107 107 0 1 1 118 0M356 296a68 68 0 1 1 88 0"/></g><circle cx="400" cy="218" r="27" fill="#fff"/><path d="M364 278q0-31 36-31t36 31l-13 76q-3 19-23 19t-23-19z" fill="#fff"/>'
 add('podcasts','Podcasts',('#c28cff','#7041d6'),podcast,['com.bambuna.podcastaddict','au.com.shiftyjelly.pocketcasts'])
 search='<circle cx="378" cy="214" r="78" fill="none" stroke="#fff" stroke-width="18"/><path d="M433 270l94 94" stroke="#fff" stroke-width="23" stroke-linecap="round"/>'
 add('search','Search',('#e2e6df','#879da1'),search)
 computer='<rect x="255" y="133" width="290" height="195" rx="12" fill="none" stroke="#fff" stroke-width="15"/><path d="M375 325h50v37h85v14H290v-14h85zM371 180l80 48-80 48z" fill="#fff"/>'
 add('computers','Computers',('#ffc738','#ff850f'),computer)
 add('home','Home',('#ffd45c','#f49d12'),'<path d="M266 235l134-112 134 112-20 22-17-14v112h-67v-84h-60v84h-67V243l-17 14z" fill="#fff"/>',['com.google.android.apps.chromecast.app'])
 add('files','Files',('#53c8ff','#1673ce'),'<path d="M265 162q0-20 22-20h87l28 30h110q23 0 23 23v131q0 25-25 25H290q-25 0-25-25z" fill="#fff"/><path d="M265 207h270" stroke="#c5e9ff" stroke-width="12"/>',['com.google.android.documentsui','com.android.documentsui'])
 add('downloads','Downloads',('#60d1fa','#2674ca'),'<path d="M385 112h30v142l48-48 21 21-84 84-84-84 21-21 48 48zM275 306h24v48h202v-48h24v72H275z" fill="#fff"/>',['com.esaba.downloader'])
 add('clock','Clock',('#26282c','#08090c'),'<circle cx="400" cy="240" r="123" fill="#fff"/><g stroke="#272b32" stroke-width="11" stroke-linecap="round"><path d="M400 240v-79M400 240l61 39"/></g><path d="M400 240l-39 72" stroke="#ed514b" stroke-width="5"/><circle cx="400" cy="240" r="9" fill="#ed514b"/>',['com.google.android.deskclock','com.android.deskclock'])
 add('calendar','Calendar',('#fafafa','#e4e8eb'),'<rect x="290" y="126" width="220" height="230" rx="20" fill="#fff"/><path d="M310 126h180q20 0 20 20v42H290v-42q0-20 20-20" fill="#fa4b55"/><g fill="#26292f"><path d="M355 222h22v96h-22zM412 222h61v18l-38 78h-25l39-75h-37z"/></g>',['com.google.android.calendar','com.android.calendar'])
 add('weather','Weather',('#47bdff','#076bcd'),'<circle cx="356" cy="208" r="64" fill="#ffda45"/><path d="M327 302q-42 0-42-38t41-40q9-54 62-54 47 0 61 41 61-8 66 45 0 46-49 46z" fill="#fff"/>')
 add('screen-saver','Screen Saver',('#a4e3d9','#2d857e'),'<path d="M200 346l132-188 113 158 78-117 95 147z" fill="#fff" fill-opacity=".9"/><circle cx="505" cy="133" r="32" fill="#ffeaba"/>',['com.mitv.dream'])
 return records
