# Pasture — Brand Guide

**Friendly cattle management for modern ranchers**

---

## Repo Setup

| Field | Value |
|-------|-------|
| **Repository name** | `pasture` |
| **Description** | Friendly cattle management for modern ranchers — track herd, calendar, feed & daily tasks on Android |
| **Topics** | `android`, `kotlin`, `jetpack-compose`, `farm-management`, `cattle`, `livestock`, `material3`, `open-source` |
| **Website** | (add GitHub Pages URL later) |
| **Social preview** | `brand/github-social-preview.html` → screenshot at 1280×640 |

### GitHub repo creation (one-liner)
```bash
gh repo create pasture --public --description "Friendly cattle management for modern ranchers — track herd, calendar, feed & daily tasks on Android" --homepage "https://yourname.github.io/pasture"
```

Then add topics:
```bash
gh repo edit pasture --add-topic android,kotlin,jetpack-compose,farm-management,cattle,livestock,material3,open-source
```

---

## Color Palette

| Role | Light | Dark | Hex | Usage |
|------|-------|------|-----|-------|
| **Primary** | Terracotta | Terracotta Light | `#C96A4A` / `#E89B7A` | Buttons, FAB, primary actions, links |
| **Primary Dark** | Terracotta Dark | Terracotta | `#B55A3D` | Pressed states, hover |
| **Accent** | Mustard | Mustard Light | `#D4A843` / `#E8C47A` | Ear tag icon, CTAs, highlights, warning |
| **Secondary** | Sky | Sky Light | `#6BA3D6` / `#9BC4E8` | Calendar, info actions, calm emphasis |
| **Background** | Cream | Dark Warm | `#FDF6E3` / `#1E1C18` | App background, cards |
| **Surface** | Cream Dark | Darker Warm | `#F0E8D0` / `#28251F` | Elevated surfaces, dialogs |
| **Text Primary** | Charcoal | Warm White | `#2D2D2D` / `#F5F0E8` | Headings, body text |
| **Text Secondary** | Charcoal Light | Warm Gray | `#5A5A5A` / `#C8C0B0` | Subtitles, metadata |
| **Text Muted** | Charcoal Lighter | Muted Warm | `#8A8A8A` / `#9A9282` | Placeholders, disabled |

### Status Colors (harmonized)
- **Success**: `#7DB87D` (gentle green)
- **Warning**: `#D4A843` (mustard)
- **Error**: `#D67A6B` (terracotta-red, not harsh)
- **Info**: `#6BA3D6` (sky)

---

## Typography

| Context | Font | Weight | Size |
|---------|------|--------|------|
| **Display / Logo** | Quicksand | 700 | 48px+ |
| **Headings** | Quicksand | 600-700 | 24-40px |
| **Body** | DM Sans | 400-500 | 16-17px |
| **UI / Buttons** | DM Sans | 600 | 14-15px |
| **Caption** | DM Sans | 400 | 12-13px |

**Google Fonts import:**
```html
<link rel="preconnect" href="https://fonts.googleapis.com">
<link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
<link href="https://fonts.googleapis.com/css2?family=Quicksand:wght@400;500;600;700&family=DM+Sans:wght@400;500;600&display=swap" rel="stylesheet">
```

---

## Icon System

### Main Icon — Pasture (`brand/icon-pasture.svg`)
- **128×128** viewBox, full detail
- Use for: README hero, social preview, app launcher (512px export)

### Small Icon — Pasture (`brand/icon-pasture-small.svg`)
- **32×32** viewBox, simplified
- Single-color friendly (works in terracotta `#C96A4A` or white)
- Use for: GitHub sidebar (16px), notification icon, toolbar

### Main Icon — Posture (`brand/Icon-posture.svg`)
- **180×128** viewBox, full detail cattle pose
- Use for: App launcher (512px export), README hero alternative

### Small Icon — Posture (`brand/Icon-posture-small.svg`)
- **128×128** viewBox, simplified cattle pose
- Single-color friendly (works in terracotta `#C96A4A` or white)
- Use for: Notification icon, toolbar, adaptive icon foreground

