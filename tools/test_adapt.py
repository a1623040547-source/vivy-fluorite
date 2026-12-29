"""Adversarial edits applied in throwaway trees, using the release's real patch."""
from adapt import *
from check_embedded import read
import sys,unittest
base=read(sys.argv.pop(1))
patch=(root/'dist/fluorite.patch.txt').read_bytes()
def apply(src,delta):
    with tempfile.TemporaryDirectory() as tmp:return edition(Path(tmp)/'tree',src,delta)
class Adapting(unittest.TestCase):
    def test_seeded_base(self):
        seeded={**base,BIND:b'{"existing":"1.0.0"}'}
        themed=apply(seeded,patch)
        self.assertEqual(json.loads(themed[BIND]),{'existing':'1.0.0','fluorite':'1.0.0'})
        self.assertEqual(apply(themed,adapt(seeded,themed,patch,None)),seeded)
        with self.assertRaisesRegex(ValueError,'existing Fluorite binding'):
            apply(themed,patch)
    def test_another_binding_survives_both_ways(self):
        live={**base,BIND:b'{"companion":"2.0"}\n'}
        live['application/skills/companion/skill.json']=b'{"id":"companion"}'
        themed=apply(live,adapt(base,live,None,patch))
        self.assertEqual(json.loads(themed[BIND])['companion'],'2.0')
        self.assertEqual(live,apply(themed,adapt(base,themed,patch,None)))
    def test_same_component_different_edit(self):
        path='android/app/SessionMenu.kt'
        live={**base,path:b'// retained host customization\n'+base[path]}
        combined=apply(live,adapt(base,live,None,patch))
        self.assertEqual(combined[path],b'// retained host customization\n'+apply(base,patch)[path])
    def test_conflicting_edits_report_all(self):
        live={**base,BIND:b'{"fluorite":"fork"}', 'android/app/res/drawable-nodpi/fluorite.webp':b'local art'}
        with self.assertRaisesRegex(ValueError,'skills.json.*fluorite.webp'):adapt(base,live,None,patch)
    def test_do_not_remove_a_modified_module(self):
        live=apply(base,patch)
        live['application/skills/fluorite/native/FluoriteModule.kt']+=b'// custom\n'
        with self.assertRaisesRegex(ValueError,'FluoriteModule.kt'):adapt(base,live,patch,None)
    def test_missing_unchanged_native_dependency(self):
        live=apply(base,patch)
        del live['android/app/FluoriteStage.kt']
        with self.assertRaisesRegex(ValueError,'FluoriteStage.kt'):adapt(base,live,patch,patch)
    def test_repeat(self):
        with self.assertRaisesRegex(ValueError,'No source changes'):adapt(base,apply(base,patch),None,patch)
if __name__=='__main__':unittest.main()
