"""Dependency-free structural checks; compilation and actual Minecraft gameplay are REQUIRED."""
import json
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
JAVA = ROOT / 'src/main/java/dev/hs/eyeutils'
RES = ROOT / 'src/main/resources'


def source(path):
    p = ROOT / path
    assert p.is_file(), f'Missing source: {path}'
    return p.read_text(encoding='utf-8')


def test_json_valid():
    for p in RES.rglob('*.json'):
        text = p.read_text(encoding='utf-8').replace('${version}', '0.10.0-dev')
        json.loads(text)
    sample = json.loads(source('docs/hs-eye-utils.example.json'))
    assert sample['schemaVersion'] == 12


def test_server_optional_and_sodium_optional():
    mod = json.loads(source('src/main/resources/fabric.mod.json').replace('${version}', '0.10.0-dev'))
    assert mod['environment'] == '*' and mod['entrypoints']['main'] == ['dev.hs.eyeutils.inspect.InspectServer']
    assert 'sodium:config_api_user' in mod['entrypoints']
    assert 'sodium' not in mod['depends']
    build=source('build.gradle')
    assert 'compileOnly(' in build and 'maven.modrinth:sodium:' in build
    assert "gradleProperty('testSodium')" in build


def test_mixins_present():
    mixins=json.loads(source('src/main/resources/hs_eye_utils.mixins.json'))
    for m in mixins['client'] + mixins['mixins']:
        assert (JAVA/'mixin'/f'{m}.java').is_file(), m


def test_pets_local_and_selected():
    pet=source('src/main/java/dev/hs/eyeutils/features/PetVisionFeature.java')
    config=source('src/main/java/dev/hs/eyeutils/config/EyeConfig.java')
    select=source('src/main/java/dev/hs/eyeutils/ui/PetSelectionScreen.java')
    for needle in ['getOwnerReference()', 'owner.getUUID().equals(mc.player.getUUID())',
                   'selectedPets.containsKey(entity.getUUID().toString())', 'isGlass(state)', 'petVision.ignoreGlass']:
        assert needle in pet
    assert 'selectedPets' in config and 'selectedOnly' in config
    assert 'selection.put(id,' in select and 'selection.remove(id)' in select
    all_java='\n'.join(p.read_text() for p in JAVA.rglob('*.java'))
    for disallowed in ['setGlowingTag(', 'addEffect(']:
        assert disallowed not in all_java


def test_cameras():
    fixed=source('src/main/java/dev/hs/eyeutils/features/FreeCameraFeature.java')
    orbit=source('src/main/java/dev/hs/eyeutils/features/OrbitCameraFeature.java')
    cinema=source('src/main/java/dev/hs/eyeutils/features/CinematicCameraFeature.java')
    mixin=source('src/main/java/dev/hs/eyeutils/mixin/CameraMixin.java')
    assert fixed.index('anchor = previousCamera.position()') < fixed.index('mc.options.setCameraType(CameraType.THIRD_PERSON_BACK)')
    assert 'removeBobbing' in source('src/main/java/dev/hs/eyeutils/config/EyeConfig.java')
    assert 'cameraRelativeMovement' in orbit and 'ClipContext.Block.COLLIDER' in orbit
    assert 'SHOULDER_RIGHT' in cinema and 'CUSTOM' in source('src/main/java/dev/hs/eyeutils/config/EyeConfig.java')
    assert 'CinematicCameraFeature.pose' in mixin and 'OrbitCameraFeature.position' in mixin


