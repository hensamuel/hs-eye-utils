#!/usr/bin/env python3
"""Import the author's PNG files unchanged, preserving canonical source filenames."""
import argparse
import shutil
import struct
from pathlib import Path

NAMES = {
    'HEU_Super_FOV_Icon': 'HEU_Super_FOV_Icon',
    'HEU_Pet_ESP_Icon': 'HEU_Pet_ESP_Icon',
    'HEU_Unlocked_Camera_Icon': 'HEU_Unlocked_Camera_Icon',
    'HEU_Cinematic_Camera_Icon': 'HEU_Cinematic_Camera_Icon',
    'HEU_Fixed_Camera_Icon': 'HEU_Fixed_Camera_Icon'
}
ALIASES = {
    'HEUPetIcon': 'HEU_Pet_ESP_Icon', 'HEUPetIcon-frame0': 'HEU_Pet_ESP_Icon',
    'HEUPetVisionIcon': 'HEU_Pet_ESP_Icon', 'pet_vision': 'HEU_Pet_ESP_Icon',
    'HEUFOVIcon': 'HEU_Super_FOV_Icon', 'fov': 'HEU_Super_FOV_Icon',
    'HEUFixedCameraIcon': 'HEU_Fixed_Camera_Icon', 'HEUFreeCameraIcon': 'HEU_Fixed_Camera_Icon',
    'free_camera': 'HEU_Fixed_Camera_Icon', 'fixed_camera': 'HEU_Fixed_Camera_Icon',
    'HEUOrbitCameraIcon': 'HEU_Unlocked_Camera_Icon', 'orbit_camera': 'HEU_Unlocked_Camera_Icon',
    'unlocked_camera': 'HEU_Unlocked_Camera_Icon',
    'HEUCinematicIcon': 'HEU_Cinematic_Camera_Icon', 'HEUCinemaIcon': 'HEU_Cinematic_Camera_Icon',
    'cinematic_camera': 'HEU_Cinematic_Camera_Icon',
}

def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('folder',type=Path)
    parser.add_argument('--replace',action='store_true',help='Allow replacing existing sprites')
    args=parser.parse_args()
    if not args.folder.is_dir(): parser.error('Source must be a directory')
    dest=Path(__file__).resolve().parents[1]/'src/main/resources/assets/hs_eye_utils/textures/gui/sprites/hud/indicators'
    mapping={k.casefold():v for k,v in (NAMES|ALIASES).items()}
    files={}; invalid=[]
    for source in sorted(args.folder.iterdir()):
        if source.suffix.casefold()!='.png' or source.stem.casefold() not in mapping: continue
        name=mapping[source.stem.casefold()]
        header=source.read_bytes()[:24]
        if len(header)!=24 or header[:8]!=b'\x89PNG\r\n\x1a\n' or header[12:16]!=b'IHDR' or struct.unpack('>II',header[16:24])!=(16,16):
            invalid.append(f'{source.name}: expected 16x16 PNG');continue
        if name in files: invalid.append(f'{source.name}: duplicate for {name}');continue
        files[name]=source
    if invalid: parser.error('\n'.join(invalid))
    dest.mkdir(parents=True,exist_ok=True)
    for name,source in files.items():
        target=dest/(name+'.png')
        if target.exists() and not args.replace: print(f'Skipped existing {target.name}');continue
        shutil.copyfile(source,target);print(f'{source.name} -> {target.name}')
    print('Missing:', ', '.join(v for v in NAMES.values() if not (dest/(v+'.png')).exists()) or 'none')
if __name__=='__main__': main()
