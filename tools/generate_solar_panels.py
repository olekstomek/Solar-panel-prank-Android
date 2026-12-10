"""Generates the vector solar panels in app/src/main/res/drawable, plus SVG copies for previews.

Usage: python3 tools/generate_solar_panels.py app/src/main/res/drawable /tmp/solar-panel-svg
"""
import sys, os
W, H = 360, 720

def rect(x, y, w, h):
    f = lambda v: ('%.2f' % v).rstrip('0').rstrip('.')
    return f"M{f(x)},{f(y)}h{f(w)}v{f(h)}h{f(-w)}z"

def diamond(cx, cy, r):
    f = lambda v: ('%.2f' % v).rstrip('0').rstrip('.')
    return f"M{f(cx)},{f(cy-r)}l{f(r)},{f(r)}l{f(-r)},{f(r)}l{f(-r)},{f(-r)}z"

class Img:
    def __init__(self): self.layers = []
    def solid(self, color, paths, alpha=None): self.layers.append(('solid', color, ''.join(paths), alpha))
    def grad(self, stops, x1, y1, x2, y2, paths): self.layers.append(('grad', stops, ''.join(paths), (x1, y1, x2, y2)))

def argb(c, a=None):
    c = c.lstrip('#')
    return '#' + (('%02X' % round(a * 255)) if a is not None else '') + c.upper()

def to_vd(img):
    out = ['<?xml version="1.0" encoding="utf-8"?>',
           '<vector xmlns:android="http://schemas.android.com/apk/res/android"',
           '    xmlns:aapt="http://schemas.android.com/aapt"',
           f'    android:width="{W}dp"', f'    android:height="{H}dp"',
           f'    android:viewportWidth="{W}"', f'    android:viewportHeight="{H}">']
    for kind, c, d, extra in img.layers:
        if kind == 'solid':
            alpha = f'\n        android:fillAlpha="{extra}"' if extra is not None else ''
            out.append(f'    <path\n        android:fillColor="{argb(c)}"{alpha}\n        android:pathData="{d}" />')
        else:
            x1, y1, x2, y2 = extra
            items = '\n'.join(f'                    <item android:color="{argb(col, a)}" android:offset="{off}" />' for off, col, a in c)
            out.append(f'''    <path android:pathData="{d}">
        <aapt:attr name="android:fillColor">
            <gradient
                android:type="linear"
                android:startX="{x1}" android:startY="{y1}"
                android:endX="{x2}" android:endY="{y2}">
{items}
            </gradient>
        </aapt:attr>
    </path>''')
    out.append('</vector>\n')
    return '\n'.join(out)

def to_svg(img):
    out = [f'<svg xmlns="http://www.w3.org/2000/svg" width="{W}" height="{H}" viewBox="0 0 {W} {H}"><defs>']
    body = []
    for i, (kind, c, d, extra) in enumerate(img.layers):
        if kind == 'solid':
            op = f' fill-opacity="{extra}"' if extra is not None else ''
            body.append(f'<path fill="{c}"{op} d="{d}"/>')
        else:
            x1, y1, x2, y2 = extra
            stops = ''.join(f'<stop offset="{off}" stop-color="{col}" stop-opacity="{a if a is not None else 1}"/>' for off, col, a in c)
            out.append(f'<linearGradient id="g{i}" gradientUnits="userSpaceOnUse" x1="{x1}" y1="{y1}" x2="{x2}" y2="{y2}">{stops}</linearGradient>')
            body.append(f'<path fill="url(#g{i})" d="{d}"/>')
    out.append('</defs>'); out += body; out.append('</svg>')
    return ''.join(out)

FULL = [rect(0, 0, W, H)]

def sheen(img, strength=0.10):
    img.grad([(0, '#FFFFFF', 0.0), (0.45, '#FFFFFF', strength), (0.55, '#FFFFFF', strength * 0.6), (1, '#FFFFFF', 0.0)], 0, 120, W, 600, FULL)

# 1. All-black panel: black backsheet, black cells, faint fingers, glass glare.
def full_black():
    img = Img()
    cols, rows, gap = 6, 12, 2.5
    cw, ch = W / cols, H / rows
    img.solid('#050608', FULL)
    img.grad([(0, '#1A1E25', None), (0.5, '#111419', None), (1, '#1C2029', None)], 0, 0, W, H,
             [rect(c * cw + gap / 2, r * ch + gap / 2, cw - gap, ch - gap) for r in range(rows) for c in range(cols)])
    # thin fingers, drawn across the whole panel; the gaps are painted over them below
    img.solid('#262B33', [rect(0, y, W, 0.6) for y in [r * ch + k * 4 for r in range(rows) for k in range(1, 15)]], 0.55)
    img.solid('#050608', [rect(c * cw - gap / 2, 0, gap, H) for c in range(cols + 1)] + [rect(0, r * ch - gap / 2, W, gap) for r in range(rows + 1)])
    sheen(img, 0.09)
    return img