def test_zoom_hud_and_menu():
    zoom=source('src/main/java/dev/hs/eyeutils/features/ZoomFeature.java')
    hud=source('src/main/java/dev/hs/eyeutils/hud/EyeHud.java')
    menu=source('src/main/java/dev/hs/eyeutils/ui/EyeSettingsScreen.java')
    sodium=source('src/main/java/dev/hs/eyeutils/sodium/SodiumIntegration.java')
    client=source('src/main/java/dev/hs/eyeutils/HsEyeUtilsClient.java')
    assert 'fadeInSeconds' in zoom and 'fadeOutSeconds' in zoom
    assert 'ZoomFeature.scroll(yoffset)' in source('src/main/java/dev/hs/eyeutils/mixin/MouseHandlerMixin.java')
    food=source('src/main/java/dev/hs/eyeutils/hud/FoodPreview.java')
    assert 'DataComponents.FOOD' in food and 'food.saturation()' in food
    assert 'HudElementRegistry.attachElementAfter' in hud
    assert 'new HudLayoutScreen(this)' in menu and 'new PetSelectionScreen(this)' in menu
    assert '.createExternalPage()' in sodium and '.setColorTheme' in sodium
    for key in ['config','night_vision','pet_vision','zoom','free_camera','orbit_camera','cinematic_camera','fov']:
        assert f'key("{key}"' in client
        for locale in ('pt_br','en_us'):
            lang=json.loads(source(f'src/main/resources/assets/hs_eye_utils/lang/{locale}.json'))
            assert f'key.hs_eye_utils.{key}' in lang


def test_v04_routes_and_hud():
    router=(JAVA/'ui/SettingsRouter.java').read_text()
    bridge=(JAVA/'sodium/SodiumScreenBridge.java').read_text()
    assert 'isModLoaded("sodium")' in router and 'new EyeSettingsScreen' in router
    assert 'new VideoSettingsScreen' not in router and 'createScreen(parent, options)' in bridge
    hud=(JAVA/'hud/EyeHud.java').read_text(); food=(JAVA/'hud/FoodPreview.java').read_text()
    assert 'indicatorSize' in hud and 'featureColors' in hud and 'else dot(' in hud
    assert 'getOffhandItem()' in food and 'getSaturationLevel()' in food and 'Math.min(target,saturation+food.saturation())' in food
    assert 'ModCompat.POLICY.food()' in food and 'loaded.test("appleskin")' in (JAVA/'compat/CompatibilityPolicy.java').read_text()
    assert 'extractFood' in (JAVA/'mixin/HungerHudMixin.java').read_text()
    sodium=(JAVA/'sodium/SodiumIntegration.java').read_text()
    assert 'new HudColorsScreen(screen)' in sodium and 'new PetColorScreen(screen)' in sodium
    assert 'new EyeSettingsScreen(screen)' not in sodium

def test_v06_inspector_and_assets():
    mod=json.loads((RES/'fabric.mod.json').read_text())
    assert (RES/mod['icon']).read_bytes()[16:24] == bytes.fromhex('0000040000000400')
    inspector=(JAVA/'hud/TargetInspector.java').read_text()
    assert 'mc.hitResult' in inspector and 'isModLoaded("jade")' in inspector and 'HitResult.Type.MISS' in inspector
    assert 'TargetInspector.register()' in (JAVA/'HsEyeUtilsClient.java').read_text()
    assert 'case INSPECT ->' in (JAVA/'ui/EyeSettingsScreen.java').read_text()
    assert 'inspector.enabled' in (JAVA/'sodium/SodiumIntegration.java').read_text()
    assert 'c.tintIcons ? argb : 0xFFFFFFFF' in (JAVA/'hud/EyeHud.java').read_text()
    assert 'e.button()==0' in (JAVA/'ui/HudLayoutScreen.java').read_text()

