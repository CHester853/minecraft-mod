"""Capture one PNG per [data-step] reveal of a diagram HTML (needs Playwright).

Usage: python gif_frames.py sequence-light.html frames-light/
Then join the frames into a GIF with ffmpeg (concat demuxer, ~0.9 s per step, 3 s hold on the last).
"""
import sys, pathlib
from playwright.sync_api import sync_playwright
src, out = pathlib.Path(sys.argv[1]).resolve(), pathlib.Path(sys.argv[2]); out.mkdir(exist_ok=True)
with sync_playwright() as pw:
    b = pw.chromium.launch(); pg = b.new_page(viewport={"width": 1100, "height": 800}, device_scale_factor=1)
    pg.goto(src.as_uri(), wait_until="networkidle"); pg.evaluate("document.fonts.ready")
    n = pg.evaluate("document.querySelectorAll('[data-step]').length")
    for k in range(n + 1):
        pg.evaluate(f"document.querySelectorAll('[data-step]').forEach(g => g.style.visibility = +g.dataset.step <= {k} ? 'visible' : 'hidden')")
        pg.locator("svg").first.screenshot(path=str(out / f"{k:02d}.png"))
    b.close()
print(n)
