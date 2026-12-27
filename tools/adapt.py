"""Prepare a review-only source delta. Never write the target or execute imported code."""
import argparse, json, subprocess, tempfile, hashlib
from pathlib import Path
from package import root,git
from check_embedded import read,unique
BIND='.skill/skills.json'

def put(folder,path,data):
    f=folder/path
    if not path or path.startswith('/') or any(x in ('','.','..','.git') for x in path.split('/')):
        raise ValueError('Unsafe source path')
    if data is None:
        f.unlink()
    else:
        f.parent.mkdir(exist_ok=True,parents=True)
        f.write_bytes(data)

def materialize(folder,state):
    folder.mkdir()
    for path,value in state.items():put(folder,path,value)

def snapshot(folder):
    return {f.relative_to(folder).as_posix():f.read_bytes() for f in folder.rglob('*') if f.is_file()}

def edition(folder,base,patch):
    materialize(folder,base)
    if patch:
        git(folder,'apply','--no-index','-',content=patch)
    return snapshot(folder)

def binding(old,live,new):
    before,current,after=[json.loads(v if v is not None else b'{}',object_pairs_hook=unique) for v in (old,live,new)]
    for key in before.keys()|after.keys():
        if before.get(key)==after.get(key):continue
        if current.get(key) not in (before.get(key),after.get(key)):raise ValueError('binding changed')
        if key in after:current[key]=after[key]
        else:current.pop(key,None)
    if not current and new is None:return None
    return (json.dumps(current,ensure_ascii=False,separators=(',',':'))+'\n').encode()

def adapt(base,current,previous,target):
    with tempfile.TemporaryDirectory() as d:
        t=Path(d)
        old=edition(t/'before',base,previous)
        new=edition(t/'after',base,target)
        work=t/'work'
        materialize(work,current)
        git(work,'init','-q')
        git(work,'add','-f','--','.')
        start=git(work,'write-tree').strip().decode()
        conflicts=[]
        for k in sorted(old.keys()|new.keys()):
            a,b,c=old.get(k),current.get(k),new.get(k)
            # An unchanged release asset can still be missing in the actual project.
            if k not in base and a is not None and c is not None and b is None and k!=BIND:
                conflicts.append(k);continue
            if a==c or b==c:continue
            if a==b:result=c
            elif k==BIND:
                try:result=binding(a,b,c)
                except ValueError:conflicts.append(k);continue
            elif None in (a,b,c) or any(b'\0' in x for x in (a,b,c)):
                conflicts.append(k);continue
            else:
                merge=subprocess.run(['git','merge-file','-p',work/k,t/'before'/k,t/'after'/k],stdout=subprocess.PIPE)
                if merge.returncode:conflicts.append(k);continue
                result=merge.stdout
            put(work,k,result)
        refs=json.loads((work/BIND).read_bytes(),object_pairs_hook=unique) if (work/BIND).exists() else {}
        manifest=work/'application/skills/fluorite/skill.json'
        if target:
            if not manifest.exists() or refs.get('fluorite')!=json.loads(manifest.read_bytes()).get('version'):
                conflicts.append('fluorite manifest/binding mismatch')
        elif 'fluorite' in refs:
            conflicts.append('fluorite binding not removed')
        if conflicts:raise ValueError('Review overlapping edits: '+', '.join(conflicts))
        git(work,'add','-f','-A')
        patch=git(work,'diff','--cached','--no-renames','--binary','-U2',start)
        if not patch:raise ValueError('No source changes')
        end=git(work,'write-tree').strip()
        git(work,'apply','--index','--reverse','-',content=patch)
        if git(work,'write-tree').strip().decode()!=start:raise ValueError('Reverse mismatch')
        git(work,'apply','--index','-',content=patch)
        if git(work,'write-tree').strip()!=end:raise ValueError('Replay mismatch')
        return patch

if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument('base',type=Path,help='original clean APK used to author the release')
    p.add_argument('current',type=Path,help='actual target APK with its own edits')
    p.add_argument('output',type=Path)
    p.add_argument('--previous',type=Path,help='exact patch used for the existing edition')
    p.add_argument('--remove',action='store_true',help='withdraw previous instead of upgrading')
    a=p.parse_args()
    if a.remove and not a.previous:p.error('Withdrawal needs the previous edition')
    delta=adapt(read(a.base),read(a.current),a.previous.read_bytes() if a.previous else None,
                None if a.remove else (root/'dist/fluorite.patch.txt').read_bytes())
    with a.output.open('xb') as out:out.write(delta)
    print(len(delta),hashlib.sha256(delta).hexdigest())
