"""Generate the tree-felling README diagrams (sequence + felling decision), light and dark.

Shares palette and drawing helpers with inventory-sort/docs/diagrams/gen.py.
Edit labels here when the felling logic changes, then:
  python3 gen.py .                         # writes the HTML sources
  then export each HTML to PNG/SVG (diagram-design export).
"""
import sys, pathlib

sys.dont_write_bytecode = True  # keep inventory-sort/docs/diagrams free of __pycache__
sys.path.insert(0, str(pathlib.Path(__file__).resolve().parents[3] / "inventory-sort" / "docs" / "diagrams"))
from gen import PALETTES, MONO, SERIF, w4, mono_w, defs, label, node, legend, svg_open, page, ratio  # noqa: E402

SEQ_TITLE = "How a tap-armed log brings the tree down"
FLOW_TITLE = "When breaking a log fells the whole tree"

def sequence(p, pre):
    o = [svg_open(pre, "0 0 960 648", SEQ_TITLE,
         "Sequence diagram: you tap sneak five times, your game sends the sneak key to the server, the server counts the taps "
         "and sends the ring state back so your game draws the ring; then you break a log, the server finds the tree and "
         "breaks each log, and the tree falls while the ring clears."),
         defs(p, pre), f'<rect width="960" height="648" fill="{p["paper"]}"/>']
    for cx in (136, 424, 712):
        o.append(f'<line x1="{cx}" y1="128" x2="{cx}" y2="568" stroke="rgba({p["rgb"]},0.22)" stroke-width="1" stroke-dasharray="3,3"/>')
    bar = f'fill="rgba({p["rgb"]},0.06)" stroke="{p["muted"]}" stroke-width="0.8"'
    o.append(f'<rect x="420" y="176" width="8" height="376" {bar}/>')
    o.append(f'<rect x="708" y="208" width="8" height="312" {bar}/>')
    line = lambda x1, y, x2, c, mk, extra="": o.append(
        f'<line x1="{x1}" y1="{y}" x2="{x2}" y2="{y}" stroke="{c}" stroke-width="1.2"{extra} marker-end="url(#{pre}-{mk})"/>')
    # arming
    line(136, 176, 420, p["muted"], "arrow")
    line(428, 208, 708, p["link"], "arrow-link")
    line(708, 288, 428, p["link"], "arrow-link")
    line(420, 320, 136, p["muted"], "arrow")
    # felling
    line(136, 368, 420, p["muted"], "arrow")
    line(428, 400, 708, p["link"], "arrow-link")
    line(708, 520, 428, p["muted"], "arrow", ' stroke-dasharray="5,4"')
    o.append(f'<line x1="420" y1="552" x2="136" y2="552" stroke="{p["accent"]}" stroke-width="1.4" marker-end="url(#{pre}-arrow-accent)"/>')
    loops = [(232, "COUNT TAPS"), (424, "FIND TREE"), (464, "BREAK EACH LOG")]
    for y, _ in loops:
        o.append(f'<path d="M 716 {y} L 752 {y} L 752 {y+24} L 716 {y+24}" fill="none" stroke="{p["muted"]}" stroke-width="1.2" marker-end="url(#{pre}-arrow)"/>')
    # labels
    o.append(label(p, 278, 176, "SNEAK ×5", p["muted"]))
    o.append(label(p, 568, 208, "SNEAK KEY", p["link"]))
    o.append(label(p, 568, 288, "RING STATE", p["link"]))
    o.append(label(p, 278, 320, "RING FILLS", p["muted"]))
    o.append(label(p, 278, 368, "BREAK A LOG", p["muted"]))
    o.append(label(p, 568, 400, "BLOCK BROKEN", p["link"]))
    o.append(label(p, 568, 520, "RING OFF", p["muted"]))
    o.append(label(p, 278, 552, "TREE FALLS", p["accent"]))
    for y, t in loops:
        w = w4(mono_w(t) + 12)
        o.append(f'<rect x="760" y="{y+6}" width="{w}" height="12" rx="2" fill="{p["paper"]}"/>'
                 f'<text x="764" y="{y+15}" fill="{p["muted"]}" font-size="8" font-family="{MONO}" letter-spacing="0.08em">{t}</text>')
    # callout
    o.append(f'<text x="688" y="446" fill="{p["muted"]}" font-size="14" font-style="italic" font-family="{SERIF}" text-anchor="end">Logs must touch natural leaves.</text>')
    o.append(f'<text x="688" y="464" fill="{p["muted"]}" font-size="14" font-style="italic" font-family="{SERIF}" text-anchor="end">Stops before the axe breaks.</text>')
    # actors
    o.append(node(p, 48, 72, 176, 56, "PLAYER", "You", ["axe in hand"], "input"))
    o.append(node(p, 336, 72, 176, 56, "CLIENT", "Your game", ["draws the ring"], "backend"))
    o.append(node(p, 624, 72, 176, 56, "SERVER", "Server", ["counts taps · fells"], "focal"))
    o.append(legend(p, pre, 588, [(40, "focal", "Does the felling"), (176, "bar", "Busy"), (264, "link", "Network packet"),
                                  (408, "return", "Reply"), (512, "accent", "Result you see")]))
    o.append("</svg>")
    return "".join(o)

