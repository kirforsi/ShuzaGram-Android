#!/usr/bin/env python3
"""Replace every Telegram / ShuzaGram icon, logo and SVG in the repo with DropGram.

Run from the repo root:
    pip install pillow
    python3 make_dropgram_icons.py                      # draws the DropGram paper plane
    python3 make_dropgram_icons.py avatar.jpg           # uses your avatar for round icons
    python3 make_dropgram_icons.py https://dropgrams.com/static/avatar-96.jpg

Changes (all under TMessagesProj/src/main/res):
  launcher icons (6 variants, adaptive + legacy + backgrounds)
  drawable*/ic_launcher_dr, logo_middle, book_logo   (account, terms screen, small logo)
  drawable*/intro_tg_plane, notification             (intro plane, status-bar icon)
  drawable/telegram_logo, telegram_logo_2            ("DropGram" wordmark vectors)
  drawable/tg_splash_320                             (splash)
  raw/qr_logo.svg, qr_code_logo.json, plane_logo_plain.json   (QR + camera logos)
Existing file names are kept. Commit first so you can undo.
"""
import os, sys, io, json, glob, urllib.request
from PIL import Image, ImageDraw

ROOT = os.getcwd()
R = os.path.join(ROOT, 'TMessagesProj', 'src', 'main', 'res')
if not os.path.isdir(R):
    sys.exit('Run this from the repo root (TMessagesProj/src/main/res not found)')

