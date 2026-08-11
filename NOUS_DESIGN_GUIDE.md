# Nous Research / Hermes Desktop Design Guide

Source: https://github.com/NousResearch/hermes-agent/blob/main/apps/desktop/DESIGN.md

## Key Visual Style Points for Artwork

The Hermes desktop app has a retro manga aesthetic anchored by the "nous-girl" brand mark — a stylized anime/manga girl figure used in hero moments, onboarding, updates, and about screens.

### Brand Identity
- **Nous Girl**: The main brand visual is `nous-girl.jpg` — a retro manga/anime girl character
- Located at: `apps/desktop/public/nous-girl.jpg` (also in `apps/bootstrap-installer/public/nous-girl.jpg`)
- Used as `BrandMark` component: white tile, softly rounded, identical in light/dark mode
- Replaced scattered Sparkles glyphs — no decorative star/sparkle icons

### Design Principles for Art
1. **Retro/retro-futuristic aesthetic** — inspired by the manga girl branding
2. **Flat over boxed** — no card-in-card, no thick framed borders
3. **Borderless elevation** — overlays float on shadows + hairline, not heavy frames
4. **Quick, functional motion** — ~100ms transitions, respects reduced-motion

### Color & Styling Tokens
- `--theme-primary`, `--ui-accent` for brand/accent colors
- `--ui-text-primary/secondary/tertiary` for text hierarchy
- `--ui-bg-quaternary` for soft control fills
- Shadows: `--shadow-nous` (downward-weighted, layered contact→ambient falloff)
- Borders: `--stroke-nous` for overlay hairline
- Never hardcode raw colors in components

### Iconography
- Tabler icons for chrome/components
- Codicon for editor/tool/status vocabulary
- BrandMark for hero/brand moments