def flow(p, pre):
    o = [svg_open(pre, "0 0 960 420", FLOW_TITLE,
         "Felling decision: when you break a log, the whole tree falls only if the ring is armed, an axe is in your main hand, "
         "and the logs look like a tree (natural leaves touch them and there are 256 or fewer); otherwise one log breaks as in "
         "vanilla and the ring stays armed. The axe pays one durability per log and felling stops at one durability left."),
         defs(p, pre), f'<rect width="960" height="420" fill="{p["paper"]}"/>']
    xs, w, y1, y2, cy = [40, 224, 408, 592, 776], 144, 40, 200, 84
    # arrows first so they sit behind the boxes
    for i, a in enumerate(xs[:-1]):
        o.append(f'<line x1="{a+w}" y1="{cy}" x2="{a+w+40}" y2="{cy}" stroke="{p["muted"]}" stroke-width="1.2" marker-end="url(#{pre}-arrow)"/>')
        if i:
            o.append(label(p, a + w + 20, cy, "YES", p["muted"]))
    for a in xs[1:4]:
        x = a + w // 2
        o.append(f'<line x1="{x}" y1="{y1+88}" x2="{x}" y2="{y2}" stroke="{p["muted"]}" stroke-width="1.2" marker-end="url(#{pre}-arrow)"/>')
        o.append(f'<rect x="{x+8}" y="{y1+88+22}" width="20" height="12" rx="2" fill="{p["paper"]}"/>'
                 f'<text x="{x+10}" y="{y1+88+31}" fill="{p["muted"]}" font-size="8" font-family="{MONO}" letter-spacing="0.08em">NO</text>')
    fx = xs[4] + w // 2
    o.append(f'<line x1="{fx}" y1="{y1+88}" x2="{fx}" y2="{y2}" stroke="{p["accent"]}" stroke-width="1.4" marker-end="url(#{pre}-arrow-accent)"/>')
    # boxes
    o.append(node(p, xs[0], y1, w, 88, "YOU", "Break a log", ["any log or stem"], "input"))
    o.append(node(p, xs[1], y1, w, 88, "01", "Ring armed?", ["5 quick taps,", "under 30 s ago"], "backend"))
    o.append(node(p, xs[2], y1, w, 88, "02", "Axe in hand?", ["main hand", "any axe"], "backend"))
    o.append(node(p, xs[3], y1, w, 88, "03", "Looks like a tree?", ["natural leaves touch", "256 logs or fewer"], "backend"))
    o.append(node(p, xs[4], y1, w, 88, "FELL", "Whole tree falls", ["nearest log first", "ring clears"], "focal"))
    o.append(node(p, xs[1], y2, 512, 88, "OTHERWISE", "One log breaks, like vanilla", ["the ring stays armed"], "backend"))
    o.append(node(p, xs[4], y2, w, 88, "AXE", "1 durability a log", ["stops at 1 left;", "the top stays up"], "backend"))
    o.append(f'<text x="40" y="324" fill="{p["muted"]}" font-size="14" font-style="italic" font-family="{SERIF}">A tree is every log connected to the one you broke, diagonals included.</text>')
    o.append(f'<text x="40" y="342" fill="{p["muted"]}" font-size="14" font-style="italic" font-family="{SERIF}">Logs you placed that touch a tree fall with it.</text>')
    o.append(legend(p, pre, 360, [(40, "input", "What you do"), (168, "backend", "Check or outcome"), (320, "focal", "Whole tree falls"),
                                  (472, "arrow", "Next step")]))
    o.append("</svg>")
    return "".join(o)

if __name__ == "__main__":
    out = pathlib.Path(sys.argv[1]); out.mkdir(parents=True, exist_ok=True)
    names = sys.argv[2:] or list(PALETTES)
    for name in names:
        p = PALETTES[name]
        bad = [f"{k} {ratio(p[k], p['paper']):.2f}" for k in ("ink", "muted", "soft", "accent", "link") if ratio(p[k], p["paper"]) < 4.5]
        print(name, "contrast fails:" if bad else "contrast ok", *bad)
        for kind, fn, title, vbw in (("sequence", sequence, SEQ_TITLE, 960), ("flow", flow, FLOW_TITLE, 960)):
            slug = f"{kind}-{name}"
            (out / f"{slug}.html").write_text(page(p, slug, title, f"Tree Felling · {kind}", fn(p, slug), vbw))
