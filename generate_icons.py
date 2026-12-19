#!/usr/bin/env python3
"""Generate Android app icons from SVG using Playwright."""
import os
import asyncio
from pathlib import Path
from playwright.async_api import async_playwright
from PIL import Image

# Brand colors
CREAM = (0xFD, 0xF6, 0xE3, 0xFF)

MIPMAP_SIZES = {
    "mdpi": 48,
    "hdpi": 72,
    "xhdpi": 96,
    "xxhdpi": 144,
    "xxxhdpi": 192,
}

SVG_SOURCES = {
    "launcher": "brand/icon-pasture-small.svg",
    "adaptive_fg": "brand/icon-pasture-small.svg",
    "splash": "brand/icon-pasture.svg",
}

async def render_svg_to_png(page, svg_path, output_path, size, background=None):
    """Render SVG to PNG using Playwright."""
    svg_content = Path(svg_path).read_text(encoding='utf-8')

    # Create HTML that embeds the SVG at exact size
    html_content = f"""
    <!DOCTYPE html>
    <html>
    <head>
        <style>
            * {{ margin: 0; padding: 0; }}
            html, body {{ width: {size}px; height: {size}px; overflow: hidden; }}
            svg {{ width: {size}px; height: {size}px; display: block; }}
        </style>
    </head>
    <body>
        {svg_content}
    </body>
    </html>
    """

    # Write temp HTML file
    temp_html = output_path + ".temp.html"
    Path(temp_html).write_text(html_content, encoding='utf-8')

    # Navigate and screenshot
    await page.goto(f"file://{Path(temp_html).absolute()}")
    await page.set_viewport_size({"width": size, "height": size})
    await page.screenshot(path=output_path, type="png", animations="disabled")

    # Clean up
    os.remove(temp_html)

    # Add background if needed
    if background:
        img = Image.open(output_path).convert("RGBA")
        # Resize if needed
        if img.size != (size, size):
            img = img.resize((size, size), Image.Resampling.LANCZOS)
        bg = Image.new("RGBA", (size, size), background)
        result = Image.alpha_composite(bg, img)
        result.save(output_path)

    print(f"Generated: {output_path} ({size}x{size})")

async def render_svg_transparent(page, svg_path, output_path, size):
    """Render SVG to PNG with transparent background."""
    await render_svg_to_png(page, svg_path, output_path, size, background=None)

async def generate_launcher_icons(page):
    """Generate ic_launcher.png for each density with cream background."""
    svg_path = SVG_SOURCES["launcher"]
    for density, size in MIPMAP_SIZES.items():
        out_dir = f"app/src/main/res/mipmap-{density}"
        os.makedirs(out_dir, exist_ok=True)
        output = os.path.join(out_dir, "ic_launcher.png")
        await render_svg_to_png(page, svg_path, output, size, background=CREAM)

async def generate_launcher_round_icons(page):
    """Generate ic_launcher_round.png for each density."""
    svg_path = SVG_SOURCES["launcher"]
    for density, size in MIPMAP_SIZES.items():
        out_dir = f"app/src/main/res/mipmap-{density}"
        output = os.path.join(out_dir, "ic_launcher_round.png")
        await render_svg_to_png(page, svg_path, output, size, background=CREAM)
        # Apply circular mask
        img = Image.open(output).convert("RGBA")
        mask = Image.new('L', (size, size), 0)
        from PIL import ImageDraw
        mask_draw = ImageDraw.Draw(mask)
        margin = int(size * 0.08)
        mask_draw.ellipse([margin, margin, size-margin, size-margin], fill=255)
        img.putalpha(mask)
        img.save(output)
        print(f"Generated: {output} ({size}x{size})")

async def generate_adaptive_foreground_pngs(page):
    """Generate PNG fallbacks for adaptive foreground (transparent bg)."""
    svg_path = SVG_SOURCES["adaptive_fg"]
    for density, size in MIPMAP_SIZES.items():
        out_dir = f"app/src/main/res/mipmap-{density}"
        output = os.path.join(out_dir, "ic_launcher_foreground.png")
        await render_svg_transparent(page, svg_path, output, size)