def test_v061_inspector():
    inspector=(JAVA/'hud/TargetInspector.java').read_text()
    config=(JAVA/'config/EyeConfig.java').read_text()
    assert 'hud/heart/full' in inspector and 'hud/heart/half' in inspector and 'hud/armor_half' in inspector
    assert 'healthRatio' not in inspector and 'heu$destroyBlockPos()' in inspector
    assert 'isDestroying()' in inspector and 'state.getDestroyProgress' in inspector
    assert 'opacity = 50' in config and '#6300C2' in config
    server=(JAVA/'inspect/InspectServer.java').read_text(); client=(JAVA/'inspect/InspectClient.java').read_text()
    assert 'hasChunkAt(pos)' in server and 'target.getBlockPos().equals(pos)' in server
    assert '200_000_000L' in server and 'ClientPlayNetworking.canSend' in client
    assert 'firstSerial' in client and 'lastResponse' in client and 'targetState' in client
    resources=(JAVA/'inspect/ResourceInspection.java').read_text()
    assert 'FluidStorage.SIDED.find' in resources and 'FluidStorage.ITEM' in resources and 'FluidConstants.BUCKET' in resources
    assert 'team.reborn.energy.api.EnergyStorage' in resources and 'getCapacity' in resources
    assert 'Transaction.open' not in resources and '.insert(' not in resources and '.extract(' not in resources
    assert 'ItemTooltipCallback.EVENT.register' not in inspector

def test_v07_inspect_pipeline():
    inspect=(JAVA/'hud/TargetInspector.java').read_text()
    local=(JAVA/'inspect/LocalInspectProviders.java').read_text()
    server=(JAVA/'inspect/InspectServer.java').read_text()
    protocol=(JAVA/'inspect/InspectProtocol.java').read_text()
    assert 'BLOCK_READERS' in local and 'MINEABLE_WITH_PICKAXE' in local
    assert 'MachineReading.decode' in (JAVA/'inspect/InspectClient.java').read_text()
    assert 'inspect_request_v3' in protocol and 'inspect_response_v3' in protocol
    assert 'furnace.isLocked()' in server and 'furnace.canOpen(player)' in server
    assert 'hs_eye_utils.inspect.furnaceSlots' in server
    assert 'showWorldFluids' in inspect and 'keyShift.isDown()' in inspect
    assert 'line.fraction()' in inspect and 'itemLine(reading)' in inspect
    assert "file('libs/sodium-fabric-0.9.3+mc26.3.jar')" in source('build.gradle')
    assert 'InspectorDetailsScreen' in (JAVA/'sodium/SodiumIntegration.java').read_text()

def test_v071_language_camera_and_zoom():
    langs=RES/'assets/hs_eye_utils/lang'
    locales=[json.loads((langs/(name+'.json')).read_text()) for name in ('pt_br','en_us','es_es','es_mx')]
    assert all(set(d)==set(locales[0]) for d in locales)
    for p in JAVA.rglob('*.java'):
        for key in re.findall(r'"(heu\.text\.[a-z0-9_]+)"',p.read_text()):
            assert key in locales[0], (p,key)
    local=(JAVA/'inspect/LocalInspectProviders.java').read_text()
    assert 'getOwnerReference()' in local and 'getPlayerInfo(uuid)' in local
    assert '"facing"' not in local and 'Coleta drops' not in local and 'Exemplo de ferramenta' not in local
    config=(JAVA/'config/EyeConfig.java').read_text()
    assert 'fadeInSeconds = 0.08' in config and 'rememberScroll = true' in config
    zoom=(JAVA/'features/ZoomFeature.java').read_text()
    assert 'lastScrollTime' in zoom and 'c.factor=sessionFactor' in zoom
    cinema=(JAVA/'features/CinematicCameraFeature.java').read_text()
    assert 'Optics.cinemaElevation(pitch)' in cinema and 'Optics.cinemaLook(pitch)' in cinema
    assert 'process.smelting' in (JAVA/'inspect/InspectServer.java').read_text()

def test_v081_pet_asset_and_compat():
    asset=RES/'assets/hs_eye_utils/textures/gui/sprites/hud/indicators/pet_vision.png'
    data=asset.read_bytes()
    assert data[:8]==b'\x89PNG\r\n\x1a\n' and data[16:24]==bytes.fromhex('0000001000000010')
    assert 'PET("pet_vision"' in (JAVA/'hud/EyeHud.java').read_text()
    assert 'IndicatorStyle indicatorStyle = IndicatorStyle.ICONS' in (JAVA/'config/EyeConfig.java').read_text()
    resources=(JAVA/'inspect/ResourceInspection.java').read_text()
    assert 'FluidStorage.SIDED.find(level,pos,null)' in resources and 'lookup.find(level,pos,null)' in resources
    local=(JAVA/'inspect/LocalInspectProviders.java').read_text()
    assert 'catch (RuntimeException | LinkageError failure)' in local and 'out.addAll(lines)' in local

