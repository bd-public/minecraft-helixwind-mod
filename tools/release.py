"""Package original assets and a private SMFT profile from its verified local lock."""
from pathlib import Path
import argparse, gzip, hashlib, json, shutil, tempfile, zipfile
from urllib.parse import urlsplit

ROOT=Path(__file__).resolve().parents[1]
DIST=ROOT/'dist'
VERSION='0.1.0'
JAR_NAME=f'helixwild-26.1.2-{VERSION}.jar'
WORLD='Helixwild Field Station'
SMFT=ROOT.parent/'smft'/'prototip'
SOURCE_WORLD=ROOT/'runs/exhibit/saves'/WORLD

def checksum(path,algo='sha256'):
    with path.open('rb') as f: return hashlib.file_digest(f,algo).hexdigest()

def verified_mods():
    lock=json.loads((SMFT/'mods.lock.json').read_text(encoding='utf8'))
    if (lock['minecraft'],lock['neoforge'],lock['java']) != ('26.1.2','26.1.2.129',25):
        raise ValueError('SMFT version mismatch')
    entries=[]
    for m in lock['mods']:
        if m['key']=='helix': continue
        p=SMFT/'.runtime/client/mods'/m['file']
        if p.name!=m['file'] or checksum(p)!=m['sha256'] or urlsplit(m['url']).scheme!='https':
            raise ValueError('Lock mismatch: '+p.name)
        entries.append((p,m))
    return entries

def save_files(full=False):
    if not (SOURCE_WORLD/'level.dat').is_file(): raise ValueError('Demo world missing')
    for p in sorted(SOURCE_WORLD.rglob('*')):
        rel=p.relative_to(SOURCE_WORLD)
        if p.is_file() and p.name!='session.lock' and not p.name.endswith('_old') and rel.parts[0]!='players':
            source=p
            if rel.as_posix()=='data/minecraft/game_rules.dat':
                # Normalize exports from the first studio run; new captures already set this rule.
                name=b'minecraft:respawn_radius'
                field=b'\x03'+len(name).to_bytes(2,'big')+name
                raw=gzip.decompress(p.read_bytes()); pos=raw.index(field)+len(field)
                assert raw.count(field)==1
                clean=raw[:pos]+bytes(4)+raw[pos+4:]
                source=ROOT/'build/demo-export/game_rules.dat'
                atomic(source,gzip.compress(clean,mtime=0))
            if full and rel.as_posix()=='level.dat':
                verified=ROOT/'runs/verify-smft'
                checked=verified/'saves'/WORLD/'level.dat'
                if checked.is_file() and (verified/'screenshots/helix-loom.png').exists():
                    source=checked
            yield source,rel

def pack_path(full):
    return DIST/(('SMFT-Helixwild' if full else 'Helixwild')+f'-{VERSION}.mrpack')

def pack(name,full,mods):
    files=[{'path':'mods/'+p.name,'hashes':{a:checksum(p,a) for a in ('sha1','sha512')},
            'downloads':[m['url']],'fileSize':p.stat().st_size} for p,m in mods] if full else []
    index={'formatVersion':1,'game':'minecraft','versionId':VERSION,'name':name,'files':files,
           'dependencies':{'minecraft':'26.1.2','neoforge':'26.1.2.129'}}
    target=pack_path(full)
    with zipfile.ZipFile(target,'w',zipfile.ZIP_DEFLATED,compresslevel=7) as z:
        z.writestr('modrinth.index.json',json.dumps(index,ensure_ascii=False,indent=2))
        z.write(DIST/JAR_NAME,'overrides/mods/'+JAR_NAME)
        for p,rel in save_files(full): z.write(p,'client-overrides/saves/'+WORLD+'/'+rel.as_posix())
        options=''
        if full:
            client=SMFT/'.runtime/client'
            for folder in ('kubejs','config','defaultconfigs'):
                for p in sorted((client/folder).rglob('*')):
                    if p.is_file() and p.suffix not in ('.log','.bak'): z.write(p,'overrides/'+p.relative_to(client).as_posix())
            if (client/'options.txt').is_file(): options=(client/'options.txt').read_text(encoding='utf8')
        options='\n'.join(s for s in options.splitlines() if not s.startswith(('lang:','version:','onboardAccessibility:')))
        z.writestr('client-overrides/options.txt','version:4790\nlang:en_us\nonboardAccessibility:false\n'+options.strip()+'\n')
    with zipfile.ZipFile(target) as z:
        assert z.testzip() is None and len(set(z.namelist()))==len(z.namelist())
        assert hashlib.sha256(z.read('overrides/mods/'+JAR_NAME)).hexdigest()==checksum(DIST/JAR_NAME)
        assert 'client-overrides/saves/'+WORLD+'/level.dat' in z.namelist()
    return target

