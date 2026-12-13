"""Generate the inventory-sort README diagrams (sequence + flow), light and dark.

Edit labels here when the sort logic changes, then:
  python3 gen.py .                         # writes the HTML sources
  then export each HTML to PNG/SVG (diagram-design export).
"""
import sys, pathlib

PALETTES = {
  "light": dict(paper="#f1ede2", ink="#2b2b24", muted="#4f5a3a", soft="#5e5846", accent="#3a751d",
      tint="rgba(61,122,31,0.10)", link="#2f5d9a", node="#fbf9f3", rgb="43,43,36", inp="rgba(94,88,70,0.10)"),
  "dark": dict(paper="#2b2924", ink="#efeadb", muted="#c4bca4", soft="#a59d86", accent="#8cc152",
      tint="rgba(140,193,82,0.12)", link="#7fa8dc", node="#36332c", rgb="239,234,219", inp="rgba(196,188,164,0.10)"),
}

MONO = "'Geist Mono', ui-monospace, monospace"
SANS = "'Geist', system-ui, sans-serif"
SERIF = "'Instrument Serif', serif"

def w4(n): return int(-(-n // 4) * 4)
def mono_w(text, size=8, track=0.08): return len(text) * size * (0.62 + track)

def defs(p, pre):
    m = lambda i, c: f'<marker id="{pre}-{i}" markerWidth="8" markerHeight="6" refX="7" refY="3" orient="auto"><polygon points="0 0, 8 3, 0 6" fill="{c}"/></marker>'
    return f'<defs>{m("arrow", p["muted"])}{m("arrow-accent", p["accent"])}{m("arrow-link", p["link"])}</defs>'

def label(p, cx, y, text, color):
    """Arrow label centered at cx; mask bottom sits 8px above line y."""
    w = w4(mono_w(text) + 12)
    return (f'<rect x="{cx - w/2:g}" y="{y-20}" width="{w}" height="12" rx="2" fill="{p["paper"]}"/>'
            f'<text x="{cx}" y="{y-11}" fill="{color}" font-size="8" font-family="{MONO}" text-anchor="middle" letter-spacing="0.08em">{text}</text>')

def node(p, x, y, w, h, tag, name, subs, kind, anchor="middle"):
    fill, stroke, dash, tagc = {
        "focal": (p["tint"], p["accent"], "", p["accent"]),
        "backend": (p["node"], p["ink"], "", p["soft"]),
        "input": (p["inp"], p["soft"], "", p["soft"]),
    }[kind]
    tw = w4(mono_w(tag, 7) + 8)
    cx = x + w / 2
    out = [f'<rect x="{x}" y="{y}" width="{w}" height="{h}" rx="6" fill="{p["paper"]}"/>',
           f'<rect x="{x}" y="{y}" width="{w}" height="{h}" rx="6" fill="{fill}" stroke="{stroke}" stroke-width="1"{dash}/>',
           f'<rect x="{x+8}" y="{y+8}" width="{tw}" height="12" rx="2" fill="none" stroke="{tagc}" stroke-opacity="0.5" stroke-width="0.8"/>',
           f'<text x="{x+8+tw/2:g}" y="{y+17}" fill="{tagc}" font-size="7" font-family="{MONO}" text-anchor="middle" letter-spacing="0.08em">{tag}</text>',
           f'<text x="{cx:g}" y="{y+36 if len(subs) > 1 else y+32}" fill="{p["ink"]}" font-size="12" font-weight="600" font-family="{SANS}" text-anchor="middle">{name}</text>']
    for i, s in enumerate(subs):
        out.append(f'<text x="{cx:g}" y="{(y+54 if len(subs) > 1 else y+47) + 14*i}" fill="{p["muted"]}" font-size="9" font-family="{MONO}" text-anchor="middle">{s}</text>')
    return "".join(out)

def legend(p, pre, y, items):
    """items: list of (x, kind, text)."""
    out = [f'<line x1="40" y1="{y}" x2="920" y2="{y}" stroke="rgba({p["rgb"]},0.12)" stroke-width="0.8"/>',
           f'<text x="40" y="{y+16}" fill="{p["muted"]}" font-size="8" font-family="{MONO}" letter-spacing="0.18em">LEGEND</text>']
    iy = y + 32
    for x, kind, text in items:
        if kind in ("focal", "backend", "input"):
            f, s = {"focal": (p["tint"], p["accent"]), "backend": (p["node"], p["ink"]), "input": (p["inp"], p["soft"])}[kind]
            out.append(f'<rect x="{x}" y="{iy-6}" width="16" height="12" rx="2" fill="{f}" stroke="{s}" stroke-width="1"/>')
        elif kind == "bar":
            out.append(f'<rect x="{x+6}" y="{iy-8}" width="4" height="16" fill="rgba({p["rgb"]},0.06)" stroke="{p["muted"]}" stroke-width="0.8"/>')
        else:
            c, mk, dash = {"link": (p["link"], "arrow-link", ""), "return": (p["muted"], "arrow", ' stroke-dasharray="5,4"'),
                           "accent": (p["accent"], "arrow-accent", ""), "arrow": (p["muted"], "arrow", "")}[kind]
            out.append(f'<line x1="{x}" y1="{iy}" x2="{x+24}" y2="{iy}" stroke="{c}" stroke-width="1.2"{dash} marker-end="url(#{pre}-{mk})"/>')
        out.append(f'<text x="{x+32}" y="{iy+3}" fill="{p["muted"]}" font-size="8.5" font-family="{SANS}">{text}</text>')
    return "".join(out)

def svg_open(pre, vb, title, desc):
    return (f'<svg viewBox="{vb}" xmlns="http://www.w3.org/2000/svg" role="img" aria-labelledby="{pre}-title {pre}-desc">'
            f'<title id="{pre}-title">{title}</title><desc id="{pre}-desc">{desc}</desc>')

SEQ_TITLE = "How one sort request travels"
FLOW_TITLE = "What the sorter does to a section"

def sequence(p, pre):
    X = [136, 424, 712]
    o = [svg_open(pre, "0 0 960 600", SEQ_TITLE,
         "Sequence diagram: the player clicks the sort button or presses R, the game sends a SortPayload to the server, "
         "the server picks the section, merges and orders the stacks, writes the slots back, and the sorted section returns to the player."),
         defs(p, pre), f'<rect width="960" height="600" fill="{p["paper"]}"/>']
    for cx in X:
        o.append(f'<line x1="{cx}" y1="128" x2="{cx}" y2="516" stroke="rgba({p["rgb"]},0.22)" stroke-width="1" stroke-dasharray="3,3"/>')
    bar = f'fill="rgba({p["rgb"]},0.06)" stroke="{p["muted"]}" stroke-width="0.8"'
    o.append(f'<rect x="420" y="176" width="8" height="304" {bar}/>')
    o.append(f'<rect x="708" y="224" width="8" height="208" {bar}/>')
    # messages: one <g data-step> per arrow + its label, in time order (the GIF reveals them one by one)
    loops = [(264, "PICK SECTION"), (320, "MERGE + ORDER"), (376, "WRITE SLOTS")]
    def loop_label(y, t):
        w = w4(mono_w(t) + 12)
        return (f'<rect x="760" y="{y+6}" width="{w}" height="12" rx="2" fill="{p["paper"]}"/>'
                f'<text x="764" y="{y+15}" fill="{p["muted"]}" font-size="8" font-family="{MONO}" letter-spacing="0.08em">{t}</text>')
    steps = [
        f'<line x1="136" y1="176" x2="420" y2="176" stroke="{p["muted"]}" stroke-width="1.2" marker-end="url(#{pre}-arrow)"/>'
        + label(p, 278, 176, "CLICK OR R KEY", p["muted"]),
        f'<line x1="428" y1="224" x2="708" y2="224" stroke="{p["link"]}" stroke-width="1.2" marker-end="url(#{pre}-arrow-link)"/>'
        + label(p, 568, 224, "SORTPAYLOAD", p["link"]),
        *[f'<path d="M 716 {y} L 752 {y} L 752 {y+24} L 716 {y+24}" fill="none" stroke="{p["muted"]}" stroke-width="1.2" marker-end="url(#{pre}-arrow)"/>'
          + loop_label(y, t) for y, t in loops],
        f'<line x1="708" y1="432" x2="428" y2="432" stroke="{p["muted"]}" stroke-width="1.2" stroke-dasharray="5,4" marker-end="url(#{pre}-arrow)"/>'
        + label(p, 568, 432, "UPDATED SLOTS", p["muted"]),
        f'<line x1="420" y1="480" x2="136" y2="480" stroke="{p["accent"]}" stroke-width="1.4" marker-end="url(#{pre}-arrow-accent)"/>'
        + label(p, 278, 480, "SECTION SORTED", p["accent"]),
    ]
    o += [f'<g data-step="{i}">{g}</g>' for i, g in enumerate(steps, 1)]
    # callout
    o.append(f'<text x="688" y="300" fill="{p["muted"]}" font-size="14" font-style="italic" font-family="{SERIF}" text-anchor="end">Chest or main inventory only;</text>')
    o.append(f'<text x="688" y="318" fill="{p["muted"]}" font-size="14" font-style="italic" font-family="{SERIF}" text-anchor="end">the hotbar is never touched.</text>')
    # actors
    o.append(node(p, 48, 72, 176, 56, "PLAYER", "You", ["mouse or keyboard"], "input"))
    o.append(node(p, 336, 72, 176, 56, "CLIENT", "Your game", ["buttons · R key"], "backend"))
    o.append(node(p, 624, 72, 176, 56, "SERVER", "Server", ["built-in in single-player"], "focal"))
    o.append(legend(p, pre, 540, [(40, "focal", "Does the sorting"), (176, "bar", "Busy"), (264, "link", "Network packet"),
                                  (408, "return", "Reply"), (512, "accent", "Result you see")]))
    o.append("</svg>")
    return "".join(o)

def flow(p, pre):
    o = [svg_open(pre, "0 0 960 228", FLOW_TITLE,
         "Flow: the section's slots are merged into full stacks, ordered by group then item id then stack size, and padded with empty slots back to the original size."),
         defs(p, pre), f'<rect width="960" height="228" fill="{p["paper"]}"/>']
    xs = [40, 272, 504, 736]
    for a in xs[:-1]:
        o.append(f'<line x1="{a+184}" y1="84" x2="{a+232}" y2="84" stroke="{p["muted"]}" stroke-width="1.2" marker-end="url(#{pre}-arrow)"/>')
    steps = [("01", "Section slots", ["chest or 27 main slots", "hotbar left out"], "input"),
             ("02", "Merge stacks", ["same item + components", "up to max stack size"], "backend"),
             ("03", "Order", ["blocks · tools · food · other", "item id, bigger stacks first"], "focal"),
             ("04", "Pad with empty", ["back to the original size", "then written to the slots"], "backend")]
    for x, (tag, name, subs, kind) in zip(xs, steps):
        o.append(node(p, x, 40, 184, 88, tag, name, subs, kind))
    o.append(legend(p, pre, 168, [(40, "input", "Input"), (152, "backend", "Step"), (256, "focal", "Grouping rule")]))
    o.append("</svg>")
    return "".join(o)

def page(p, slug, title, eyebrow, svg, vbw):
    return f"""<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>{title}</title>
  <link href="https://fonts.googleapis.com/css2?family=Instrument+Serif:ital@0;1&family=Geist:wght@400;500;600&family=Geist+Mono:wght@400;500;600&display=swap" rel="stylesheet">
  <style>
    *, *::before, *::after {{ box-sizing: border-box; margin: 0; padding: 0; }}
    body {{ font-family: {SANS}; background: {p["paper"]}; color: {p["ink"]}; padding: 3rem 2rem; }}
    .frame {{ max-width: 1040px; margin: 0 auto; }}
    .eyebrow {{ font-family: {MONO}; font-size: 0.66rem; font-weight: 500; letter-spacing: 0.18em; text-transform: uppercase; color: {p["muted"]}; margin-bottom: 0.5rem; }}
    h1 {{ font-family: {SERIF}; font-size: 1.75rem; font-weight: 400; letter-spacing: -0.02em; margin-bottom: 1.5rem; }}
    .diagram-container {{ width: 100%; overflow-x: auto; }}
    svg {{ width: 100%; min-width: {vbw}px; display: block; }}
    @media print {{
      .diagram-container {{ overflow-x: visible; }}
      svg {{ min-width: 0; }}
    }}
  </style>
</head>
<body>
  <div class="frame">
    <p class="eyebrow">{eyebrow}</p>
    <h1>{title}</h1>
    <div class="diagram-container">
{svg}
    </div>
  </div>
</body>
</html>
"""

def lum(h):
    h = h.lstrip("#"); c = [int(h[i:i+2], 16) / 255 for i in (0, 2, 4)]
    c = [x / 12.92 if x <= 0.04045 else ((x + 0.055) / 1.055) ** 2.4 for x in c]
    return 0.2126 * c[0] + 0.7152 * c[1] + 0.0722 * c[2]
def ratio(a, b):
    la, lb = sorted([lum(a), lum(b)], reverse=True); return (la + 0.05) / (lb + 0.05)

if __name__ == "__main__":
    out = pathlib.Path(sys.argv[1]); out.mkdir(parents=True, exist_ok=True)
    names = sys.argv[2:] or list(PALETTES)
    for name in names:
        p = PALETTES[name]
        bad = [f"{k} {ratio(p[k], p['paper']):.2f}" for k in ("ink", "muted", "soft", "accent", "link") if ratio(p[k], p["paper"]) < 4.5]
        print(name, "contrast fails:" if bad else "contrast ok", *bad)
        for kind, fn, title, vbw in (("sequence", sequence, SEQ_TITLE, 960), ("flow", flow, FLOW_TITLE, 960)):
            slug = f"{kind}-{name}"
            (out / f"{slug}.html").write_text(page(p, slug, title, f"Inventory Sort · {kind}", fn(p, slug), vbw))
