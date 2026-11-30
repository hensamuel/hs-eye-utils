"""Verifica os artefatos distribuíveis de cada modloader."""
import json
import sys
import tomllib
import zipfile
from pathlib import Path

loader, jar, version = sys.argv[1:]
root = Path(__file__).resolve().parents[1]
mc = next(line.split('=',1)[1] for line in (root/'gradle.properties').read_text().splitlines() if line.startswith('minecraft_version='))
suffix = {'fabric':'fa','neoforge':'nf','forge':'fo'}[loader]
dev = '-dev' if version.endswith('-dev') else ''
assert Path(jar).name == f'hs-eye-utils-{version.removesuffix("-dev")}+mc{mc}-{suffix}{dev}.jar'
with zipfile.ZipFile(jar) as z:
    names = set(z.namelist())
    assert z.testzip() is None
    assert 'dev/hs/eyeutils/HsEyeUtilsClient.class' in names
    for locale in ('pt_br', 'en_us', 'es_es', 'es_mx'):
        assert f'assets/hs_eye_utils/lang/{locale}.json' in names
    for icon in ('fov', 'pet_vision', 'unlocked_camera', 'cinematic_camera', 'fixed_camera'):
        assert f'assets/hs_eye_utils/textures/gui/sprites/hud/indicators/{icon}.png' in names
    if loader == 'fabric':
        meta = json.loads(z.read('fabric.mod.json'))
        assert meta['id'] == 'hs_eye_utils' and meta['version'] == version
        assert 'dev/hs/eyeutils/platform/fabric/FabricClient.class' in names
        assert 'META-INF/mods.toml' not in names and 'META-INF/neoforge.mods.toml' not in names
    else:
        meta_path = 'META-INF/neoforge.mods.toml' if loader == 'neoforge' else 'META-INF/mods.toml'
        meta = tomllib.loads(z.read(meta_path).decode())
        assert any(m['modId'] == 'hs_eye_utils' and m['version'] == version for m in meta['mods'])
        assert 'fabric.mod.json' not in names
        assert not any(n.startswith('dev/hs/eyeutils/platform/fabric/') for n in names)
        client = 'NeoForgeClient' if loader == 'neoforge' else 'ForgeClient'
        assert f'dev/hs/eyeutils/platform/{loader}/{client}.class' in names
    mixin = 'hs_eye_utils.forge.mixins.json' if loader == 'forge' else 'hs_eye_utils.mixins.json'
    config = json.loads(z.read(mixin))
    shared = json.loads((Path(__file__).resolve().parents[1] / 'src/main/resources/hs_eye_utils.mixins.json').read_text())
    if loader == 'forge':
        pack = json.loads(z.read('pack.mcmeta'))['pack']
        assert pack['min_format'] == pack['max_format'] == 121 and pack['description']
        assert 'hs_eye_utils.mixins.json' not in names
        assert f'MixinConfigs: {mixin}' in z.read('META-INF/MANIFEST.MF').decode()
        shared['compatibilityLevel'] = 'JAVA_21'
        assert config.pop('minVersion') == '0.8.7'
    assert config == shared
    for name in config['client'] + config['mixins']:
        assert f"dev/hs/eyeutils/mixin/{name}.class" in names
print(f'OK: {jar}')
