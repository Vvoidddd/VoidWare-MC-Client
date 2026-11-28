"""Exercise publication with disposable payloads, never the user's Minecraft installation."""
import hashlib
import json
import os
from pathlib import Path
import shutil
import subprocess
import sys
import tempfile
import unittest
import zipfile


class PublicationTest(unittest.TestCase):
    def test_manifest_matches_installer_payload_and_rejects_wrong_build(self):
        with tempfile.TemporaryDirectory() as temporary:
            root = Path(temporary)
            (root / 'tools').mkdir()
            shutil.copy2(Path(__file__).with_name('build-site.py'), root / 'tools/build-site.py')
            (root / 'site').mkdir()
            (root / 'site/index.html').write_text('<a href="downloads/voidware.jar">JAR</a> __BUILD_SHA__')
            (root / 'docs/screenshots').mkdir(parents=True)
            bundle = root / 'build/installer/bundle'
            bundle.mkdir(parents=True)
            installer = bundle.parent / 'VoidWare-Setup-windows-x64.exe'
            installer.write_bytes(b'installer fixture')
            installer.with_suffix('.exe.sha256').write_text(hashlib.sha256(installer.read_bytes()).hexdigest())
            with zipfile.ZipFile(bundle / 'voidware.jar', 'w') as jar:
                jar.writestr('fabric.mod.json', '{"id":"voidware"}')
                jar.writestr('voidware-build.properties', 'build=123\nrevision=' + 'a' * 40 + '\nminecraft=1.21.11\nloader=0.20.1\napi=0.141.6+1.21.11\n')
            env = dict(os.environ, GITHUB_RUN_ID='123', GITHUB_SHA='a' * 40)
            def run():
                return subprocess.run([sys.executable, str(root / 'tools/build-site.py')], env=env, capture_output=True, text=True)
            result = run()
            self.assertEqual(result.returncode, 0, result.stderr)
            manifest = json.loads((root / 'build/site/update.json').read_text())
            jar_bytes = (root / 'build/site/downloads/voidware.jar').read_bytes()
            self.assertEqual(manifest['sha256'], hashlib.sha256(jar_bytes).hexdigest())
            self.assertEqual(manifest['size'], len(jar_bytes))
            self.assertEqual(manifest['build'], 123)
            self.assertEqual((root / 'build/site/downloads' / manifest['url'].split('/')[-1]).read_bytes(), jar_bytes)
            env['GITHUB_SHA'] = 'b' * 40
            self.assertNotEqual(run().returncode, 0, 'A different commit must not publish this JAR')
            env['GITHUB_SHA'] = 'a' * 40
            installer.write_bytes(b'corrupt payload')
            self.assertNotEqual(run().returncode, 0, 'Corrupt installers must not publish an update')


if __name__ == '__main__':
    unittest.main()
