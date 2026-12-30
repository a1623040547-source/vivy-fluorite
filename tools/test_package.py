"""Independent negative samples. Only ephemeral copies of user-visible sources are edited."""
import shutil, sys, tempfile, unittest
from pathlib import Path
import package
repo=Path(sys.argv.pop(1)).resolve()
class Payload(unittest.TestCase):
 def test_baseline(self):
    self.assertEqual(package.build(repo),(package.root/'dist/fluorite.patch.txt').read_bytes())
 def test_release_roundtrip(self):
    with tempfile.TemporaryDirectory() as tmp:
        t=Path(tmp)
        git=package.git
        git(t,'init','-q')
        git(t,'fetch','-q','--no-tags','--depth=1',str(repo),package.base)
        git(t,'checkout','--quiet','--detach','FETCH_HEAD')
        artifact=(package.root/'dist/fluorite.patch.txt').read_bytes()
        from xml.etree import ElementTree
        resources=t/'android/app/res/values'
        def keys():
            return {(node.tag,node.get('name')) for f in resources.glob('*.xml')
                    for node in ElementTree.parse(f).getroot() if node.get('name')}
        required=keys()
        git(t,'apply','--index','-',content=artifact)
        self.assertFalse(required-keys(), 'theme removed host resources')
        self.assertTrue((t/'application/skills/fluorite/skill.json').is_file())
        git(t,'apply','--index','--reverse','-',content=artifact)
        self.assertEqual(git(t,'status','--porcelain'),b'')
 def test_mismatched_baseline_is_atomic(self):
    with tempfile.TemporaryDirectory() as tmp:
        t=Path(tmp)
        git=package.git
        git(t,'init','-q')
        git(t,'fetch','-q','--no-tags','--depth=1',str(repo),'c1b67ddf059e4a6619aa9d90bb5db01f21d3d7b0')
        git(t,'checkout','--quiet','--detach','FETCH_HEAD')
        with self.assertRaises(package.subprocess.CalledProcessError):
            git(t,'apply','--index','-',content=(package.root/'dist/fluorite.patch.txt').read_bytes())
        self.assertEqual(git(t,'status','--porcelain'),b'')
 def test_version_is_derived(self):
    import json
    import re
    meta=json.loads((package.root/'application/skills/fluorite/skill.json').read_text())
    patch=(package.root/'dist/fluorite.patch.txt').read_text()
    binding=re.search(r'^\+(\{"fluorite":"[^"]+"\})$',patch,re.M)
    self.assertIsNotNone(binding)
    self.assertEqual(json.loads(binding[1]),{meta['id']:meta['version']})
    self.assertFalse((package.root/'overlay/.skill/skills.json').exists())
 def test_reject(self):
    home=package.root
    with tempfile.TemporaryDirectory() as d:
        package.root=Path(d)
        try:
            for part in ('design','overlay','application'):
                shutil.copytree(home/part,package.root/part)
            shutil.copy(home/'overlay.patch',package.root)
            p=package.root/'overlay/android/app/res/drawable-nodpi/fluorite.webp'
            raw=p.read_bytes()
            p.write_bytes(raw[:-1]+bytes([raw[-1]^1]))
            with self.assertRaises(ValueError):package.build(repo)
            p.unlink()
            with self.assertRaises(FileNotFoundError):package.build(repo)
        finally: package.root=home
if __name__=='__main__':unittest.main()
