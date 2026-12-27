"""Compile a throwaway merged Android resource tree and inspect the Fluorite artwork."""
import sys, tempfile, subprocess, shutil, re, math
from pathlib import Path
from xml.etree import ElementTree as ET

root = Path(__file__).resolve().parent
host, sdk = map(Path, sys.argv[1:3])
aapt = sdk / 'build-tools/36.0.0/aapt2'
ns = '{http://schemas.android.com/apk/res/android}'
with tempfile.TemporaryDirectory(dir=root) as tmp:
    work = Path(tmp)
    source = work / 'res'
    shutil.copytree(host / 'android/app/res', source)
    shutil.copytree(root / 'android/app/res', source, dirs_exist_ok=True)
    for name, radius in [('vi_mono',33),('vivy',33),('vi_launch',36)]:
        tree = ET.parse(source / 'drawable' / (name+'.xml'))
        coords = [tuple(map(float, pair)) for node in tree.getroot() for pair in
                  re.findall(r'([\d.]+),([\d.]+)', node.get(ns+'pathData'))]
        assert max(math.hypot(x-54, y-54) for x,y in coords) <= radius
        assert [(min(axis), max(axis)) for axis in zip(*coords)] == [(30,78),(37,74)]
    assert [item.tag for item in ET.parse(source/'layout/vi_pending.xml').getroot()] == ['ImageView','TextView']
    manifest = work / 'AndroidManifest.xml'
    manifest.write_text((host/'android/app/AndroidManifest.xml').read_text().replace('<manifest ', '<manifest package="app.vivy.android.dev" ', 1))
    subprocess.run([aapt,'compile','--dir',source,'-o',work/'res.zip'],check=True)
    subprocess.run([aapt,'link','-I',sdk/'platforms/android-36/android.jar','--manifest',manifest,
                    '--min-sdk-version','26','-o',work/'preview.apk',work/'res.zip'],check=True)
    print('bounds, children, AAPT2 compile/link OK. Resource package bytes', (work/'preview.apk').stat().st_size)