def test_v082_dual_menu_and_icons():
    import hashlib
    router=(JAVA/'ui/SettingsRouter.java').read_text()
    native=router.split('public static void open(Minecraft mc)',1)[1].split('public static boolean openSodium',1)[0]
    assert 'new EyeSettingsScreen' in native and 'SodiumScreenBridge' not in native and 'hasSodium()' not in native
    assert 'if (!hasSodium()) return false' in router and 'catch (LinkageError | RuntimeException failure)' in router
    menu=(JAVA/'ui/EyeSettingsScreen.java').read_text()
    assert 'page==Page.VISION && SettingsRouter.hasSodium()' in menu and 'SettingsRouter.openSodium(minecraft)' in menu
    assert 'SettingsRouter.open(mc)' in (JAVA/'HsEyeUtilsClient.java').read_text()
    assert 'ConfigManager.get()' in menu and 'ConfigManager.get()' in (JAVA/'sodium/SodiumIntegration.java').read_text()
    assert 'ConfigManager.save()' in menu
    sprites=RES/'assets/hs_eye_utils/textures/gui/sprites/hud/indicators'
    for name in ('night_vision','pet_vision','fov','free_camera','orbit_camera','cinematic_camera'):
        data=(sprites/(name+'.png')).read_bytes()
        assert data[:8]==b'\x89PNG\r\n\x1a\n' and data[16:24]==bytes.fromhex('0000001000000010'), name
    assert hashlib.sha256((sprites/'pet_vision.png').read_bytes()).hexdigest()=='0fff3f79aade8b92540895f22b57892cfe291a49ab6726f7ba55c909b0b1c3a4'
    assert not (sprites/'zoom.png').exists()
    hud=(JAVA/'hud/EyeHud.java').read_text()
    assert 'textures/item/spyglass.png' in hud and 'i==Indicator.ZOOM' in hud and 'i!=Indicator.ZOOM' in hud
    assert 'SPYGLASS_TEXTURE,x,y,0,0,size,size,16,16,16,16,tint' in hud and 'else dot(' in hud
    for lang in (RES/'assets/hs_eye_utils/lang').glob('*.json'):
        assert {'heu.menu.open_sodium','heu.menu.sodium_unavailable'} <= json.loads(lang.read_text()).keys()
    assert re.search(r'^version=\d+\.\d+\.\d+(?:-[\w.-]+)?

def test_v090_compatibility_and_saturation_art():
    import hashlib
    policy=(JAVA/'compat/CompatibilityPolicy.java').read_text()
    assert all(f'loaded.test("{mod}")' in policy for mod in ('zoomify','appleskin','camerautils'))
    client=(JAVA/'HsEyeUtilsClient.java').read_text()
    zoom=(JAVA/'features/ZoomFeature.java').read_text()
    assert 'ModCompat.POLICY.zoom() ? key("zoom"' in client
    assert 'ModCompat.POLICY.fixed() ? key("free_camera"' in client
    assert 'if (ZOOM != null)' in client and 'else if (freeCamera != null)' in client
    assert 'if (!ModCompat.POLICY.zoom()) return false' in zoom
    assert 'if (!ModCompat.POLICY.zoom()) return 1' in zoom
    assert 'if (!ModCompat.POLICY.zoom()) return new double[]{dx,dy}' in zoom
    fixed=(JAVA/'features/FreeCameraFeature.java').read_text()
    assert 'if (!ModCompat.POLICY.fixed()) return' in fixed
    food=(JAVA/'hud/FoodPreview.java').read_text()
    assert 'if (!ModCompat.POLICY.food()) return' in food and 'index*9,0,9,9,256,256' in food
    atlas=(RES/'assets/hs_eye_utils/textures/gui/appleskin_icons.png').read_bytes()
    assert hashlib.sha1(f'blob {len(atlas)}\0'.encode()+atlas).hexdigest()=='5844b03496b848669afddfb30a7d1b3c86c829e3'
    assert 'squeek502' in (RES/'THIRD_PARTY_NOTICES.md').read_text()
    for p in ['ui/EyeSettingsScreen.java','sodium/SodiumIntegration.java']:
        screen=(JAVA/p).read_text()
        for capability in ['zoom','food','fixed']:
            assert f'ModCompat.POLICY.{capability}()' in screen
    orbit=(JAVA/'features/OrbitCameraFeature.java').read_text()
    assert 'Optics.Motion' in orbit and 'aimForInteraction' in orbit and 'moving||movementKeysDown(mc)||mc.gui.screen()' in orbit
    assert 'isPassenger()' in orbit and 'isFallFlying()' in orbit and 'isSwimming()' in orbit
    assert 'Optics.rescaleFov' in (JAVA/'features/FovFeature.java').read_text()
    mod=json.loads((RES/'fabric.mod.json').read_text())
    assert not {'zoomify','appleskin','camerautils'} & set(mod['depends'])

def test_v0100_features():
    cfg=(JAVA/'config/EyeConfig.java').read_text()
    assert 'speedCurve' in cfg and 'showFoodTooltip = true' in cfg and 'indicatorSize = 16' in cfg
    assert 'mob_effect/night_vision' in (JAVA/'hud/EyeHud.java').read_text()
    assert 'setDefaultValue(EyeConfig.IndicatorStyle.ICONS)' in (JAVA/'sodium/SodiumIntegration.java').read_text()
    assert 'SpeedCurve.progress' in (JAVA/'features/Optics.java').read_text()
    assert 'c.speedCurve' in (JAVA/'features/ZoomFeature.java').read_text()
    assert 'ModCompat.POLICY.food()' in (JAVA/'hud/FoodTooltip.java').read_text()
    assert 'hs_eye_utils.inspect.containers' in (JAVA/'inspect/InspectServer.java').read_text()
    assert 'getLootTable()==null' in (JAVA/'inspect/ContainerInspection.java').read_text()
    assert 'ContainerReading.decode' in (JAVA/'inspect/InspectClient.java').read_text()
    assert 'renderInventory' in (JAVA/'hud/TargetInspector.java').read_text()
    assert 'CameraProfilesScreen' in (JAVA/'sodium/SodiumIntegration.java').read_text()
    assert json.loads((RES/'fabric.mod.json').read_text())['license']=='Unlicense'

if __name__=='__main__':
    for func in [test_json_valid,test_server_optional_and_sodium_optional,test_mixins_present,
                 test_pets_local_and_selected,test_cameras,test_zoom_hud_and_menu,test_v04_routes_and_hud,test_v06_inspector_and_assets,test_v061_inspector,test_v07_inspect_pipeline,test_v071_language_camera_and_zoom,test_v081_pet_asset_and_compat,test_v082_dual_menu_and_icons,test_v090_compatibility_and_saturation_art,test_v0100_features]:
        func();print('PASS',func.__name__)
    print('Static checks passed. This is NOT a Gradle build or Minecraft runtime test.')
,source('gradle.properties'),re.M)