# ---------- optional avatar
AV = None
if len(sys.argv) > 1:
    src = sys.argv[1]
    data = urllib.request.urlopen(src).read() if src.startswith('http') else open(src, 'rb').read()
    a = Image.open(io.BytesIO(data)).convert('RGBA'); s = min(a.size)
    AV = a.crop(((a.width - s) // 2, (a.height - s) // 2, (a.width + s) // 2, (a.height + s) // 2))

# ---------- plane geometry (108-unit space)
OFF = (-2, 3)
BODY = [(-22, -2), (24, -22), (10, 22), (2, 6)]
FACES = [(BODY, (255, 255, 255)),
         ([(-22, -2), (24, -22), (2, 6)], (240, 244, 255)),
         ([(2, 6), (8, 16), (10, 22)], (210, 220, 240)),
         ([(2, 6), (24, -22), (-6, 4)], (200, 210, 235)),
         ([(14, -28), (30, -20), (22, -12)], (220, 40, 50)),
         ([(20, -14), (30, -20), (25, -9)], (255, 255, 255))]
POM = ((14, -28), 3)
def tx(pts, s, cx, cy): return [(cx + (x + OFF[0]) * s, cy + (y + OFF[1]) * s) for x, y in pts]
def poly_d(pts): return 'M' + ' L'.join(f'{x:.2f},{y:.2f}' for x, y in pts) + ' Z'

def circle_icon(px, pom=True, ratio=0.60):
    big = px * 4
    if AV is not None:
        a = AV.resize((big, big), Image.LANCZOS)
        m = Image.new('L', (big, big), 0); ImageDraw.Draw(m).ellipse([0, 0, big - 1, big - 1], fill=255)
        o = Image.new('RGBA', (big, big), (0, 0, 0, 0)); o.paste(a, (0, 0), m)
        return o.resize((px, px), Image.LANCZOS)
    g = Image.new('RGB', (big, big)); gp = g.load()
    for y in range(big):
        t = y / (big - 1); c = (int(27 * (1 - t) + 11 * t), int(31 * (1 - t) + 13 * t), int(51 * (1 - t) + 20 * t))
        for x in range(big): gp[x, y] = c
    m = Image.new('L', (big, big), 0); ImageDraw.Draw(m).ellipse([0, 0, big - 1, big - 1], fill=255)
    im = Image.new('RGBA', (big, big), (0, 0, 0, 0)); im.paste(g, (0, 0), m)
    d = ImageDraw.Draw(im); s = big * ratio / 52.0
    for pts, col in FACES: d.polygon(tx(pts, s, big / 2, big / 2), fill=col + (255,))
    if pom:
        (x, y), r = POM; cx, cy = tx([(x, y)], s, big / 2, big / 2)[0]; rr = r * s
        d.ellipse([cx - rr, cy - rr, cx + rr, cy + rr], fill=(255, 255, 255, 255))
    return im.resize((px, px), Image.LANCZOS)

def plane_only(w, h, fit=0.86):
    W, H = w * 4, h * 4
    im = Image.new('RGBA', (W, H), (0, 0, 0, 0)); s = min(W, H) * fit / 52.0
    ImageDraw.Draw(im).polygon(tx(BODY, s, W / 2, H / 2), fill=(255, 255, 255, 255))
    return im.resize((w, h), Image.LANCZOS)

def save_webp(img, path): img.save(path, 'WEBP', lossless=True, quality=100)
count = 0
def done(p):
    global count; count += 1

# ---------- 1. launcher icons
pre = 'drop' if os.path.exists(f'{R}/mipmap-xxxhdpi/dropgram_foreground.png') else 'shuza'
VARIANTS = [  # (bg name, fg name, legacy name, top, bottom)
    (f'{pre}gram_icon_background', f'{pre}gram_foreground', 'ic_launcher', (0x0B, 0x0D, 0x14), (0x1B, 0x1F, 0x33)),
    (f'{pre}icon_2_bg', f'{pre}icon_2_fg', 'icon_2_launcher', (0x05, 0x05, 0x08), (0x12, 0x12, 0x1A)),
    (f'{pre}icon_3_bg', f'{pre}icon_3_fg', 'icon_3_launcher', (0x2A, 0x0F, 0x25), (0x4A, 0x1F, 0x3D)),
    (f'{pre}icon_4_bg', f'{pre}icon_4_fg', 'icon_4_launcher', (0x06, 0x1E, 0x2C), (0x0B, 0x3A, 0x52)),
    (f'{pre}icon_5_bg', f'{pre}icon_5_fg', 'icon_5_launcher', (0x2E, 0x07, 0x0B), (0x55, 0x10, 0x18)),
    (f'{pre}icon_6_bg', f'{pre}icon_6_fg', 'icon_6_launcher', (0x2B, 0x20, 0x05), (0x4D, 0x39, 0x0A)),
]
FG = {'mdpi': 108, 'hdpi': 162, 'xhdpi': 216, 'xxhdpi': 324, 'xxxhdpi': 432}
LG = {'mdpi': 48, 'hdpi': 72, 'xhdpi': 96, 'xxhdpi': 144, 'xxxhdpi': 192}
def hexc(t): return '#%02X%02X%02X' % t
def launcher_fg(S=1728):
    d = int(S * 66 / 108)
    fg = Image.new('RGBA', (S, S), (0, 0, 0, 0))
    ic = circle_icon(d // 4) if AV is not None else None
    if AV is not None:
        fg.paste(ic.resize((d, d), Image.LANCZOS), ((S - d) // 2, (S - d) // 2), ic.resize((d, d), Image.LANCZOS))
        return fg
    dr = ImageDraw.Draw(fg); s = S * 46 / 108 / 46 * 1.0
    for pts, col in FACES: dr.polygon(tx(pts, s, S / 2, S / 2), fill=col + (255,))
    (x, y), r = POM; cx, cy = tx([(x, y)], s, S / 2, S / 2)[0]
    dr.ellipse([cx - r * s, cy - r * s, cx + r * s, cy + r * s], fill=(255, 255, 255, 255))
    return fg
fg_img = launcher_fg()
for bgn, fgn, ln, top, bot in VARIANTS:
    if os.path.isdir(f'{R}/drawable'):
        open(f'{R}/drawable/{bgn}.xml', 'w').write(
            f'<?xml version="1.0" encoding="utf-8"?>\n<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">\n'
            f'    <gradient android:type="linear" android:angle="270" android:startColor="{hexc(bot)}" android:endColor="{hexc(top)}" />\n</shape>\n'); done(0)
    for dens, px in FG.items():
        os.makedirs(f'{R}/mipmap-{dens}', exist_ok=True)
        fg_img.resize((px, px), Image.LANCZOS).save(f'{R}/mipmap-{dens}/{fgn}.png'); done(0)
    for dens, px in LG.items():
        big = px * 4
        base = Image.new('RGBA', (big, big)); bp = base.load()
        for y in range(big):
            t = y / (big - 1); c = tuple(int(bot[i] * (1 - t) + top[i] * t) for i in range(3)) + (255,)
            for x in range(big): bp[x, y] = c
        f = fg_img.resize((int(big * 1.5),) * 2, Image.LANCZOS); base.alpha_composite(f, ((big - f.width) // 2,) * 2)
        for suf, shape in (('', 'rr'), ('_round', 'c')):
            m = Image.new('L', (big, big), 0); dd = ImageDraw.Draw(m)
            (dd.rounded_rectangle([0, 0, big - 1, big - 1], radius=int(big * .22), fill=255) if shape == 'rr' else dd.ellipse([0, 0, big - 1, big - 1], fill=255))
            o = Image.new('RGBA', (big, big), (0, 0, 0, 0)); o.paste(base, (0, 0), m)
            o.resize((px, px), Image.LANCZOS).save(f'{R}/mipmap-{dens}/{ln}{suf}.png'); done(0)

# ---------- 2. webp logos (only files that already exist, same sizes)
for d in glob.glob(f'{R}/drawable*'):
    for name in ('ic_launcher_dr', 'logo_middle', 'book_logo'):
        p = f'{d}/{name}.webp'
        if os.path.exists(p):
            w, h = Image.open(p).size; save_webp(circle_icon(w, pom=(w >= 30)), p); done(0)
    p = f'{d}/intro_tg_plane.webp'
    if os.path.exists(p):
        w, h = Image.open(p).size; save_webp(plane_only(w, h), p); done(0)
    p = f'{d}/notification.webp'
    if os.path.exists(p):
        w, h = Image.open(p).size; save_webp(plane_only(w, h, 0.80), p); done(0)

# ---------- 3. SVG
def svg_shapes(size, cx, cy, ratio):
    s = size * ratio / 52.0
    parts = [f'<circle cx="{cx}" cy="{cy}" r="{size / 2}" fill="#151827"/>']
    for pts, col in FACES:
        parts.append(f'<path d="{poly_d(tx(pts, s, cx, cy))}" fill="#{col[0]:02X}{col[1]:02X}{col[2]:02X}"/>')
    return ''.join(parts)
if os.path.isdir(f'{R}/raw'):
    open(f'{R}/raw/qr_logo.svg', 'w').write('<?xml version="1.0" encoding="UTF-8"?><svg width="150px" height="150px" viewBox="0 0 150 150" version="1.1" xmlns="http://www.w3.org/2000/svg">' + svg_shapes(150, 75, 75, 0.60) + '</svg>'); done(0)

# ---------- 4. Lottie (static, same canvas and frame range)
def lottie(with_circle):
    layers = []; ind = 1
    ks = {"o": {"a": 0, "k": 100}, "r": {"a": 0, "k": 0}, "p": {"a": 0, "k": [256, 256, 0]}, "a": {"a": 0, "k": [0, 0, 0]}, "s": {"a": 0, "k": [100, 100, 100]}}
    tr = {"ty": "tr", "p": {"a": 0, "k": [0, 0]}, "a": {"a": 0, "k": [0, 0]}, "s": {"a": 0, "k": [100, 100]}, "r": {"a": 0, "k": 0}, "o": {"a": 0, "k": 100}}
    fill = lambda c: {"ty": "fl", "c": {"a": 0, "k": [c[0] / 255, c[1] / 255, c[2] / 255, 1]}, "o": {"a": 0, "k": 100}, "r": 1}
    path = lambda pts: {"ty": "sh", "ks": {"a": 0, "k": {"c": True, "v": [[x - 256, y - 256] for x, y in pts], "i": [[0, 0]] * len(pts), "o": [[0, 0]] * len(pts)}}}
    def layer(shapes, nm):
        nonlocal ind
        layers.append({"ddd": 0, "ind": ind, "ty": 4, "nm": nm, "sr": 1, "ks": ks, "ao": 0, "shapes": shapes, "ip": 0, "op": 74, "st": 0, "bm": 0}); ind += 1
    faces = FACES if with_circle else [(BODY, (255, 255, 255))]
    s = 512 * (0.60 if with_circle else 0.86) / 52.0
    for k, (pts, col) in enumerate(faces):
        layer([{"ty": "gr", "it": [path(tx(pts, s, 256, 256)), fill(col), tr], "nm": "f"}], f"Plane{k}")
    if with_circle:
        layer([{"ty": "gr", "it": [{"ty": "el", "p": {"a": 0, "k": [0, 0]}, "s": {"a": 0, "k": [512, 512]}}, fill((21, 24, 39)), tr], "nm": "c"}], "Circle")
    return {"v": "5.5.2", "fr": 60, "ip": 20, "op": 74, "w": 512, "h": 512, "nm": "DropGram", "ddd": 0, "assets": [], "layers": layers}
if os.path.isdir(f'{R}/raw'):
    json.dump(lottie(False), open(f'{R}/raw/plane_logo_plain.json', 'w'), separators=(',', ':')); done(0)
    json.dump(lottie(True), open(f'{R}/raw/qr_code_logo.json', 'w'), separators=(',', ':')); done(0)

# ---------- 5. "DropGram" wordmark vectors + splash
WM = {'telegram_logo': "M32.05 22.56Q32.05 27.30 29.95 30.99Q27.86 34.67 24.01 36.69Q20.17 38.72 15.11 38.72H3.00V6.40H15.11Q20.22 6.40 24.04 8.43Q27.86 10.46 29.95 14.12Q32.05 17.77 32.05 22.56ZM24.04 22.56Q24.04 18.10 21.55 15.61Q19.06 13.13 14.60 13.13H10.87V31.91H14.60Q19.06 31.91 21.55 29.47Q24.04 27.03 24.04 22.56ZM52.39 12.76V21.09H50.23Q47.28 21.09 45.81 22.35Q44.34 23.62 44.34 26.80V38.72H36.46V13.03H44.34V17.31Q45.72 15.20 47.79 13.98Q49.86 12.76 52.39 12.76ZM54.60 25.88Q54.60 21.92 56.35 18.90Q58.10 15.89 61.14 14.28Q64.18 12.67 67.95 12.67Q71.72 12.67 74.76 14.28Q77.80 15.89 79.55 18.90Q81.30 21.92 81.30 25.88Q81.30 29.83 79.53 32.85Q77.76 35.87 74.69 37.48Q71.63 39.09 67.86 39.09Q64.08 39.09 61.07 37.48Q58.05 35.87 56.33 32.87Q54.60 29.88 54.60 25.88ZM73.29 25.88Q73.29 22.79 71.75 21.13Q70.21 19.48 67.95 19.48Q65.65 19.48 64.13 21.11Q62.61 22.75 62.61 25.88Q62.61 28.96 64.11 30.62Q65.60 32.27 67.86 32.27Q70.11 32.27 71.70 30.62Q73.29 28.96 73.29 25.88ZM101.28 12.67Q104.45 12.67 107.03 14.28Q109.61 15.89 111.10 18.88Q112.60 21.87 112.60 25.83Q112.60 29.79 111.10 32.80Q109.61 35.82 107.03 37.45Q104.45 39.09 101.28 39.09Q98.61 39.09 96.56 37.98Q94.51 36.88 93.36 35.13V50.96H85.49V13.03H93.36V16.67Q94.51 14.87 96.54 13.77Q98.56 12.67 101.28 12.67ZM98.93 19.52Q96.58 19.52 94.95 21.23Q93.31 22.93 93.31 25.88Q93.31 28.82 94.95 30.53Q96.58 32.23 98.93 32.23Q101.28 32.23 102.93 30.50Q104.59 28.78 104.59 25.83Q104.59 22.88 102.96 21.20Q101.32 19.52 98.93 19.52ZM138.19 16.62Q137.32 15.01 135.69 14.16Q134.05 13.31 131.84 13.31Q128.02 13.31 125.72 15.82Q123.42 18.33 123.42 22.52Q123.42 26.98 125.83 29.49Q128.25 32.00 132.49 32.00Q135.39 32.00 137.39 30.53Q139.39 29.05 140.31 26.29H130.32V20.49H147.45V27.81Q146.57 30.76 144.48 33.29Q142.38 35.82 139.16 37.38Q135.94 38.95 131.89 38.95Q127.10 38.95 123.35 36.85Q119.60 34.76 117.50 31.03Q115.41 27.30 115.41 22.52Q115.41 17.73 117.50 13.98Q119.60 10.23 123.33 8.13Q127.05 6.04 131.84 6.04Q137.64 6.04 141.62 8.84Q145.61 11.65 146.89 16.62ZM167.75 12.76V21.09H165.58Q162.64 21.09 161.16 22.35Q159.69 23.62 159.69 26.80V38.72H151.82V13.03H159.69V17.31Q161.07 15.20 163.14 13.98Q165.21 12.76 167.75 12.76ZM181.28 12.67Q184.00 12.67 186.04 13.77Q188.09 14.87 189.20 16.67V13.03H197.07V38.72H189.20V35.08Q188.05 36.88 186.00 37.98Q183.95 39.09 181.23 39.09Q178.10 39.09 175.53 37.45Q172.95 35.82 171.45 32.80Q169.96 29.79 169.96 25.83Q169.96 21.87 171.45 18.88Q172.95 15.89 175.53 14.28Q178.10 12.67 181.28 12.67ZM183.58 19.52Q181.23 19.52 179.60 21.20Q177.97 22.88 177.97 25.83Q177.97 28.78 179.60 30.50Q181.23 32.23 183.58 32.23Q185.93 32.23 187.56 30.53Q189.20 28.82 189.20 25.88Q189.20 22.93 187.56 21.23Q185.93 19.52 183.58 19.52ZM246.00 23.71V38.72H238.17V24.77Q238.17 22.29 236.86 20.93Q235.55 19.57 233.25 19.57Q230.95 19.57 229.64 20.93Q228.32 22.29 228.32 24.77V38.72H220.50V24.77Q220.50 22.29 219.19 20.93Q217.87 19.57 215.57 19.57Q213.27 19.57 211.96 20.93Q210.65 22.29 210.65 24.77V38.72H202.78V13.03H210.65V16.26Q211.84 14.64 213.78 13.70Q215.71 12.76 218.15 12.76Q221.05 12.76 223.33 14.00Q225.61 15.24 226.90 17.54Q228.23 15.43 230.53 14.09Q232.84 12.76 235.55 12.76Q240.34 12.76 243.17 15.66Q246.00 18.56 246.00 23.71Z", 'telegram_logo_2': "M34.44 24.07Q34.44 29.20 32.17 33.19Q29.90 37.18 25.74 39.37Q21.58 41.56 16.10 41.56H3.00V6.59H16.10Q21.63 6.59 25.77 8.78Q29.90 10.97 32.17 14.93Q34.44 18.89 34.44 24.07ZM25.77 24.07Q25.77 19.24 23.08 16.55Q20.39 13.86 15.55 13.86H11.52V34.19H15.55Q20.39 34.19 23.08 31.55Q25.77 28.91 25.77 24.07ZM56.46 13.46V22.48H54.12Q50.93 22.48 49.33 23.85Q47.74 25.22 47.74 28.66V41.56H39.22V13.76H47.74V18.39Q49.23 16.10 51.47 14.78Q53.72 13.46 56.46 13.46ZM58.85 27.66Q58.85 23.38 60.74 20.11Q62.63 16.85 65.92 15.11Q69.21 13.36 73.30 13.36Q77.38 13.36 80.67 15.11Q83.96 16.85 85.85 20.11Q87.74 23.38 87.74 27.66Q87.74 31.94 85.83 35.21Q83.91 38.47 80.59 40.21Q77.28 41.96 73.20 41.96Q69.11 41.96 65.85 40.21Q62.58 38.47 60.72 35.23Q58.85 31.99 58.85 27.66ZM79.08 27.66Q79.08 24.32 77.41 22.53Q75.74 20.74 73.30 20.74Q70.81 20.74 69.16 22.50Q67.52 24.27 67.52 27.66Q67.52 31.00 69.14 32.79Q70.76 34.59 73.20 34.59Q75.64 34.59 77.36 32.79Q79.08 31.00 79.08 27.66ZM109.37 13.36Q112.80 13.36 115.59 15.11Q118.38 16.85 120.00 20.09Q121.62 23.33 121.62 27.61Q121.62 31.89 120.00 35.16Q118.38 38.42 115.59 40.19Q112.80 41.96 109.37 41.96Q106.48 41.96 104.26 40.76Q102.04 39.57 100.80 37.67V54.81H92.28V13.76H100.80V17.70Q102.04 15.75 104.23 14.56Q106.43 13.36 109.37 13.36ZM106.82 20.79Q104.28 20.79 102.52 22.63Q100.75 24.47 100.75 27.66Q100.75 30.85 102.52 32.69Q104.28 34.54 106.82 34.54Q109.37 34.54 111.16 32.67Q112.95 30.80 112.95 27.61Q112.95 24.42 111.18 22.60Q109.42 20.79 106.82 20.79ZM149.32 17.65Q148.37 15.90 146.61 14.98Q144.84 14.06 142.45 14.06Q138.31 14.06 135.82 16.77Q133.33 19.49 133.33 24.02Q133.33 28.86 135.94 31.57Q138.56 34.29 143.14 34.29Q146.28 34.29 148.45 32.69Q150.62 31.10 151.61 28.11H140.80V21.83H159.34V29.75Q158.39 32.94 156.12 35.68Q153.86 38.42 150.37 40.12Q146.88 41.81 142.50 41.81Q137.31 41.81 133.25 39.54Q129.19 37.28 126.93 33.24Q124.66 29.20 124.66 24.02Q124.66 18.84 126.93 14.78Q129.19 10.72 133.23 8.45Q137.27 6.19 142.45 6.19Q148.72 6.19 153.03 9.23Q157.34 12.27 158.74 17.65ZM181.31 13.46V22.48H178.96Q175.78 22.48 174.18 23.85Q172.59 25.22 172.59 28.66V41.56H164.07V13.76H172.59V18.39Q174.08 16.10 176.32 14.78Q178.57 13.46 181.31 13.46ZM195.95 13.36Q198.89 13.36 201.11 14.56Q203.33 15.75 204.52 17.70V13.76H213.04V41.56H204.52V37.62Q203.28 39.57 201.06 40.76Q198.84 41.96 195.90 41.96Q192.52 41.96 189.73 40.19Q186.94 38.42 185.32 35.16Q183.70 31.89 183.70 27.61Q183.70 23.33 185.32 20.09Q186.94 16.85 189.73 15.11Q192.52 13.36 195.95 13.36ZM198.44 20.79Q195.90 20.79 194.13 22.60Q192.37 24.42 192.37 27.61Q192.37 30.80 194.13 32.67Q195.90 34.54 198.44 34.54Q200.98 34.54 202.75 32.69Q204.52 30.85 204.52 27.66Q204.52 24.47 202.75 22.63Q200.98 20.79 198.44 20.79ZM266.00 25.32V41.56H257.53V26.46Q257.53 23.77 256.11 22.30Q254.69 20.83 252.20 20.83Q249.71 20.83 248.29 22.30Q246.87 23.77 246.87 26.46V41.56H238.40V26.46Q238.40 23.77 236.98 22.30Q235.56 20.83 233.07 20.83Q230.58 20.83 229.16 22.30Q227.74 23.77 227.74 26.46V41.56H219.22V13.76H227.74V17.25Q229.03 15.50 231.13 14.48Q233.22 13.46 235.86 13.46Q239.00 13.46 241.46 14.81Q243.93 16.15 245.32 18.64Q246.77 16.35 249.26 14.91Q251.75 13.46 254.69 13.46Q259.87 13.46 262.94 16.60Q266.00 19.74 266.00 25.32Z"}
for name, pd in WM.items():
    p = f'{R}/drawable/{name}.xml'
    if os.path.exists(p):
        src = open(p).read(); head = src[:src.index('>') + 1]
        open(p, 'w').write(f'{head}\n    <path android:fillColor="#FFFFFFFF" android:fillType="nonZero" android:pathData="{pd}"/>\n</vector>\n'); done(0)
s = 320 * 0.60 / 52.0
paths = ''.join(f'<path android:fillColor="#{c[0]:02X}{c[1]:02X}{c[2]:02X}" android:pathData="{poly_d(tx(p, s, 160, 160))}"/>' for p, c in FACES)
if os.path.isdir(f'{R}/drawable'):
    open(f'{R}/drawable/tg_splash_320.xml', 'w').write(
        '<vector xmlns:android="http://schemas.android.com/apk/res/android"\n    android:width="320dp" android:height="320dp" android:viewportWidth="320" android:viewportHeight="320">\n'
        f'    <path android:fillColor="#151827" android:pathData="M160,60 a100,100 0 1,0 0.01,0 Z"/>\n    {paths}\n</vector>\n'); done(0)

print(f'done: {count} files written' + (' (avatar used for round icons)' if AV is not None else ''))
