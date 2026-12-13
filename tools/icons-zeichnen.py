# Zeichnet das Menue-Icon des Steuer-Plugins in den vier Groessen (16, 24, 32, 48 px).
# Aufruf: python3 tools/icons-zeichnen.py plugin/resources/img [Vorschau.png]
# Benoetigt cairocffi (pip install cairocffi). Das Ergebnis liegt im Repository, der Build braucht das Skript nicht.
import cairocffi as cairo, math, sys, os

def new(size):
    s = cairo.ImageSurface(cairo.FORMAT_ARGB32, size, size)
    c = cairo.Context(s)
    c.scale(size/48.0, size/48.0)   # Zeichnen in einem 48er Raster
    c.set_antialias(cairo.ANTIALIAS_BEST)
    return s, c

def rgb(c, h, a=1.0):
    h = h.lstrip('#'); c.set_source_rgba(int(h[0:2],16)/255, int(h[2:4],16)/255, int(h[4:6],16)/255, a)

def rrect(c, x, y, w, h, r):
    c.new_sub_path()
    c.arc(x+w-r, y+r, r, -math.pi/2, 0); c.arc(x+w-r, y+h-r, r, 0, math.pi/2)
    c.arc(x+r, y+h-r, r, math.pi/2, math.pi); c.arc(x+r, y+r, r, math.pi, 1.5*math.pi); c.close_path()

def steuer(size):
    s, c = new(size)
    # Beleg mit Zeilen und einem Prozentzeichen
    rrect(c, 8, 3, 32, 42, 3.5); rgb(c, '#ffffff'); c.fill_preserve()
    rgb(c, '#6b7280'); c.set_line_width(2.2); c.stroke()
    rgb(c, '#257de0'); c.set_line_width(3); c.set_line_cap(cairo.LINE_CAP_ROUND)
    for y, x1 in ((12, 33), (19, 33), (26, 25)):
        c.move_to(14, y); c.line_to(x1, y); c.stroke()
    rgb(c, '#f47230')
    c.set_line_width(3)
    c.move_to(33, 29); c.line_to(18, 41); c.stroke()
    for cx, cy in ((19, 31.5), (32, 39.5)):
        c.new_path(); c.arc(cx, cy, 3.4, 0, 2*math.pi); c.set_line_width(2.4); c.stroke()
    return s

def save(fn, name, base):
    for sub, size in (('', 16), ('150', 24), ('200', 32), ('300', 48)):
        d = os.path.join(base, sub) if sub else base
        os.makedirs(d, exist_ok=True)
        fn(size).write_to_png(os.path.join(d, name))

if __name__ == '__main__':
    save(steuer, 'hibiscus-steuer.png', sys.argv[1])
    if len(sys.argv) > 2:
        steuer(192).write_to_png(sys.argv[2])