def test_v090_compatibility_and_saturation_art():
    import hashlib
    policy=(JAVA/'compat/CompatibilityPolicy.java').read_text()
    assert all(f'loaded.test("{mod}")' in policy for mod in ('zoomify','appleskin','camerautils'))
    client=(JAVA/'HsEyeUtilsClient.java').read_text()
    zoom=(JAVA/'features/ZoomFeature.java').read_text()
    assert 'ModCompat.POLICY.zoom() ? key("zoom"' in client
    assert 'ModCompat.POLICY.fixed() ? key("free_camera"' in client
    assert 'if (ZOOM != null)' in client and 'else if (freeCamera != null)' in client
    assert 'if (!ModCompat.POLICY.zoom()) return false' in zoom
    assert 'if (!ModCompat.POLICY.zoom()) return 1' in zoom
    assert 'if (!ModCompat.POLICY.zoom()) return new double[]{dx,dy}' in zoom
    fixed=(JAVA/'features/FreeCameraFeature.java').read_text()
    assert 'if (!ModCompat.POLICY.fixed()) return' in fixed
    food=(JAVA/'hud/FoodPreview.java').read_text()
    assert 'if (!ModCompat.POLICY.food()) return' in food and 'index*9,0,9,9,256,256' in food
    atlas=(RES/'assets/hs_eye_utils/textures/gui/appleskin_icons.png').read_bytes()
    assert hashlib.sha1(f'blob {len(atlas)}\0'.encode()+atlas).hexdigest()=='5844b03496b848669afddfb30a7d1b3c86c829e3'
    assert 'squeek502' in (RES/'THIRD_PARTY_NOTICES.md').read_text()
    for p in ['ui/EyeSettingsScreen.java','sodium/SodiumIntegration.java']:
        screen=(JAVA/p).read_text()
        for capability in ['zoom','food','fixed']:
            assert f'ModCompat.POLICY.{capability}()' in screen
    orbit=(JAVA/'features/OrbitCameraFeature.java').read_text()
    assert 'Optics.Motion' in orbit and 'aimForInteraction' in orbit and 'moving||mc.gui.screen()' in orbit
    assert 'isPassenger()' in orbit and 'isFallFlying()' in orbit and 'isSwimming()' in orbit
    assert 'Optics.rescaleFov' in (JAVA/'features/FovFeature.java').read_text()
    mod=json.loads((RES/'fabric.mod.json').read_text())
    assert not {'zoomify','appleskin','camerautils'} & set(mod['depends'])

