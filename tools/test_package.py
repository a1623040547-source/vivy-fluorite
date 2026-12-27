"""Independent negative samples. Only ephemeral copies of user-visible sources are edited."""
import shutil, sys, tempfile, unittest
from pathlib import Path
import package
repo=Path(sys.argv.pop(1)).resolve()
class Payload(unittest.TestCase):
 def test_baseline(self):
    self.assertEqual(package.build(repo),(package.root/'dist/fluorite.patch.txt').read_bytes())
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