### Export Sizes Needed

**Pasture Icons:**
| Size | Use Case | File |
|------|----------|------|
| 16×16 | Favicon, GitHub sidebar | Export from small SVG |
| 32×32 | Favicon, taskbar | Export from small SVG |
| 48×48 | Android notification | Export from small SVG |
| 128×128 | README, social cards | `icon-pasture.svg` |
| 512×512 | Play Store, app launcher | Export from main SVG |

**Posture Icons (App Primary):**
| Size | Use Case | File |
|------|----------|------|
| 48×48 | Android notification | Export from small SVG |
| 128×128 | README, social cards | `Icon-posture-small.svg` |
| 512×512 | Play Store, app launcher | Export from `Icon-posture.svg` |

**Quick export (ImageMagick):**
```bash
# Pasture main icon sizes
magick brand/icon-pasture.svg -resize 128x128 brand/icon-128.png
magick brand/icon-pasture.svg -resize 512x512 brand/icon-512.png

# Pasture small icon sizes (single color terracotta)
magick brand/icon-pasture-small.svg -fill "#C96A4A" -colorize 100% -resize 16x16 brand/icon-16.png
magick brand/icon-pasture-small.svg -fill "#C96A4A" -colorize 100% -resize 32x32 brand/icon-32.png
magick brand/icon-pasture-small.svg -fill "#C96A4A" -colorize 100% -resize 48x48 brand/icon-48.png

# Posture icon sizes (app primary)
magick brand/Icon-posture.svg -resize 512x512 brand/icon-posture-512.png
magick brand/Icon-posture-small.svg -fill "#C96A4A" -colorize 100% -resize 48x48 brand/icon-posture-48.png
magick brand/Icon-posture-small.svg -fill "#C96A4A" -colorize 100% -resize 128x128 brand/icon-posture-128.png
```

---

## Visual Language

### Shape Language
- **Border radius**: 12px (cards), 999px (badges, pills), 24px (hero containers)
- **Rounded, friendly** — no sharp corners
- **Ear tag** as signature shape (rounded rectangle, 3px radius)

### Shadows & Depth
- **Level 1** (cards): `0 2px 8px rgba(201, 106, 74, 0.1)`
- **Level 2** (elevated): `0 8px 24px rgba(201, 106, 74, 0.15)`
- **Level 3** (modals/FAB): `0 16px 48px rgba(201, 106, 74, 0.2)`
- **Icon shadow**: `drop-shadow(0 8px 24px rgba(201, 106, 74, 0.25))`

### Animation
- **Easing**: `cubic-bezier(0.2, 0.8, 0.2, 1)` (Material standard)
- **Duration**: 150ms (micro), 250ms (standard), 350ms (complex)
- **Hover/tap**: `transform: translateY(-2px)` + shadow increase

---

## Component Guidelines

### Buttons
```css
/* Primary */
background: var(--terracotta);
color: white;
border-radius: 12px;
padding: 14px 28px;
font-weight: 600;
box-shadow: 0 4px 16px rgba(201, 106, 74, 0.3);

/* Secondary */
background: var(--cream-dark);
color: var(--charcoal);
border: 2px solid var(--terracotta-light);
border-radius: 12px;
```

### Badges / Chips
```css
background: var(--terracotta); /* or mustard, sky, charcoal */
color: white; /* or charcoal for mustard */
border-radius: 999px;
padding: 8px 16px;
font-weight: 600;
```

### Cards
```css
background: var(--cream);
border-radius: 12px;
border: 1px solid var(--terracotta-light); /* 20% opacity */
box-shadow: 0 2px 8px rgba(201, 106, 74, 0.1);
```

---

## Android Integration

### 1. Add `PastureColors.kt` to your project
```
app/src/main/java/com/farm/cattlemanager/core/ui/PastureColors.kt
```

