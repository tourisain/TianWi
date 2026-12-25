"""Design preview of the simplified TianWi home screen (not a real screenshot)."""
from PIL import Image, ImageDraw, ImageFont, ImageFilter
import math

W, H = 1080, 2400
S = 2.75
def dp(v): return int(round(v * S))
BG = (242, 239, 232); INK = (17, 17, 17); SEC = (110, 104, 94); TER = (162, 154, 141)
BOD = '/root/TianWi/app/src/main/res/font/bodoni_medium.ttf'
BODI = '/root/TianWi/app/src/main/res/font/cormorant_italic.ttf'
COR = '/root/TianWi/app/src/main/res/font/cormorant_light.ttf'
INTER = '/root/TianWi/app/src/main/res/font/inter_regular.ttf'
INTERM = '/root/TianWi/app/src/main/res/font/inter_medium.ttf'
SERIF = '/usr/share/fonts/opentype/noto/NotoSerifCJK-Regular.ttc'

def font(path, size, index=None):
    size = int(round(size))
    return ImageFont.truetype(path, size) if index is None else ImageFont.truetype(path, size, index=index)

def tw(d, s, f): return d.textlength(s, font=f)

def background():
    im = Image.new('RGB', (W, H), BG)
    light = Image.new('L', (W, H), 0); ld = ImageDraw.Draw(light)
    ld.ellipse([-W*0.5, -H*0.1, W*1.1, H*0.55], fill=90)
    light = light.filter(ImageFilter.GaussianBlur(W*0.25))
    im = Image.composite(Image.new('RGB', (W, H), (252, 250, 245)), im, light)
    shade = Image.new('L', (W, H), 0); sd = ImageDraw.Draw(shade)
    sd.ellipse([W*0.55, H*0.45, W*1.4, H*1.1], fill=40)
    shade = shade.filter(ImageFilter.GaussianBlur(W*0.22))
    im = Image.composite(Image.new('RGB', (W, H), (226, 219, 207)), im, shade)
    noise = Image.effect_noise((W, H), 15).convert('L')
    return Image.composite(Image.new('RGB', (W, H), (30, 26, 20)), im, noise.point(lambda v: int(v*0.045)))

im = background(); d = ImageDraw.Draw(im, 'RGBA')

# status bar
f_status = font(INTER, 10*S)
d.text((dp(24), dp(10)), '23:45', font=f_status, fill=INK, anchor='la')
bx = W - dp(24)
d.rounded_rectangle([bx-dp(22), dp(11), bx, dp(20)], radius=dp(3), outline=(17,17,17,180), width=max(1, dp(0.8)))
d.rectangle([bx-dp(20), dp(13), bx-dp(5), dp(18)], fill=INK)
for r in [dp(4), dp(7), dp(10)]:
    d.arc([bx-dp(45)-r, dp(11)-r, bx-dp(45)+r, dp(11)+r], 200, 340, fill=(17,17,17,200), width=max(1, dp(0.7)))

# top bar
name_f = font(BOD, 27*S)
d.text((dp(24), dp(24+28)), 'TianWi', font=name_f, fill=INK, anchor='lm')
cx, cy, r = W-dp(46), dp(24+28), dp(22)
shadow = Image.new('RGBA', (W, H), (0,0,0,0)); sd = ImageDraw.Draw(shadow)
sd.ellipse([cx-r-dp(2), cy-r+dp(2), cx+r+dp(2), cy+r+dp(4)], fill=(0,0,0,26))
shadow = shadow.filter(ImageFilter.GaussianBlur(dp(5)))
im = Image.alpha_composite(im.convert('RGBA'), shadow).convert('RGB'); d = ImageDraw.Draw(im, 'RGBA')
d.ellipse([cx-r, cy-r, cx+r, cy+r], fill=(255,255,255,26), outline=(255,255,255,60), width=1)
for yy, xx in [(cy-dp(5), cx+dp(4)), (cy+dp(5), cx-dp(4))]:
    d.line([cx-dp(7), yy, cx+dp(7), yy], fill=INK, width=max(1, dp(1.2)))
    d.ellipse([xx-dp(2.2), yy-dp(2.2), xx+dp(2.2), yy+dp(2.2)], outline=INK, width=max(1, dp(1.2)))

# header
x = dp(24)
city_f = font(SERIF, 23*S, 2); caption_f = font(SERIF, 10.5*S, 2)
d.text((x, dp(100)), '上海', font=city_f, fill=INK, anchor='la')
d.text((W-dp(24), dp(116)), '12月12日 周六', font=caption_f, fill=TER, anchor='ra')
d.text((W-dp(24), dp(137)), '更新于 17:37:08 · 12s', font=caption_f, fill=SEC, anchor='ra')