def test_v0100_features():
    cfg=(JAVA/'config/EyeConfig.java').read_text()
    assert 'speedCurve' in cfg and 'showFoodTooltip = true' in cfg and 'indicatorSize = 16' in cfg
    assert 'mob_effect/night_vision' in (JAVA/'hud/EyeHud.java').read_text()
    assert 'setDefaultValue(EyeConfig.IndicatorStyle.ICONS)' in (JAVA/'sodium/SodiumIntegration.java').read_text()
    assert 'SpeedCurve.progress' in (JAVA/'features/Optics.java').read_text()
    assert 'c.speedCurve' in (JAVA/'features/ZoomFeature.java').read_text()
    assert 'ModCompat.POLICY.food()' in (JAVA/'hud/FoodTooltip.java').read_text()
    assert 'hs_eye_utils.inspect.containers' in (JAVA/'inspect/InspectServer.java').read_text()
    assert 'getLootTable()==null' in (JAVA/'inspect/ContainerInspection.java').read_text()
    assert 'ContainerReading.decode' in (JAVA/'inspect/InspectClient.java').read_text()
    assert 'renderInventory' in (JAVA/'hud/TargetInspector.java').read_text()
    assert 'CameraProfilesScreen' in (JAVA/'sodium/SodiumIntegration.java').read_text()
    assert json.loads((RES/'fabric.mod.json').read_text())['license']=='Unlicense'

if __name__=='__main__':
    for func in [test_json_valid,test_server_optional_and_sodium_optional,test_mixins_present,
                 test_pets_local_and_selected,test_cameras,test_zoom_hud_and_menu,test_v04_routes_and_hud,test_v06_inspector_and_assets,test_v061_inspector,test_v07_inspect_pipeline,test_v071_language_camera_and_zoom,test_v081_pet_asset_and_compat,test_v082_dual_menu_and_icons,test_v090_compatibility_and_saturation_art,test_v0100_features]:
        func();print('PASS',func.__name__)
    print('Static checks passed. This is NOT a Gradle build or Minecraft runtime test.')
