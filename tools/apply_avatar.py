#!/usr/bin/env python3
"""Regenerate all launcher icons from the DropGram avatar.
Usage: python3 tools/apply_avatar.py [avatar.jpg | https://dropgrams.com/static/avatar-96.jpg]
Needs: pip install pillow
"""
import sys, os, io, urllib.request
from PIL import Image, ImageDraw
src = sys.argv[1] if len(sys.argv) > 1 else 'https://dropgrams.com/static/avatar-96.jpg'
data = urllib.request.urlopen(src).read() if src.startswith('http') else open(src, 'rb').read()
av = Image.open(io.BytesIO(data)).convert('RGBA')
side = min(av.size); av = av.crop(((av.width-side)//2, (av.height-side)//2, (av.width+side)//2, (av.height+side)//2))
RES = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'TMessagesProj', 'src', 'main', 'res')
names = ['shuzagram_foreground'] + [f'shuzaicon_{i}_fg' for i in range(2, 7)]
legacy = ['ic_launcher'] + [f'icon_{i}_launcher' for i in range(2, 7)]
bgs = [(0x0B,0x0D,0x14),(0x05,0x05,0x08),(0x2A,0x0F,0x25),(0x06,0x1E,0x2C),(0x2E,0x07,0x0B),(0x2B,0x20,0x05)]
fg_sizes = {'mdpi':108,'hdpi':162,'xhdpi':216,'xxhdpi':324,'xxxhdpi':432}
lg_sizes = {'mdpi':48,'hdpi':72,'xhdpi':96,'xxhdpi':144,'xxxhdpi':192}
def circle_fg(S=1728):
    d = int(S * 66 / 108)  # adaptive-icon safe zone
    a = av.resize((d, d), Image.LANCZOS)
    m = Image.new('L', (d, d), 0); ImageDraw.Draw(m).ellipse([0, 0, d-1, d-1], fill=255)
    fg = Image.new('RGBA', (S, S), (0, 0, 0, 0)); fg.paste(a, ((S-d)//2, (S-d)//2), m); return fg
fg = circle_fg()
for i, (n, l, bg) in enumerate(zip(names, legacy, bgs)):
    for dens, px in fg_sizes.items():
        fg.resize((px, px), Image.LANCZOS).save(f'{RES}/mipmap-{dens}/{n}.png')
    for dens, px in lg_sizes.items():
        big = px * 4
        base = Image.new('RGBA', (big, big), bg + (255,))
        f = fg.resize((int(big*1.5),)*2, Image.LANCZOS); base.alpha_composite(f, ((big-f.width)//2,)*2)
        for suffix, shape in (('', 'rr'), ('_round', 'c')):
            m = Image.new('L', (big, big), 0); dr = ImageDraw.Draw(m)
            dr.rounded_rectangle([0,0,big-1,big-1], radius=int(big*.22), fill=255) if shape == 'rr' else dr.ellipse([0,0,big-1,big-1], fill=255)
            o = Image.new('RGBA', (big, big), (0,0,0,0)); o.paste(base, (0,0), m)
            o.resize((px, px), Image.LANCZOS).save(f'{RES}/mipmap-{dens}/{l}{suffix}.png')
print('icons regenerated from', src)
