"""Generate the auto-refill README diagrams (sequence + pick order), light and dark.

Shares palette and drawing helpers with inventory-sort/docs/diagrams/gen.py.
Edit labels here when the refill logic changes, then:
  python3 gen.py .                         # writes the HTML sources
  then export each HTML to PNG/SVG (diagram-design export).
"""
import sys, pathlib

sys.dont_write_bytecode = True  # keep inventory-sort/docs/diagrams free of __pycache__
sys.path.insert(0, str(pathlib.Path(__file__).resolve().parents[3] / "inventory-sort" / "docs" / "diagrams"))
from gen import PALETTES, MONO, SERIF, w4, mono_w, defs, label, node, legend, svg_open, page, ratio  # noqa: E402

SEQ_TITLE = "How an empty hand gets refilled"
FLOW_TITLE = "What replaces the item that ran out"

def sequence(p, pre):
    X = [136, 424, 712]
    o = [svg_open(pre, "0 0 960 600", SEQ_TITLE,
         "Sequence diagram: the player uses up or breaks the item in hand, the game tells the server, "
         "and at the end of the tick the server checks the slot is empty and the item's used or broken stat went up, "
         "picks a replacement, moves it into the slot, and the refilled hand returns to the player."),
         defs(p, pre), f'<rect width="960" height="600" fill="{p["paper"]}"/>']
    for cx in X:
        o.append(f'<line x1="{cx}" y1="128" x2="{cx}" y2="516" stroke="rgba({p["rgb"]},0.22)" stroke-width="1" stroke-dasharray="3,3"/>')
    bar = f'fill="rgba({p["rgb"]},0.06)" stroke="{p["muted"]}" stroke-width="0.8"'
    o.append(f'<rect x="420" y="176" width="8" height="304" {bar}/>')
    o.append(f'<rect x="708" y="224" width="8" height="208" {bar}/>')
    # messages
    o.append(f'<line x1="136" y1="176" x2="420" y2="176" stroke="{p["muted"]}" stroke-width="1.2" marker-end="url(#{pre}-arrow)"/>')
    o.append(f'<line x1="428" y1="224" x2="708" y2="224" stroke="{p["link"]}" stroke-width="1.2" marker-end="url(#{pre}-arrow-link)"/>')
    loops = [(264, "SLOT EMPTY?"), (320, "STAT WENT UP?"), (376, "PICK + MOVE")]
    for y, _ in loops:
        o.append(f'<path d="M 716 {y} L 752 {y} L 752 {y+24} L 716 {y+24}" fill="none" stroke="{p["muted"]}" stroke-width="1.2" marker-end="url(#{pre}-arrow)"/>')
    o.append(f'<line x1="708" y1="432" x2="428" y2="432" stroke="{p["muted"]}" stroke-width="1.2" stroke-dasharray="5,4" marker-end="url(#{pre}-arrow)"/>')
    o.append(f'<line x1="420" y1="480" x2="136" y2="480" stroke="{p["accent"]}" stroke-width="1.4" marker-end="url(#{pre}-arrow-accent)"/>')
    # labels
    o.append(label(p, 278, 176, "PLACE·EAT·MINE", p["muted"]))
    o.append(label(p, 568, 224, "PLAYER ACTION", p["link"]))
    for y, t in loops:
        w = w4(mono_w(t) + 12)
        o.append(f'<rect x="760" y="{y+6}" width="{w}" height="12" rx="2" fill="{p["paper"]}"/>'
                 f'<text x="764" y="{y+15}" fill="{p["muted"]}" font-size="8" font-family="{MONO}" letter-spacing="0.08em">{t}</text>')
    o.append(label(p, 568, 432, "UPDATED SLOT", p["muted"]))
    o.append(label(p, 278, 480, "HAND REFILLED", p["accent"]))
    # callout
    o.append(f'<text x="688" y="300" fill="{p["muted"]}" font-size="14" font-style="italic" font-family="{SERIF}" text-anchor="end">Dropping (Q) or moving an item</text>')
    o.append(f'<text x="688" y="318" fill="{p["muted"]}" font-size="14" font-style="italic" font-family="{SERIF}" text-anchor="end">never bumps the stat, so no refill.</text>')
    # actors
    o.append(node(p, 48, 72, 176, 56, "PLAYER", "You", ["last torch · last bread"], "input"))
    o.append(node(p, 336, 72, 176, 56, "CLIENT", "Your game", ["no mod needed"], "backend"))
    o.append(node(p, 624, 72, 176, 56, "SERVER", "Server", ["checks at end of tick"], "focal"))
    o.append(legend(p, pre, 540, [(40, "focal", "Does the refill"), (176, "bar", "Busy"), (264, "link", "Network packet"),
                                  (408, "return", "Reply"), (512, "accent", "Result you see")]))
    o.append("</svg>")
    return "".join(o)

