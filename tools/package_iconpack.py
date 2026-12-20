"""Package the generated assets and create smaller preview sheets by category."""
from pathlib import Path
from PIL import Image, ImageDraw, ImageFont
import json,zipfile
root=Path(__file__).resolve().parents[1];out=root/'assets/iconpack';docs=root/'docs/iconpack';m=json.loads((out/'manifest.json').read_text());docs.mkdir(parents=True,exist_ok=True)
music={'spotify','apple-music','amazon-music','tidal','soundcloud','tunein','bandcamp','deezer'}
games={'nvidia','steam','xbox','playstation'}
tools={'google-play','google-photos','google-drive','firefox','chrome','brave','opera','nordvpn','protonvpn','wireguard','tailscale','openvpn','synology','home-assistant'}
for name,items in [('native',[x for x in m['icons'] if x.get('collection')=='native']),('entertainment',[x for x in m['icons'] if x['id'] not in music|games|tools and x.get('collection')!='native']),('music',[x for x in m['icons'] if x['id'] in music]),('games',[x for x in m['icons'] if x['id'] in games]),('utilities',[x for x in m['icons'] if x['id'] in tools])]:
 font=ImageFont.truetype(str(root/'assets/fonts/Inter-Medium.ttf'),22)
 sheet=Image.new('RGB',(1440,((len(items)+3)//4)*255),(22,25,32));d=ImageDraw.Draw(sheet)
 for i,r in enumerate(items):
  x=(i%4)*360+20;y=(i//4)*255+15;tile=Image.open(out/r['file']).resize((320,192),Image.Resampling.LANCZOS);mask=Image.new('L',tile.size);ImageDraw.Draw(mask).rounded_rectangle((0,0,319,191),radius=round(320*m.get('cornerRadiusRatio',.10)),fill=255);sheet.paste(tile,(x,y),mask);d.text((x,y+201),r['id'],font=font,fill='white')
 sheet.save(docs/(name+'.png'))
 with zipfile.ZipFile(docs/(name+'.zip'),'w',zipfile.ZIP_DEFLATED) as z:
  z.writestr('manifest.json',json.dumps(dict(m,icons=items),indent=2))
  for r in items:z.write(out/r['file'],r['file'])
with zipfile.ZipFile(docs/'hume-tv-icons-v5.zip','w',zipfile.ZIP_DEFLATED) as z:
 for p in out.glob('*.png'):z.write(p,p.name)
 z.write(out/'manifest.json','manifest.json');z.write(out/'README.md','README.md')
 for source in (out/'sources/native').glob('*.svg'):z.write(source,'sources/native/'+source.name)
 for layer in (out/'layers').glob('*.png'):z.write(layer,'layers/'+layer.name)
print('Exported five categories and complete pack')