def atomic(path,data):
    if path.is_file() and path.read_bytes()==data:return
    path.parent.mkdir(parents=True,exist_ok=True)
    with tempfile.NamedTemporaryFile(dir=path.parent,delete=False) as f: f.write(data); tmp=Path(f.name)
    try: tmp.replace(path)
    finally: tmp.unlink(missing_ok=True)

def integrate():
    jar=DIST/JAR_NAME
    raw=jar.read_bytes(); digest=checksum(jar)
    lockfile=SMFT/'mods.lock.json'; lock=json.loads(lockfile.read_text(encoding='utf8'))
    entries=[m for m in lock['mods'] if m['key']=='helix']
    entry={'key':'helix','file':JAR_NAME,'local':'local-mods/'+JAR_NAME,'sha256':digest,'ids':['helix']}
    previous={
        "helixwild-26.1.2-1.2.0.jar":"6b2921a2869c9d0abaa25601bedeb59edd14555747dc50be3f69cc835a37da69",
        'helix-foundry-26.1.2-1.0.0.jar':'8fa767aa5e4390427194afbb7727965f95abedc3687ce1aa8d062d427edb72ce',
        'helix-foundry-26.1.2-1.1.0.jar':'cf2afd017e8831720c343a27ca285250c1d047231fd2a4f6677ccfeab481067c',
    }
    if entries and (len(entries)!=1 or entries[0]['file'] not in {*previous,JAR_NAME}): raise ValueError('Unknown Helix version')
    allowed={digest}|{m['sha256'] for m in entries}
    targets=[SMFT/'local-mods'/JAR_NAME,SMFT/'.runtime/staging'/JAR_NAME]+[SMFT/'.runtime'/side/'mods'/JAR_NAME for side in ('client','server')]
    for p in targets:
        if p.exists() and checksum(p) not in allowed: raise ValueError('Untracked modification: '+str(p))
    old_files=[p.with_name(name) for p in targets for name in previous if p.with_name(name).exists()]
    for old in old_files:
        if checksum(old)!=previous[old.name]:
            raise ValueError('Modified previous release: '+str(old))
        backup=old.with_suffix('.jar.previous')
        if backup.exists() and checksum(backup)!=checksum(old):
            raise ValueError('Existing backup differs: '+str(backup))
    script=SMFT/'prepare.py'; code=script.read_bytes()
    old=b'request = urllib.request.Request(artifact["url"], headers='
    line=b'source_url = (ROOT / artifact["local"]).as_uri() if "local" in artifact else artifact["url"]'
    if line not in code:
        if code.count(old)!=1: raise ValueError('SMFT preparation script layout changed')
        newline=b'\r\n' if b'\r\n' in code else b'\n'
        code=code.replace(old,line+newline+b'    request = urllib.request.Request(source_url, headers=')
    # The original prototype may contain a modern key name in an unversioned options file.
    # Minecraft otherwise interprets the key as an ancient numeric LWJGL binding.
    marker=b'        binding = "key_key.findme.search:"'
    if marker in code and b'current = "version:4790' not in code:
        newline=b'\r\n' if b'\r\n' in code else b'\n'
        prepared=b'        if not any(line.startswith("version:") for line in current.splitlines()):'+newline+b'            current = "version:4790\\n" + current'+newline+b'            options.write_text(current, encoding="utf-8")'+newline
        code=code.replace(marker,prepared+marker)
    options_path=SMFT/'.runtime/client/options.txt'
    original=options_path.read_bytes() if options_path.exists() else b''
    if b'key.keyboard.' in original and not any(x.startswith(b'version:') for x in original.splitlines()):
        original=b'version:4790\n'+original
    if not any(x.startswith(b'lang:') for x in original.splitlines()):
        original=original.rstrip(b'\r\n')+b'\nlang:en_us\n'
    atomic(options_path,original)
    for p in targets: atomic(p,raw)
    for old in old_files: old.replace(old.with_suffix('.jar.previous'))
    atomic(script,code)
    if entries: lock['mods'][lock['mods'].index(entries[0])]=entry
    else: lock['mods'].append(entry)
    atomic(lockfile,(json.dumps(lock,ensure_ascii=False,indent=2)+'\n').encode())
    save=SMFT/'.runtime/client/saves'/WORLD
    if not save.exists():
        save.parent.mkdir(parents=True,exist_ok=True)
        with tempfile.TemporaryDirectory(dir=save.parent) as stage:
            pending=Path(stage)/WORLD; pending.mkdir()
            for p,rel in save_files(True):
                dst=pending/rel; dst.parent.mkdir(parents=True,exist_ok=True);shutil.copy2(p,dst)
            pending.rename(save)
    elif not (save/'session.lock').exists():
        # Upgrade only an untouched, previously installed studio template.
        originals={p.relative_to(SOURCE_WORLD):p for p in SOURCE_WORLD.rglob('*') if p.is_file()}
        existing={p.relative_to(save):p for p in save.rglob('*') if p.is_file()}
        if set(existing)=={rel for _,rel in save_files()} and all(checksum(p)==checksum(originals[rel]) for rel,p in existing.items()):
            for src,rel in save_files(True): atomic(save/rel,src.read_bytes())
    for filename,template in [('PLAY_HELIXWILD.cmd','smft-entry.cmd'),('HELIXWILD.md','smft-handoff.md'),
                              ('OYNA_EVRIM.cmd','smft-entry.cmd'),('EVRIM-ATOLYESI.md','smft-handoff.md')]:
        target=SMFT.parent/filename
        blob=(ROOT/'tools'/template).read_bytes()
        shipped={'EVRIM-ATOLYESI.md':{'86465f8a2271f6cda8a1d3d65cd326ffb6d303693f190a04642f26ffca9ed536','d0bde68f75fde802859fc6014c95337a01febd319d9ed864e46b1a5bf0de681c'},
                 'OYNA_EVRIM.cmd':{'8294c7a558139503ace8d2bc5b186fae815ea3cda0af1f107eede2c85f6e24cd'}}
        if not target.exists() or target.read_bytes()==blob or checksum(target) in shipped.get(filename,set()): atomic(target,blob)
    assert all(checksum(p)==digest for p in targets)
    print('Installed and hash-verified',len(targets),'copies at',SMFT)
    print('Example world:',(save/'level.dat').is_file())

def main():
    ap=argparse.ArgumentParser();ap.add_argument('--install-smft',action='store_true');opt=ap.parse_args()
    mods=verified_mods()
    if opt.install_smft:
        integrate();return
    DIST.mkdir(exist_ok=True);shutil.copy2(ROOT/'build/libs'/JAR_NAME,DIST/JAR_NAME)
    outputs=[DIST/JAR_NAME,pack('Helixwild',False,mods),pack('SMFT Eternity + Helixwild',True,mods)]
    for filename, files in [('SHA256SUMS.txt', outputs[:2]), ('SMFT-SHA256SUMS.txt', outputs[2:])]:
        (DIST/filename).write_text(''.join(checksum(p)+'  '+p.name+'\n' for p in files),encoding='ascii')
    print('Built',[(p.name,p.stat().st_size) for p in outputs])
if __name__=='__main__':main()