# hero
hero_top = dp(190)
def glyph(kind, cx, cy, size, color, width):
    def P(nx, ny): return (cx+(nx-0.5)*size, cy+(ny-0.5)*size)
    def line(a, b): d.line([P(*a), P(*b)], fill=color, width=width)
    def cloud(dx=0.0, dy=0.0, scale=0.9):
        seq = [(0.20,0.70),(0.10,0.69),(0.06,0.61),(0.09,0.54),(0.16,0.50),
               (0.16,0.42),(0.20,0.35),(0.29,0.32),(0.37,0.34),(0.43,0.40),
               (0.47,0.31),(0.54,0.25),(0.63,0.25),(0.71,0.30),(0.76,0.44),
               (0.84,0.45),(0.90,0.51),(0.93,0.60),(0.90,0.67),(0.80,0.70)]
        pts = [P(nx*scale+dx, ny*scale+dy) for nx, ny in seq]
        d.line(pts+[pts[0]], fill=color, width=width, joint='curve')
    if kind == 'partly':
        scx, scy = P(0.31, 0.30); sr = 0.105*size
        d.ellipse([scx-sr, scy-sr, scx+sr, scy+sr], outline=color, width=width)
        for ang in [180, 225, 270, 315, 0]:
            a = math.radians(ang); r1 = 0.19*size; r2 = 0.29*size
            d.line([(scx+math.cos(a)*r1, scy+math.sin(a)*r1), (scx+math.cos(a)*r2, scy+math.sin(a)*r2)], fill=color, width=width)
        cloud(0.10, 0.12, 0.82)
    elif kind == 'cloudy':
        cloud(0.05, -0.05, 0.78); cloud(0.0, 0.06, 0.88)
    elif kind == 'rain':
        cloud(0.0, -0.06, 0.88)
        for nx in [0.30, 0.50, 0.70]: line((nx, 0.79), (nx-0.05, 0.94))
    elif kind == 'sun':
        scx, scy = P(0.5, 0.5); sr = 0.17*size
        d.ellipse([scx-sr, scy-sr, scx+sr, scy+sr], outline=color, width=width)
        for ang in range(0, 360, 45):
            a = math.radians(ang); r1 = 0.27*size; r2 = 0.38*size
            d.line([(scx+math.cos(a)*r1, scy+math.sin(a)*r1), (scx+math.cos(a)*r2, scy+math.sin(a)*r2)], fill=color, width=width)

glyph('partly', W-dp(24+100)+dp(4), hero_top+dp(100), dp(200), (17,17,17,45), dp(1.1))
hero_f = font(COR, 126*S)
d.text((x, hero_top-dp(4)), '18', font=hero_f, fill=INK, anchor='la')
num_w = tw(d, '18', hero_f)
d.text((x+num_w+dp(1), hero_top+dp(24)), '°', font=font(COR, 50*S), fill=INK, anchor='la')
d.text((x, hero_top+dp(132)), '局部多云', font=font(SERIF, 17*S, 2), fill=INK, anchor='la')
d.text((x, hero_top+dp(166)), '体感 5°', font=font(SERIF, 12*S, 2), fill=SEC, anchor='la')
d.text((W-dp(24), hero_top+dp(166)), '最高 9°   最低 3°', font=font(SERIF, 12*S, 2), fill=TER, anchor='ra')

# hourly
hy = dp(424)
hours = [('23',7,'partly'),('00',6,'cloudy'),('01',6,'cloudy'),('02',5,'rain'),('03',5,'rain'),('04',4,'cloudy'),('05',4,'cloudy'),('06',5,'sun')]
hf = font(INTER, 9.5*S); htf = font(COR, 18*S)
for i, (label, temp, kind) in enumerate(hours):
    cx0 = dp(24+27) + i*dp(54)
    d.text((cx0, hy), label, font=hf, fill=INK if i == 0 else TER, anchor='ma')
    glyph(kind, cx0, hy+dp(23), dp(22), INK if i == 0 else (17,17,17,140), max(1, dp(1.05)))
    d.text((cx0, hy+dp(46)), f'{temp}°', font=htf, fill=INK if i == 0 else SEC, anchor='ma')

# forecast
fy = dp(536)
days = [('今天','partly',3,9),('明天','cloudy',4,10),('周日','rain',2,8),('周一','rain',2,7),('周二','cloudy',3,8),('周三','sun',4,10),('周四','partly',5,11)]
dayf = font(SERIF, 13.5*S, 2); tempf = font(COR, 17*S)
for i, (day, kind, lo, hi) in enumerate(days):
    ry = fy + i*dp(50)
    d.text((x, ry+dp(17)), day, font=dayf, fill=INK if i == 0 else (17,17,17,200), anchor='la')
    glyph(kind, x+dp(64.5), ry+dp(25), dp(21), (17,17,17,217), max(1, dp(1.05)))
    d.text((W-dp(24)-dp(52), ry+dp(17)), f'{lo}°', font=tempf, fill=SEC, anchor='ra')
    d.text((W-dp(24), ry+dp(17)), f'{hi}°', font=tempf, fill=INK, anchor='ra')

im.save('assets/icon/final/mockup-home.png')
print('saved')
