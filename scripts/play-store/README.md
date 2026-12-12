# Play Store Listing Assets

Reproducible generator for Google Play marketing screenshots and feature graphics.

```text
scripts/play-store/
├── README.md                    # This runbook
├── config.v2.3.0.json           # Themes, copy, screenshot slots, crop ratios
└── generate_listing_assets.py   # Python + Pillow + headless Chrome renderer
```

## Run

```bash
python3 scripts/play-store/generate_listing_assets.py \
  --config scripts/play-store/config.v2.3.0.json \
  --safezone-preview /tmp/play-store-safezone-qa.png
```

Requires Python 3.9+, Pillow (`pip3 install pillow`) and Google Chrome/Chromium
(override with `CHROME_BIN`). Output goes to `project-resources/google-play/generated/<version>/`.

## Output → Play Console slot

| Folder | Size | Upload to |
|---|---|---|
| `phone/` (8) | 1080×1920 | Phone screenshots, in filename order (01 + 02 form a panoramic hero) |
| `foldable-7inch/` (8) | 1920×1200 | 7-inch tablet screenshots |
| `tablet-10inch/` (8) | 1920×1200 | 10-inch tablet screenshots |
| `feature-graphic-variants/` (4) | 1024×500 | Feature graphic (pick one) |

`preview-grid.png`, `feature-graphic-variants-grid.png` and the safe-zone overlay are for review only — do not upload.

## Updating for a new release

1. Capture raw screenshots into `project-resources/screenshots/<device>-v<X.Y.Z>/` (phone, 7.6" foldable, 10" tablet).
   Make sure each capture is fully loaded (no skeletons/spinners) and shows the intended screen.
2. Copy `config.v2.3.0.json` to `config.v<X.Y.Z>.json`, update `version`, `output_dir` and the `screenshots` paths.
3. Adjust `crop` fractions if the device's status/navigation bar heights differ
   (`fraction = pixels_to_remove / raw_height`).
4. Run the generator and visually inspect every PNG before uploading.

## Design notes

- Brand: Android Emerald `#10B981` accent on Obsidian `#090D16` (from `core/designsystem/.../theme/Color.kt`), Inter typeface.
- Grounds: `dark`, `light` (slate), `accent_1` (mint), `accent_2` (blue), `accent_3` (violet) — app captures are dark mode, so light grounds give contrast.
- Keep phone headlines to one line (≤ ~25 chars) so all phone bezels share one baseline.
- Feature graphic text must stay inside the 15% safe zone (`x: 154..870`, `y: 76..424`).