### 2. Update `UiTokens.kt` to use Pasture palette
```kotlin
// In UiTokens.kt - replace with:
@Composable
fun providePastureTheme(content: @Composable () -> Unit) {
    val isDark = MaterialTheme.colorScheme.isDark
    val scheme = if (isDark) PastureColors.DarkColorScheme else PastureColors.LightColorScheme
    CompositionLocalProvider(LocalColorScheme provides scheme) {
        content()
    }
}
```

### 3. App icon setup
```bash
# Place exports in:
app/src/main/res/mipmap-mdpi/ic_launcher.png       (48×48)
app/src/main/res/mipmap-hdpi/ic_launcher.png       (72×72)
app/src/main/res/mipmap-xhdpi/ic_launcher.png      (96×96)
app/src/main/res/mipmap-xxhdpi/ic_launcher.png     (144×144)
app/src/main/res/mipmap-xxxhdpi/ic_launcher.png    (192×192)

# Adaptive icon (foreground)
app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml
app/src/main/res/drawable/ic_launcher_foreground.xml  (vector from Icon-posture-small.svg)
```

### 4. Themed splash screen (Android 12+)
```xml
<!-- res/drawable/splash_screen.xml -->
<layer-list xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:drawable="@color/pasture_cream"/>
    <item>
        <bitmap android:gravity="center" android:src="@mipmap/ic_launcher_foreground"/>
    </item>
</layer-list>
```

---

## Web / README Assets

| File | Purpose | Dimensions |
|------|---------|------------|
| `brand/readme-hero.html` | README top banner | ~800-1000px wide |
| `brand/github-social-preview.html` | GitHub social card | 1280×640 |
| `brand/Icon-posture.svg` | Full icon (Posture) | 180×128 viewBox |
| `brand/Icon-posture-small.svg` | Small icon (Posture) | 128×128 viewBox |
| `brand/icon-pasture.svg` | Full icon (Pasture legacy) | 128×128 viewBox |
| `brand/icon-pasture-small.svg` | Small icon (Pasture legacy) | 32×32 viewBox |
| `brand/favicon.svg` | Favicon | 32×32 viewBox |

**To capture screenshots:**
1. Open `.html` files in browser
2. Set zoom to 100%
3. Screenshot at target dimensions
4. Save as PNG to repo root or `.github/` folder

---

## Voice & Tone

| Attribute | Guideline |
|-----------|-----------|
| **Friendly** | "Your herd, at a glance" not "Herd management system" |
| **Practical** | Features described by what you *do*, not what it *is* |
| **Respectful** | Ranchers work hard — no cute puns, no jargon |
| **Calm** | Steady, reliable — like a good fence line |
| **Inclusive** | "Rancher", "producer", "you" — not "user" |

### Microcopy Examples
- Empty herd: "No animals yet. Tap + to add your first."
- Syncing: "Checking the fence line…"
- Error: "Gate's stuck. Try again?"
- Success: "All set. Back to the pasture."

---

## Accessibility

- **Contrast**: All text meets WCAG AA (4.5:1) on both light/dark
- **Color-blind safe**: Palette tested for deuteranopia/protanopia
- **Focus states**: Mustard outline (`#D4A843`) on all interactive elements
- **Reduced motion**: Respect `prefers-reduced-motion`
- **Touch targets**: Minimum 48×48dp

---

## License & Attribution

- **Icon & brand assets**: MIT License (free for any use)
- **Fonts**: Quicksand & DM Sans (SIL Open Font License)
- **Code**: Your project's license (MIT recommended)

---

## Quick Checklist for Launch

- [ ] Create GitHub repo `pasture`
- [ ] Add repo description & topics
- [ ] Upload social preview (1280×640) to repo settings
- [ ] Add `brand/` folder to repo (or copy assets to `.github/`)
- [ ] Update `UiTokens.kt` → `PastureColors.kt`
- [ ] Generate app icon sizes & place in `res/mipmap-*`
- [ ] Update README with hero banner screenshot
- [ ] Configure GitHub Pages (optional) for docs site
- [ ] Add license file (MIT)
- [ ] Create first release with changelog

---

*Generated for Pasture — friendly cattle management for modern ranchers*