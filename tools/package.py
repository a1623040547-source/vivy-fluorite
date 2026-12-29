"""Produce one source transaction. Run against a local read-only upstream Git repo."""
from pathlib import Path
import json,argparse,hashlib,shutil,subprocess,tempfile
root=Path(__file__).resolve().parents[1]
base="14b626cb478e3db0441ad717e885b4b7e61c530b"
def git(p,*args,content=None):
    return subprocess.run(['git','-C',str(p),*args],input=content,stdout=subprocess.PIPE,check=True).stdout

def build(repo):
    with tempfile.TemporaryDirectory() as tmp:
        t=Path(tmp)
        git(t,'init','-q')
        git(t,'fetch','-q','--no-tags','--depth=1',str(Path(repo).resolve()),base)
        git(t,'checkout','--quiet','--detach','FETCH_HEAD')
        git(t,'apply','--check',str(root/'overlay.patch'))
        git(t,'apply',str(root/'overlay.patch'))
        for folder in ('overlay','application','design/identity/android'):
            path=root/folder
            dest=t/('' if folder=='overlay' else path.name)
            for f in sorted(path.rglob('*')):
                if not f.is_file():continue
                target=dest/f.relative_to(path)
                if f.is_symlink() or f.name.startswith('.') or not f.suffix in {'.xml','.kt','.json','.svg','.webp'}:
                    raise ValueError(str(f))
                target.parent.mkdir(parents=True,exist_ok=True)
                shutil.copyfile(f,target)
        meta=json.loads((t/'application/skills/fluorite/skill.json').read_text())
        if meta['id']!='fluorite':raise ValueError('unexpected skill')
        (t/'.skill').mkdir(exist_ok=True)
        with (t/'.skill/skills.json').open('x') as bindings:
            bindings.write(json.dumps({meta['id']:meta['version']},separators=(',',':'))+'\n')
        still='android/app/res/drawable-nodpi/fluorite.webp'
        image=(root/'overlay'/still).read_bytes()
        if len(image)>71994 or hashlib.sha256(image).hexdigest()!=(root/'design/portrait.sha256').read_text().strip():
            raise ValueError('review updated art or restore the approved WebP')
        git(t,'add','--','.skill','application','android')
        git(t,'diff','--cached','--check')
        patch=git(t,'diff','--cached','-U2','--binary','--no-ext-diff','--no-renames','--abbrev=12')
        if len(patch.split(b'diff --git '))-1>64:raise ValueError('unsupported release')
        git(t,'apply','--reverse','--check','-',content=patch)
        git(t,'apply','--reverse','-',content=patch)
        git(t,'diff','--exit-code','HEAD','--')
        git(t,'apply','--check','-',content=patch)
        git(t,'apply','-',content=patch)
        if (t/still).read_bytes()!=image:raise ValueError('image payload mismatch')
        return patch

if __name__=='__main__':
    p=argparse.ArgumentParser()
    p.add_argument('upstream')
    p.add_argument('--check',action='store_true')
    a=p.parse_args()
    out=root/'dist/fluorite.patch.txt'
    data=build(a.upstream)
    if a.check:
        if out.read_bytes()!=data:raise SystemExit('stale distribution')
    else:
        out.parent.mkdir(exist_ok=True)
        out.write_bytes(data)
    print(len(data),hashlib.sha256(data).hexdigest())