def generate_adaptive_foreground_xml():
    """Generate vector drawable for adaptive icon foreground from SVG paths."""
    foreground_xml = '''<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="108dp"
    android:height="108dp"
    android:viewportWidth="128"
    android:viewportHeight="128">
    <!-- Adaptive icon foreground from brand/icon-pasture-small.svg -->
    <path
        android:fillColor="#C96A4A"
        android:pathData="M 38 42 C 20 38, 16 20, 26 10 C 30 6, 36 10, 32 18 C 28 26, 34 32, 44 34 Z"/>
    <path
        android:fillColor="#C96A4A"
        android:pathData="M 74 34 C 92 22, 114 26, 116 38 C 117 48, 98 54, 80 46 Z"/>
    <path
        android:fillColor="#E98E76"
        android:pathData="M 80 39 C 93 31, 106 34, 106 40 C 106 45, 92 48, 82 43 Z"/>
    <path
        android:fillColor="#F4C542"
        android:pathData="M 96 52 L 106 49 L 116 58 L 116 74 C 116 77, 113 80, 110 80 L 96 80 C 93 80, 90 77, 90 74 L 90 58 Z"/>
    <path
        android:fillColor="#C9593B"
        android:pathData="M 54 24 C 30 24, 18 46, 20 68 C 22 92, 46 112, 54 118 C 62 112, 88 92, 90 68 C 92 44, 78 24, 54 24 Z"/>
    <path
        android:fillColor="#1F1F1F"
        android:pathData="M 42 58 C 42 53.589 45.589 50 50.5 50 C 55.411 50 59 53.589 59 58 C 59 62.411 55.411 66 50.5 66 C 45.589 66 42 62.411 42 58 Z"/>
    <path
        android:fillColor="#FFFFFF"
        android:pathData="M 45 54 C 45 52.343 46.343 51 48 51 C 49.657 51 51 52.343 51 54 C 51 55.657 49.657 57 48 57 C 46.343 57 45 55.657 45 54 Z"/>
    <path
        android:fillColor="#F29E82"
        android:pathData="M 72 73 C 72 65.716 82.716 60 90 60 C 97.284 60 103 65.716 103 73 C 103 80.284 97.284 86 90 86 C 82.716 86 72 80.284 72 73 Z"/>
    <path
        android:fillColor="#7E3220"
        android:pathData="M 64 69 C 64 68.448 64.448 68 65 68 C 65.552 68 66 68.448 66 69 C 66 69.552 65.552 70 65 70 C 64.448 70 64 69.552 64 69 Z"/>
    <path
        android:fillColor="#7E3220"
        android:pathData="M 80 69 C 80 68.448 80.448 68 81 68 C 81.552 68 82 68.448 82 69 C 82 69.552 81.552 70 81 70 C 80.448 70 80 69.552 80 69 Z"/>
    <path
        android:fillColor="#F4C542"
        android:pathData="M 72 84 C 72 77.745 76.745 73 82 73 C 87.255 73 92 77.745 92 84 C 92 90.255 87.255 95 82 95 C 76.745 95 72 90.255 72 84 Z"/>
    <path
        android:fillColor="#C48E1D"
        android:pathData="M 72 84 C 72 77.471 76.029 73 82 73 C 87.971 73 92 77.029 92 84 C 92 90.971 87.971 95 82 95 C 76.029 95 72 90.971 72 84 Z"/>
</vector>'''

    os.makedirs("app/src/main/res/drawable", exist_ok=True)
    with open("app/src/main/res/drawable/ic_launcher_foreground.xml", "w") as f:
        f.write(foreground_xml)
    print("Generated: app/src/main/res/drawable/ic_launcher_foreground.xml")

def generate_adaptive_icon_xml():
    """Generate ic_launcher.xml for adaptive icons (API 26+)."""
    adaptive_xml = '''<?xml version="1.0" encoding="utf-8"?>
<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
    <background android:drawable="@color/pasture_cream"/>
    <foreground android:drawable="@drawable/ic_launcher_foreground"/>
</adaptive-icon>'''

    os.makedirs("app/src/main/res/mipmap-anydpi-v26", exist_ok=True)
    with open("app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml", "w") as f:
        f.write(adaptive_xml)
    print("Generated: app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml")

    with open("app/src/main/res/mipmap-anydpi-v26/ic_launcher_round.xml", "w") as f:
        f.write(adaptive_xml)
    print("Generated: app/src/main/res/mipmap-anydpi-v26/ic_launcher_round.xml")

def generate_splash_screen():
    """Generate splash screen drawable for Android 12+."""
    splash_xml = '''<?xml version="1.0" encoding="utf-8"?>
<layer-list xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:drawable="@color/pasture_cream"/>
    <item>
        <bitmap
            android:gravity="center"
            android:src="@drawable/ic_launcher_foreground"/>
    </item>
</layer-list>'''

    os.makedirs("app/src/main/res/drawable", exist_ok=True)
    with open("app/src/main/res/drawable/splash_screen.xml", "w") as f:
        f.write(splash_xml)
    print("Generated: app/src/main/res/drawable/splash_screen.xml")

def add_colors_xml():
    """Add pasture colors to colors.xml."""
    colors_xml = '''<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="pasture_cream">#FDF6E3</color>
    <color name="pasture_terracotta">#C96A4A</color>
    <color name="pasture_mustard">#D4A843</color>
    <color name="pasture_sky">#6BA3D6</color>
    <color name="pasture_charcoal">#2D2D2D</color>
</resources>'''

    os.makedirs("app/src/main/res/values", exist_ok=True)
    with open("app/src/main/res/values/colors.xml", "w") as f:
        f.write(colors_xml)
    print("Generated: app/src/main/res/values/colors.xml")

async def main():
    print("Generating Android app icons from SVG using Playwright...")

    async with async_playwright() as p:
        browser = await p.chromium.launch()
        page = await browser.new_page()

        await generate_launcher_icons(page)
        await generate_launcher_round_icons(page)
        await generate_adaptive_foreground_pngs(page)

        await browser.close()

    generate_adaptive_foreground_xml()
    generate_adaptive_icon_xml()
    generate_splash_screen()
    add_colors_xml()
    print("Done!")

if __name__ == "__main__":
    asyncio.run(main())