# 2. Half-cut multi-busbar panel: navy half cells on a white backsheet, split in the middle.
def half_cut():
    img = Img()
    cols, rows = 6, 12           # full cells; each one is cut into a top and bottom half
    cw, ch = W / cols, (H - 6) / rows
    gap, cut = 3, 1.6
    img.solid('#E6EAF0', FULL)
    cells = []
    def y_of(r):  # leave a wider gap across the middle, where the two halves of the panel meet
        return r * ch + (6 if r >= rows // 2 else 0)
    for r in range(rows):
        for c in range(cols):
            x, y = c * cw + gap / 2, y_of(r) + gap / 2
            w, h = cw - gap, ch - gap
            cells.append(rect(x, y, w, (h - cut) / 2))
            cells.append(rect(x, y + (h + cut) / 2, w, (h - cut) / 2))
    img.grad([(0, '#2B3B5C', None), (0.5, '#1E2A44', None), (1, '#2A3858', None)], 0, 0, W, H, cells)
    # fine horizontal fingers
    img.solid('#3A4A6E', [rect(0, y, W, 0.5) for y in range(3, H, 3)], 0.6)
    # white backsheet over the gaps again
    gaps = [rect(c * cw - gap / 2, 0, gap, H) for c in range(cols + 1)]
    for r in range(rows + 1):
        yy = y_of(r) if r < rows else H
        gaps.append(rect(0, yy - gap / 2 - (6 if r == rows // 2 else 0), W, gap + (6 if r == rows // 2 else 0)))
        if r < rows:
            gaps.append(rect(0, y_of(r) + ch / 2 - cut / 2, W, cut))
    img.solid('#E6EAF0', gaps)
    # pseudo-square cells: white clipped corners where four full cells meet
    corner_ys = [y_of(r) for r in range(rows)] + [H, y_of(rows // 2) - 6]
    img.solid('#E6EAF0', [diamond(c * cw, y, 6) for y in corner_ys for c in range(cols + 1)])
    # multi-busbar ribbons, running along the whole string
    img.solid('#B9C1CC', [rect(c * cw + cw * k / 6 - 0.4, 0, 0.8, H) for c in range(cols) for k in range(1, 6)], 0.9)
    sheen(img, 0.07)
    return img

# 3. Thin-film (CdTe-like): one dark glass sheet with narrow scribed strips, no visible cells.
def thin_film():
    img = Img()
    img.grad([(0, '#2B2A22', None), (0.4, '#1C1D17', None), (1, '#25261D', None)], 0, 0, W, H, FULL)
    step = 7.2
    img.solid('#4A4A3A', [rect(x, 0, 0.7, H) for x in [i * step for i in range(1, int(W / step) + 1)]], 0.7)
    # a faint horizontal seam where two glass sheets meet, plus an edge frame line
    img.solid('#0E0F0B', [rect(0, H / 2 - 1.5, W, 3)])
    img.grad([(0, '#7FA08A', 0.0), (0.5, '#7FA08A', 0.12), (1, '#7FA08A', 0.0)], 0, 0, W, H, FULL)
    sheen(img, 0.10)
    return img

# 4. Shingled cells: overlapping strips in long columns, like roof shingles.
def shingled():
    img = Img()
    cols, gap, strip = 5, 7, 22.5
    cw = W / cols
    img.grad([(0, '#0F2147', None), (0.5, '#0A1735', None), (1, '#132A57', None)], 0, 0, W, H, FULL)
    ys = [i * strip for i in range(1, int(H / strip) + 1)]
    img.solid('#040A18', [rect(0, y - 1.6, W, 1.6) for y in ys])     # shadow under each overlap
    img.solid('#3C5A94', [rect(0, y, W, 0.8) for y in ys], 0.8)      # lit edge of the next strip
    img.solid('#1B1E24', [rect(c * cw - gap / 2, 0, gap, H) for c in range(cols + 1)])
    img.solid('#3A3F48', [rect(c * cw - 0.5, 0, 1, H) for c in range(cols + 1)])  # aluminium-ish spacer highlight
    sheen(img, 0.11)
    return img

designs = {'solar_panel_full_black': full_black, 'solar_panel_half_cut': half_cut,
           'solar_panel_thin_film': thin_film, 'solar_panel_shingled': shingled}
vd_dir, svg_dir = sys.argv[1], sys.argv[2]
for name, fn in designs.items():
    img = fn()
    open(os.path.join(vd_dir, name + '.xml'), 'w').write(to_vd(img))
    open(os.path.join(svg_dir, name + '.svg'), 'w').write(to_svg(img))
