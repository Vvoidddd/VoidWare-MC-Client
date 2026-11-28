"""Package the static site with the tested installer; reject missing or corrupt downloads."""
import hashlib
import json
from html.parser import HTMLParser
import os
from pathlib import Path
import re
import shutil
import zipfile

root = Path(__file__).resolve().parents[1]
output = root / 'build/site'
output.mkdir(parents=True, exist_ok=True)
shutil.copytree(root / 'site', output, dirs_exist_ok=True)
shutil.copytree(root / 'docs/screenshots', output / 'screenshots', dirs_exist_ok=True)
downloads = output / 'downloads'
downloads.mkdir(exist_ok=True)
for name in ('VoidWare-Setup-windows-x64.exe', 'VoidWare-Setup-windows-x64.exe.sha256'):
    shutil.copy2(root / 'build/installer' / name, downloads / name)
installer = downloads / 'VoidWare-Setup-windows-x64.exe'
expected = (downloads / (installer.name + '.sha256')).read_text(encoding='utf-8-sig').split()[0]
if hashlib.sha256(installer.read_bytes()).hexdigest().lower() != expected.lower():
    raise ValueError('Installer checksum does not match; refusing publication.')
sha = os.environ.get('GITHUB_SHA', 'local-preview')
if sha != 'local-preview' and not re.fullmatch(r'[0-9a-f]{40}', sha):
    raise ValueError('Invalid build SHA')
run = os.environ.get('GITHUB_RUN_ID', '')
if run and not run.isdigit():
    raise ValueError('Invalid run ID')
run_url = 'https://github.com/Vvoidddd/VoidWare-MC-Client/actions' + ('/runs/' + run if run else '')
jar = root / 'build/installer/bundle/voidware.jar'
with zipfile.ZipFile(jar) as archive:
    build = dict(line.split('=', 1) for line in archive.read('voidware-build.properties').decode().splitlines() if '=' in line)
    metadata = json.loads(archive.read('fabric.mod.json'))
if metadata['id'] != 'voidware' or (run and (build['build'] != run or build['revision'] != sha)):
    raise ValueError('JAR does not belong to this verified build')
digest = hashlib.sha256(jar.read_bytes()).hexdigest()
immutable = 'voidware-' + digest + '.jar'
for name in ('voidware.jar', immutable):
    shutil.copy2(jar, downloads / name)
    (downloads / (name + '.sha256')).write_text(digest + '  ' + name + '\n', encoding='utf-8')
manifest = dict(build=int(build['build']), revision=build['revision'], minecraft=build['minecraft'],
                loader=build['loader'], api=build['api'], sha256=digest, size=jar.stat().st_size,
                url='https://vvoidddd.github.io/VoidWare-MC-Client/downloads/' + immutable)
(output / 'update.json').write_text(json.dumps(manifest, indent=2) + '\n', encoding='utf-8')
page = output / 'index.html'
html = page.read_text(encoding='utf-8').replace('__BUILD_SHA__', sha).replace('__BUILD_SHORT__', sha[:7]).replace('__RUN_URL__', run_url)
page.write_text(html, encoding='utf-8')

class CheckLinks(HTMLParser):
    def handle_starttag(self, tag, attrs):
        for key, value in attrs:
            if key in ('src', 'href') and value and not value.startswith(('https://', '#')):
                target = (output / value).resolve()
                if not target.is_relative_to(output.resolve()) or not target.is_file():
                    raise ValueError('Missing or unsafe site asset: ' + value)

CheckLinks().feed(html)
print('Site packaged: local asset links and installer SHA-256 verified.')