def flow(p, pre):
    o = [svg_open(pre, "0 0 960 468", FLOW_TITLE,
         "Pick order: a broken tiered tool is replaced by the same tier, else the closest lower tier, else the closest higher tier; "
         "food by the same food (smallest stack), else the smallest stack of safe food, ties to the least filling; anything else by the same item. Anvil names are ignored; "
         "if nothing matches the slot stays empty."),
         defs(p, pre), f'<rect width="960" height="468" fill="{p["paper"]}"/>']
    xs = [40, 272, 504, 736]
    rows = [
        (40, ("BROKE", "Tiered tool", ["pickaxe · axe · shovel", "hoe · sword · spear"], "input"),
             [("01", "Same tier", ["stone breaks,", "stone steps in"], "backend"),
              ("02", "Closest lower tier", ["iron breaks,", "stone before wood"], "focal"),
              ("03", "Closest higher tier", ["only if none lower,", "diamond before netherite"], "backend")]),
        (160, ("RAN OUT", "Food", ["last one eaten", "main hand or offhand"], "input"),
             [("01", "Same food", ["bread for bread", "smallest stack first"], "backend"),
              ("02", "Smallest food stack", ["ties: least filling", "skips harmful food"], "focal")]),
        (280, ("RAN OUT", "Anything else", ["torches · blocks · arrows", "shears · bow · rod"], "input"),
             [("01", "Same item", ["same potion, same planks", "anvil name ignored"], "backend")]),
    ]
    for y, _, steps in rows:  # arrows first so they sit behind the boxes
        cy = y + 44
        for i in range(len(steps)):
            a = xs[i]
            o.append(f'<line x1="{a+184}" y1="{cy}" x2="{a+232}" y2="{cy}" stroke="{p["muted"]}" stroke-width="1.2" marker-end="url(#{pre}-arrow)"/>')
            if i:
                o.append(label(p, a + 208, cy, "NONE", p["muted"]))
    for y, first, steps in rows:
        o.append(node(p, xs[0], y, 184, 88, *first))
        for x, (tag, name, subs, kind) in zip(xs[1:], steps):
            o.append(node(p, x, y, 184, 88, tag, name, subs, kind))
    o.append(f'<text x="508" y="320" fill="{p["muted"]}" font-size="14" font-style="italic" font-family="{SERIF}">Nothing matches? The slot stays empty.</text>')
    o.append(f'<text x="508" y="338" fill="{p["muted"]}" font-size="14" font-style="italic" font-family="{SERIF}">Only the main inventory is searched, never the hotbar.</text>')
    o.append(legend(p, pre, 408, [(40, "input", "What ran out"), (168, "backend", "Try in order"), (296, "focal", "Fallback rule"),
                                  (424, "arrow", "None found: try next")]))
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
            (out / f"{slug}.html").write_text(page(p, slug, title, f"Auto Refill · {kind}", fn(p, slug), vbw))
