from html.parser import HTMLParser
from pathlib import Path
from urllib.parse import urlsplit, unquote
import subprocess, shutil, sys
root = Path(__file__).resolve().parents[1] / 'src/main/resources/static'
class Page(HTMLParser):
    def __init__(self): super().__init__(); self.links=[]; self.forms=0
    def handle_starttag(self, tag, attrs):
        attrs=dict(attrs)
        if tag=='form' and 'data-operacao' in attrs: self.forms+=1
        for key in ('href','src'):
            if key in attrs: self.links.append(attrs[key])
pages=list(root.rglob('*.html')); missing=[]; forms=0
for p in pages:
    parser=Page(); parser.feed(p.read_text()); forms+=parser.forms
    for link in parser.links:
        url=urlsplit(link)
        if url.scheme or url.netloc or not url.path: continue
        path=unquote(url.path)
        if path.startswith('/api/'): continue
        dest=root/path.lstrip('/') if path.startswith('/') else p.parent/path
        if not dest.exists(): missing.append((p.relative_to(root),link))
js=list((root/'fazendaweb/js').glob('*.js'))
print(f'{len(pages)} páginas HTML; {forms} formulários data-operacao; {len(js)} scripts JS.')
if shutil.which('node'):
    for p in js: subprocess.run(['node','--check',str(p)],check=True)
    print('Sintaxe JavaScript: OK.')
else: print('Node indisponível; sintaxe JS não verificada.')
for p,link in missing: print(f'REFERÊNCIA AUSENTE: {p}: {link}')
print(f'{len(missing)} referências locais ausentes (href/src).')
sys.exit(bool(missing))
