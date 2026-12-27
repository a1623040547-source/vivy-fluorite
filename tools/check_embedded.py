"""Compare a clean host APK and a newly built APK against the local release."""
import json,tempfile,zipfile,base64,subprocess,hashlib,sys
from pathlib import Path
def unique(items):
    if len(dict(items))!=len(items):raise ValueError('duplicate key')
    return dict(items)
def read(path):
    with zipfile.ZipFile(path) as z:
        assert len(z.namelist())==len(set(z.namelist()))
        src=json.loads(z.read('assets/source.json'),object_pairs_hook=unique)
        return {k:base64.b64decode(v.removeprefix('base64:'),validate=True)
                if k.endswith(('.webp','.png','.jpg')) else v.encode() for k,v in src.items()}
a,b=map(read,sys.argv[1:3])
patch=Path(__file__).resolve().parents[1]/'dist/fluorite.patch.txt'
with tempfile.TemporaryDirectory() as tmp:
    d=Path(tmp).resolve()
    for k,v in a.items():
        dst=d/k
        if dst.resolve()==d or d not in dst.resolve().parents:raise ValueError(k)
        dst.parent.mkdir(parents=True,exist_ok=True)
        dst.write_bytes(v)
    subprocess.run(['git','apply','--no-index',str(patch)],cwd=d,check=True)
    expected={p.relative_to(d).as_posix():p.read_bytes() for p in d.rglob('*') if p.is_file()}
    delta=[k for k in expected.keys()|b.keys() if expected.get(k)!=b.get(k)]
    print('base',len(a),'actual',len(b),'mismatch',delta)
    if delta:raise SystemExit(1)
    print('matched',hashlib.sha256(patch.read_bytes()).hexdigest())
