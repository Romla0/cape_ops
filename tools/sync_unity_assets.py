#!/usr/bin/env python3
"""Copy the Android reference media into Unity, preserving stable resource keys."""
from pathlib import Path
import argparse
import shutil
from PIL import Image

ROOT = Path(__file__).resolve().parents[1]

def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--verify', action='store_true', help='Check media without writing')
    args = parser.parse_args()
    source = ROOT / 'art/source'
    destination = ROOT / 'unity/Assets/Resources/Art'
    originals = sorted(p for p in source.iterdir() if p.suffix.lower() in {'.png', '.webp', '.jpg', '.jpeg'})
    if len(originals) != 118:
        raise SystemExit(f'Expected 118 source images; found {len(originals)}. Review asset inventory before changing the baseline.')
    expected = set()
    for original in originals:
        target = destination / (original.stem + '.png' if original.suffix.lower() == '.webp' else original.name)
        expected.add(target.name)
        if not args.verify:
            destination.mkdir(parents=True, exist_ok=True)
            if original.suffix.lower() == '.webp':
                with Image.open(original) as image:
                    image.save(target, format='PNG')
            else:
                shutil.copy2(original, target)
        with Image.open(original) as first, Image.open(target) as second:
            if first.size != second.size or first.convert('RGBA').tobytes() != second.convert('RGBA').tobytes():
                raise SystemExit(f'Pixel mismatch: {original.name}')
    actual = {p.name for p in destination.iterdir() if p.suffix.lower() in {'.png', '.webp', '.jpg', '.jpeg'}}
    if actual != expected:
        raise SystemExit(f'Unexpected Unity art files: {sorted(actual ^ expected)}')
    raw = ROOT / 'app/src/main/res/raw'
    media = [(raw / 'priority_response.mp3', ROOT / 'unity/Assets/Resources/Audio/priority_response.mp3')]
    media += [(raw / f'hero_motion_{hero}.mp4', ROOT / f'unity/Assets/StreamingAssets/hero_motion_{hero}.mp4') for hero in ('volt_runner', 'cyber_owl')]
    for original, target in media:
        if not args.verify:
            target.parent.mkdir(parents=True, exist_ok=True)
            shutil.copy2(original, target)
        if original.read_bytes() != target.read_bytes():
            raise SystemExit(f'Media mismatch: {original.name}')
    print('Unity media verified: 118 pixel-identical images, MP3 and two byte-identical MP4s.')

if __name__ == '__main__':
    main()
