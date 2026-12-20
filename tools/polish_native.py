"""tvOS 18-inspired revision: clean white symbols, individually adjusted geometry, separated layers."""
import math,re,io
from pathlib import Path
import cairosvg
from PIL import Image

def polish(root,records):
 out=root/'assets/iconpack';src=out/'sources/native';layers=out/'layers';layers.mkdir(exist_ok=True)
 definitions='''<defs>
 <linearGradient id="bg" x2="0" y2="1"><stop stop-color="TOP"/><stop offset="1" stop-color="BOTTOM"/></linearGradient>
 <linearGradient id="metal" x2="0" y2="1"><stop stop-color="#fff"/><stop offset="1" stop-color="#fff"/></linearGradient>
 <linearGradient id="silver" x2=".25" y2="1"><stop stop-color="#fafbfc"/><stop offset=".4" stop-color="#c6cbd0"/><stop offset="1" stop-color="#88929c"/></linearGradient>
 <linearGradient id="pink" x2=".8" y2="1"><stop stop-color="#ff5c98"/><stop offset="1" stop-color="#ec1756"/></linearGradient>
 <linearGradient id="lime" x2=".8" y2="1"><stop stop-color="#d9fc2d"/><stop offset="1" stop-color="#71d80f"/></linearGradient>
 <linearGradient id="cyan" x2=".8" y2="1"><stop stop-color="#58f8ec"/><stop offset="1" stop-color="#07badd"/></linearGradient>
 </defs>'''
 palette={'photos':('#fff','#f5f5f1'),'apple-music':('#ff5770','#f3154d'),'facetime':('#62ed43','#12c337'),'arcade':('#ff8c65','#fc1768'),'fitness':('#202024','#070709'),'app-store':('#20b5ff','#0750dd'),'settings':('#edf0ed','#b6bdb9'),'podcasts':('#c179fc','#7439dc'),'search':('#d8e2e4','#8c9da3'),'computers':('#ffca40','#ff8b12')}
 body={}
 body['facetime']='<rect x="265" y="161" width="195" height="158" rx="31" fill="#fff"/><path d="M477 199l65-40q13-8 13 7v147q0 15-13 7l-65-40z" fill="#fff"/>'
 body['apple-music']='<path d="M354 153q0-12 12-15l157-33q12-3 12 10v170q0 29-35 38c-29 8-52-3-52-22 0-20 24-38 53-38h10V159l-133 28v135q0 28-34 37c-29 8-52-3-52-22s23-37 51-38h11z" fill="#fff"/>'
 body['app-store']='''<g fill="none" stroke="#fff" stroke-width="25" stroke-linecap="round"><path d="M351 129l17 30M445 129L327 333M282 286h170M421 203l76 130M497 286h23"/></g>'''
 body['computers']='''<rect x="281" y="136" width="238" height="172" rx="10" fill="none" stroke="#fff" stroke-width="14"/><path d="M277 309h246l41 35q6 8-8 12H244q-14-4-8-12z" fill="#fff"/><path d="M367 316h66l10 12h-86z" fill="#ffb325"/><path d="M375 178q-6-4-6 4v76q0 8 6 4l64-38q6-4 0-8z" fill="#fff"/>'''
 body['movies']='<text x="400" y="251" text-anchor="middle" font-family="sans-serif" font-size="86" fill="#fff">movies</text><text x="400" y="303" text-anchor="middle" font-family="sans-serif" font-size="39" fill="#fff">iTunes</text>'
 body['tv-shows']='<text x="400" y="251" text-anchor="middle" font-family="sans-serif" font-size="80" fill="#fff">tv shows</text><text x="400" y="303" text-anchor="middle" font-family="sans-serif" font-size="39" fill="#fff">iTunes</text>'
 body['search']='<circle cx="378" cy="218" r="84" fill="none" stroke="#fff" stroke-width="16"/><path d="M440 281l73 76" stroke="#fff" stroke-width="20" stroke-linecap="round"/>'
 body['podcasts']='''<g fill="none" stroke="#fff" stroke-width="12" stroke-linecap="round"><path d="M346 324a108 108 0 1 1 108 0M359 287a69 69 0 1 1 82 0"/></g><circle cx="400" cy="213" r="25" fill="#fff"/><path d="M368 269q0-27 32-27t32 27l-11 84q-2 17-21 17t-21-17z" fill="#fff"/>'''
 body['arcade']='''<path d="M278 286q-13-7 0-15l110-62q12-7 24 0l110 62q13 8 0 15l-110 63q-12 7-24 0z" fill="#cf1950"/><path d="M278 270q-13-7 0-15l110-62q12-7 24 0l110 62q13 8 0 15l-110 63q-12 7-24 0z" fill="#ffd4df"/><path d="M281 254l107-60q12-7 24 0l107 60-107 61q-12 7-24 0z" fill="#fff"/><ellipse cx="400" cy="250" rx="32" ry="16" fill="#f9a8c0"/><path d="M399 157v91" stroke="#fff" stroke-width="17" stroke-linecap="round"/><circle cx="400" cy="140" r="33" fill="#fff"/>'''
 rings=''
 for r,w,c in [(112,27,'pink'),(77,25,'lime'),(44,23,'cyan')]:
  rings+=f'<circle cx="400" cy="240" r="{r}" fill="none" stroke="url(#{c})" stroke-width="{w}"/>'
  # Fine directional cut with a short arrow, aligned at the top of each ring.
  y=240-r
  rings+=f'<path d="M390 {y-4}h13l-6-5m6 5-6 5" fill="none" stroke="#102014" stroke-opacity=".5" stroke-width="3.5" stroke-linecap="round" stroke-linejoin="round"/>'
 body['fitness']=rings
 teeth=''
 for i in range(52):teeth+=f'<path d="M396 112h8l2 17h-12z" fill="#42484e" transform="rotate({i*360/52} 400 240)"/>'
 teeth+='''<circle cx="400" cy="240" r="112" fill="#444b52"/><circle cx="400" cy="240" r="97" fill="url(#silver)"/><circle cx="400" cy="240" r="86" fill="#3c4349"/><circle cx="400" cy="240" r="72" fill="url(#silver)"/><circle cx="400" cy="240" r="61" fill="#3d444a"/>'''
 for i in range(3):
  teeth+=f'<path d="M394 237q-10-47 21-66l18 13q-29 14-21 48l51 40-14 17-54-39q-9-5-1-13z" fill="url(#silver)" transform="rotate({i*120} 400 240)"/>'
 body['settings']=teeth
 petals=''
 for i,c in enumerate(['#ffc42c','#ff9c28','#f46b42','#ec4f83','#bd6ba8','#7478c2','#5db1d7','#77bd76']):
  petals+=f'<ellipse cx="400" cy="169" rx="54" ry="77" fill="{c}" fill-opacity=".82" transform="rotate({45*i} 400 240)"/>'
 body['photos']=petals
 # Legacy iTunes tiles in the user's reference use wordmarks rather than a clapperboard/TV glyph.
 # They remain optional catalog artwork, not added apps.
 for record in records:
  if record.get('collection')!='native' or record['id']=='apple-tv':continue
  ident=record['id'];p=src/(ident+'.svg');old=p.read_text()
  oldbody=old.split('<path fill="url(#bg)" d="M0 0h800v480H0z"/>',1)[1].rsplit('</svg>',1)[0]
  colors=re.findall(r'<stop[^>]*stop-color="([^"]+)"',old)[:2]
  colors=palette.get(ident,colors)
  defs=definitions.replace('TOP',colors[0]).replace('BOTTOM',colors[1])
  symbol=body.get(ident,oldbody)
  start='<svg xmlns="http://www.w3.org/2000/svg" width="800" height="480" viewBox="0 0 800 480">'
  bg='<path fill="url(#bg)" d="M0 0h800v480H0z"/>'
  svg=start+defs+bg+symbol+'</svg>';p.write_text(svg)
  cairosvg.svg2png(bytestring=svg.encode(),write_to=str(out/record['file']))
  for name,art in [('background',bg),('foreground',symbol)]:
   cairosvg.svg2png(bytestring=(start+defs+art+'</svg>').encode(),write_to=str(layers/(ident+'-'+name+'.png')))
  record['revision']='tvos18-v4'
  record['background']='layers/'+ident+'-background.png';record['foreground']='layers/'+ident+'-foreground.png'
  record['source']='Original Hume tvOS 18-inspired vector; shape refined against supplied references, not extracted Apple artwork'
