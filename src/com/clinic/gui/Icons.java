package com.clinic.gui;

import java.awt.*;
import java.awt.geom.*;
import javax.swing.Icon;

/** Flat line icons drawn on a 24x24 grid. They take the component's foreground colour. */
final class Icons implements Icon {
    private final String name;
    private final int size;

    private Icons(String name, int size) {
        this.name = name;
        this.size = size;
    }

    static Icon of(String name, int size) {
        return new Icons(name, size);
    }

    @Override public int getIconWidth() { return size; }
    @Override public int getIconHeight() { return size; }

    @Override
    public void paintIcon(Component c, Graphics graphics, int x, int y) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.translate(x, y);
        g.scale(size / 24.0, size / 24.0);
        g.setColor(c.getForeground());
        g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        switch (name) {
            case "hospital":
                box(g, 3, 3, 18, 18); line(g, 12, 7, 12, 17); line(g, 7, 12, 17, 12); break;
            case "dashboard":
                box(g, 3, 3, 7, 7); box(g, 14, 3, 7, 7); box(g, 3, 14, 7, 7); box(g, 14, 14, 7, 7); break;
            case "patients":
                circle(g, 9, 8, 4); g.draw(new Arc2D.Double(2, 14, 14, 14, 0, 180, Arc2D.OPEN));
                g.draw(new Arc2D.Double(12, 4, 8, 8, -90, 180, Arc2D.OPEN));
                g.draw(new Arc2D.Double(10, 14, 12, 14, 0, 70, Arc2D.OPEN)); break;
            case "doctor": // stethoscope
                path(g, 5, 3, 5, 9); path(g, 15, 3, 15, 9);
                g.draw(new Arc2D.Double(5, 4, 10, 10, 180, 180, Arc2D.OPEN));
                g.draw(new Path2D.Double(new CubicCurve2D.Double(10, 14, 10, 23, 19, 23, 19, 14)));
                circle(g, 19, 11.5, 2.5); break;
            case "calendar":
                box(g, 3, 5, 18, 16); line(g, 3, 10, 21, 10); line(g, 8, 3, 8, 7); line(g, 16, 3, 16, 7); break;
            case "card":
                box(g, 2, 5, 20, 14); line(g, 2, 10, 22, 10); line(g, 6, 15, 10, 15); break;
            case "money": // banknote
                box(g, 2, 6, 20, 12); circle(g, 12, 12, 3); line(g, 6, 12, 6, 12); line(g, 18, 12, 18, 12); break;
            case "logout":
                path(g, 10, 3, 4, 3, 4, 21, 10, 21); line(g, 10, 12, 21, 12); path(g, 17, 8, 21, 12, 17, 16); break;
            case "clock":
                circle(g, 12, 12, 9); path(g, 12, 7, 12, 12, 16, 14); break;
            case "edit":
                path(g, 4, 20, 5, 15, 16, 4, 20, 8, 9, 19, 4, 20); line(g, 14, 6, 18, 10); break;
            case "refresh":
                g.draw(new Arc2D.Double(4, 4, 16, 16, 40, 290, Arc2D.OPEN)); path(g, 19, 3, 19, 8, 14, 8); break;
            case "add":
                line(g, 12, 5, 12, 19); line(g, 5, 12, 19, 12); break;
            case "close":
                line(g, 6, 6, 18, 18); line(g, 18, 6, 6, 18); break;
            case "check":
                path(g, 4, 12, 10, 18, 20, 6); break;
            case "save":
                path(g, 4, 4, 16, 4, 20, 8, 20, 20, 4, 20, 4, 4); path(g, 8, 4, 8, 9, 15, 9, 15, 4);
                path(g, 7, 20, 7, 13, 17, 13, 17, 20); break;
            case "clipboard":
                path(g, 8, 4, 5, 4, 5, 21, 19, 21, 19, 4, 16, 4); box(g, 8, 2, 8, 4);
                line(g, 9, 11, 15, 11); line(g, 9, 15, 15, 15); break;
            case "points": // diamond
                path(g, 6, 4, 18, 4, 22, 9, 12, 21, 2, 9, 6, 4); line(g, 2, 9, 22, 9); break;
            default:
                throw new IllegalArgumentException("Unknown icon: " + name);
        }
        g.dispose();
    }

    private static void line(Graphics2D g, double x1, double y1, double x2, double y2) {
        g.draw(new Line2D.Double(x1, y1, x2, y2));
    }

    private static void box(Graphics2D g, double x, double y, double w, double h) {
        g.draw(new RoundRectangle2D.Double(x, y, w, h, 3, 3));
    }

    private static void circle(Graphics2D g, double cx, double cy, double r) {
        g.draw(new Ellipse2D.Double(cx - r, cy - r, 2 * r, 2 * r));
    }

    private static void path(Graphics2D g, double... p) {
        Path2D path = new Path2D.Double();
        path.moveTo(p[0], p[1]);
        for (int i = 2; i < p.length; i += 2) path.lineTo(p[i], p[i + 1]);
        g.draw(path);
    }
}
