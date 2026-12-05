"""Prepare the local game folder from the release, preserving existing saves and settings."""
from argparse import ArgumentParser
from pathlib import Path, PurePosixPath
from zipfile import ZipFile
import hashlib, json, os, shutil, tempfile
from release import DIST, JAR_NAME, ROOT, WORLD, SMFT, pack_path, checksum, atomic

def prepare(smft,verify):
    game=ROOT/'runs'/('verify-smft' if verify else 'play-smft' if smft else 'play')
    game.mkdir(parents=True,exist_ok=True)
    archive=pack_path(smft)
    checksum_file='SMFT-SHA256SUMS.txt' if smft else 'SHA256SUMS.txt'
    hashes=dict(line.split('  ')[::-1] for line in (DIST/checksum_file).read_text().splitlines())
    if checksum(archive)!=hashes[archive.name]: raise ValueError('Release SHA-256 mismatch')
    with ZipFile(archive) as z:
        index=json.loads(z.read('modrinth.index.json'))
        for dep in index['files']:
            path=PurePosixPath(dep['path'])
            if len(path.parts)!=2 or path.parts[0]!='mods' or path.name!=Path(path.name).name: raise ValueError(path)
            source=SMFT/'.runtime/client/mods'/path.name; target=game/'mods'/path.name
            if checksum(source,'sha512')!=dep['hashes']['sha512']: raise ValueError('SMFT source mismatch: '+source.name)
            if target.exists() and checksum(target,'sha512')!=dep['hashes']['sha512']: raise ValueError('Existing mod differs: '+target.name)
            if not target.exists():atomic(target,source.read_bytes())
        world=game/'saves'/WORLD
        missing_world=not world.exists()
        for name in z.namelist():
            path=PurePosixPath(name)
            if len(path.parts)<2 or path.parts[0] not in ('client-overrides','overrides'):continue
            rel=Path(*path.parts[1:])
            target=(game/rel).resolve()
            if not target.is_relative_to(game.resolve()):raise ValueError(name)
            if rel.parts[0]=='saves' or rel==Path('mods',JAR_NAME):continue
            if not target.exists(): atomic(target,z.read(name))
        if missing_world:
            world.parent.mkdir(parents=True,exist_ok=True)
            with tempfile.TemporaryDirectory(dir=world.parent) as stage:
                tmp=Path(stage)/WORLD;tmp.mkdir()
                prefix='client-overrides/saves/'+WORLD+'/'
                for name in z.namelist():
                    if name.startswith(prefix):
                        target=(tmp/name[len(prefix):]).resolve()
                        if not target.is_relative_to(tmp):raise ValueError(name)
                        atomic(target,z.read(name))
                if not (tmp/'level.dat').exists():raise ValueError('Missing demo world')
                tmp.rename(world)
    if verify:
        options=game/'options.txt'
        atomic(options,b'version:4790\nlang:en_us\nonboardAccessibility:false\npauseOnLostFocus:false\nrenderDistance:5\nsimulationDistance:5\nguiScale:3\ntutorialStep:none\nkey_key.findme.search:key.keyboard.t\n')
    print('Ready:',game)
if __name__=='__main__':
    ap=ArgumentParser();ap.add_argument('--smft',action='store_true');ap.add_argument('--verify',action='store_true');a=ap.parse_args()
    prepare(a.smft,a.verify)
