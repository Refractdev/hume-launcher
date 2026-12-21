#!/usr/bin/env python3
"""Compare a locally signed distribution's payload with the CI source build."""
import sys
from zipfile import ZipFile

def payload(path):
    with ZipFile(path) as apk:
        return {item.filename: apk.read(item) for item in apk.infolist()
                if not item.is_dir() and not item.filename.startswith('META-INF/')}

built, signed = map(payload, sys.argv[1:3])
changed = sorted(key for key in built.keys() | signed.keys() if built.get(key) != signed.get(key))
if changed:
    raise SystemExit('Distribution differs from the source build: ' + ', '.join(changed))
print(f'Distribution matches source build: {len(built)} APK entries')
