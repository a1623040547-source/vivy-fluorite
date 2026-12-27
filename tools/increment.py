"""Build an update between reviewed Fluorite Git revisions. No host writes."""
from pathlib import Path
from package import git,root,base
from tempfile import TemporaryDirectory
import argparse,json,hashlib
p=argparse.ArgumentParser(description=__doc__)
p.add_argument('upstream')
p.add_argument('old',help='local theme git revision currently installed')
p.add_argument('output',type=Path)
a=p.parse_args()
revision=git(root,'rev-parse','--verify','--end-of-options',a.old+'^{commit}').strip().decode()
old=git(root,'show',revision+':dist/fluorite.patch.txt')
current=git(root,'show','HEAD:dist/fluorite.patch.txt')
def prepare(folder,patch):
    git(folder,'init','-q')
    git(folder,'fetch','-q','--no-tags','--depth=1',str(Path(a.upstream).resolve()),base)
    git(folder,'checkout','--quiet','--detach','FETCH_HEAD')
    git(folder,'apply','--index','-',content=patch)
    version=json.loads((folder/'application/skills/fluorite/skill.json').read_text())['version']
    if json.loads((folder/'.skill/skills.json').read_text())['fluorite']!=version:raise ValueError('binding drift')
    return version,git(folder,'write-tree').strip().decode()
with TemporaryDirectory() as d:
    folder=Path(d)
    (folder/'target').mkdir()
    oldver,prior=prepare(folder/'target',old)
    git(folder/'target','apply','--index','--reverse','-',content=old)
    git(folder/'target','apply','--index','-',content=current)
    target=git(folder/'target','write-tree').strip().decode()
    newver=json.loads((folder/'target/application/skills/fluorite/skill.json').read_text())['version']
    if newver==oldver or json.loads((folder/'target/.skill/skills.json').read_text())['fluorite']!=newver:
        raise ValueError('expected a different version with matching binding')
    patch=git(folder/'target','diff','-U2','--no-renames','--binary',prior,target)
    git(folder/'target','apply','--index','--reverse','-',content=patch)
    if git(folder/'target','write-tree').strip().decode()!=prior:raise ValueError('reverse mismatch')
    git(folder/'target','apply','--index','-',content=patch)
    if git(folder/'target','write-tree').strip().decode()!=target:raise ValueError('result mismatch')
    with a.output.open('xb') as out:out.write(patch)
    print(oldver,'->',newver,len(patch),hashlib.sha256(patch).hexdigest())
