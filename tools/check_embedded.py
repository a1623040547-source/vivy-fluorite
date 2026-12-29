"""Compare a clean host APK and a newly built APK against the local release."""
import argparse,json,tempfile,zipfile,base64,subprocess,hashlib
from pathlib import Path
def unique(items):
    if len(dict(items))!=len(items):raise ValueError('duplicate key')
    return dict(items)
def apply_source(folder,patch):
    # Creator applies a release's one-entry binding to an empty path, then
    # merges it with the existing host pins. Review deltas already include them.
    path=folder/'.skill/skills.json'
    create=b'diff --git a/.skill/skills.json b/.skill/skills.json\nnew file mode 100644\n'
    pins=None
    if path.exists() and patch.startswith(create):
        pins=json.loads(path.read_bytes(),object_pairs_hook=unique)
        if not isinstance(pins,dict) or 'fluorite' in pins:raise ValueError('existing Fluorite binding')
        path.unlink()
    subprocess.run(['git','apply','--no-index','-'],input=patch,cwd=folder,check=True)
    if pins is not None:
        added=json.loads(path.read_bytes(),object_pairs_hook=unique)
        if not isinstance(added,dict) or set(added)!={'fluorite'}:raise ValueError('unexpected release binding')
        pins.update(added)
        path.write_text(json.dumps(pins,ensure_ascii=False,sort_keys=True,separators=(',',':')))

def read(path):
    with zipfile.ZipFile(path) as z:
        assert len(z.namelist())==len(set(z.namelist()))
        src=json.loads(z.read('assets/source.json'),object_pairs_hook=unique)
        return {k:base64.b64decode(v.removeprefix('base64:'),validate=True)
                if k.endswith(('.webp','.png','.jpg')) else v.encode() for k,v in src.items()}
if __name__=="__main__":
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument("host",type=Path)
    parser.add_argument("themed",type=Path)
    parser.add_argument("--restored",type=Path,help="APK rebuilt on the same baseline after reversing the theme")
    parser.add_argument('--patch',type=Path,help='reviewed delta for a customized project')
    args=parser.parse_args()
    a,b=map(read,(args.host,args.themed))
    patch=args.patch.resolve() if args.patch else Path(__file__).resolve().parents[1]/'dist/fluorite.patch.txt'
    with tempfile.TemporaryDirectory() as tmp:
        d=Path(tmp).resolve()
        for k,v in a.items():
            dst=d/k
            if dst.resolve()==d or d not in dst.resolve().parents:raise ValueError(k)
            dst.parent.mkdir(parents=True,exist_ok=True)
            dst.write_bytes(v)
        apply_source(d,patch.read_bytes())
        expected={p.relative_to(d).as_posix():p.read_bytes() for p in d.rglob('*') if p.is_file()}
        delta=[k for k in expected.keys()|b.keys() if expected.get(k)!=b.get(k)]
        print('base',len(a),'actual',len(b),'mismatch',delta)
        if delta:raise SystemExit(1)
        print('matched',hashlib.sha256(patch.read_bytes()).hexdigest())

    if args.restored:
        restored=read(args.restored)
        changed=sorted(k for k in a.keys()|restored.keys() if a.get(k)!=restored.get(k))
        print('restored',len(restored),'mismatch',changed)
        if changed:raise SystemExit(1)
