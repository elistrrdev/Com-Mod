package dev.elistrr.com.render;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.AffineTransform;
import java.awt.geom.Arc2D;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;

final class ModuleIcons {
    private static final int SIZE = 96;

    private final BufferedImage image = new BufferedImage(SIZE, SIZE, BufferedImage.TYPE_INT_ARGB);
    private final Graphics2D g = image.createGraphics();

    private ModuleIcons() {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.setColor(Color.WHITE);
        stroke(5.5f);
    }

    static BufferedImage paint(String moduleId) {
        ModuleIcons icon = new ModuleIcons();
        if ("1_7_visuals".equals(moduleId)) {
            icon.oldSword();
        } else if ("combo_counter".equals(moduleId)) {
            icon.combo();
        } else if ("time_changer".equals(moduleId)) {
            icon.sunAndMoon();
        } else if ("saturation".equals(moduleId)) {
            icon.drumstick();
        } else if ("tnt_countdown".equals(moduleId)) {
            icon.tnt();
        } else if ("hurt_cam".equals(moduleId)) {
            icon.tiltedCamera();
        } else if ("boss_bar".equals(moduleId)) {
            icon.skullAndBar();
        } else if ("action_bar".equals(moduleId)) {
            icon.lineAndHotbar();
        } else if ("titles".equals(moduleId)) {
            icon.titleOnScreen();
        } else if ("nametags".equals(moduleId)) {
            icon.taggedPlayer();
        } else if ("hit_color".equals(moduleId)) {
            icon.colorDrop();
        } else if ("block_outline".equals(moduleId)) {
            icon.outlinedBlock();
        }
        icon.g.dispose();
        return icon.image;
    }

    private void stroke(float width) {
        g.setStroke(new BasicStroke(width, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
    }

    private void line(double x1, double y1, double x2, double y2) {
        g.draw(new Line2D.Double(x1, y1, x2, y2));
    }

    private void cut(Shape shape) {
        g.setComposite(AlphaComposite.Clear);
        g.fill(shape);
        g.setComposite(AlphaComposite.SrcOver);
    }

    private static Shape circle(double x, double y, double r) {
        return new Ellipse2D.Double(x - r, y - r, r * 2.0, r * 2.0);
    }

    private static Shape box(double x, double y, double w, double h, double r) {
        return new RoundRectangle2D.Double(x, y, w, h, r * 2.0, r * 2.0);
    }

    private static Path2D path(double... points) {
        Path2D.Double p = new Path2D.Double();
        p.moveTo(points[0], points[1]);
        for (int i = 2; i < points.length; i += 2) {
            p.lineTo(points[i], points[i + 1]);
        }
        return p;
    }

    private static Path2D closed(double... points) {
        Path2D p = path(points);
        p.closePath();
        return p;
    }

    private void sword(double x, double y, double size, double degrees) {
        AffineTransform before = g.getTransform();
        g.translate(x, y);
        g.rotate(Math.toRadians(degrees));
        g.scale(size, size);
        g.fill(closed(0.0, -44.0, 7.5, -34.0, 7.5, 13.0, -7.5, 13.0, -7.5, -34.0));
        g.fill(box(-17.0, 16.5, 34.0, 8.0, 3.0));
        g.fill(box(-4.5, 24.0, 9.0, 18.0, 3.5));
        g.setTransform(before);
    }

    private void oldSword() {
        stroke(6.5f);
        g.draw(new Arc2D.Double(12.0, 12.0, 72.0, 72.0, 180.0, 318.0, Arc2D.OPEN));
        g.draw(path(21.2, 23.9, 12.0, 33.0));
        g.draw(path(12.0, 13.0, 12.0, 33.0, 32.0, 33.0));
        sword(50.0, 49.0, 0.66, 45.0);
    }

    private void combo() {
        sword(38.0, 40.0, 0.86, 45.0);
        stroke(6.5f);
        line(52.0, 62.0, 64.0, 80.0);
        line(64.0, 62.0, 52.0, 80.0);
        Path2D.Double three = new Path2D.Double();
        three.moveTo(73.0, 58.0);
        three.lineTo(86.0, 58.0);
        three.lineTo(79.0, 67.0);
        three.curveTo(90.0, 67.0, 90.0, 81.0, 79.0, 81.0);
        three.curveTo(76.0, 81.0, 74.0, 80.0, 72.5, 78.5);
        g.draw(three);
    }

    private void sunAndMoon() {
        Area sun = new Area(circle(46.0, 48.0, 19.0));
        sun.intersect(new Area(new Rectangle2D.Double(0.0, 0.0, 44.0, SIZE)));
        g.fill(sun);
        stroke(6.0f);
        for (int degrees = 112; degrees <= 248; degrees += 34) {
            double a = Math.toRadians(degrees);
            line(46.0 + Math.cos(a) * 28.0, 48.0 + Math.sin(a) * 28.0, 46.0 + Math.cos(a) * 37.0, 48.0 + Math.sin(a) * 37.0);
        }
        Area moon = new Area(circle(52.0, 48.0, 32.0));
        moon.intersect(new Area(new Rectangle2D.Double(52.0, 0.0, SIZE, SIZE)));
        moon.subtract(new Area(circle(47.0, 42.0, 24.0)));
        g.fill(moon);
    }

    private void drumstick() {
        AffineTransform before = g.getTransform();
        g.rotate(Math.toRadians(45.0), 48.0, 48.0);
        Path2D.Double meat = new Path2D.Double();
        meat.moveTo(43.0, 62.0);
        meat.curveTo(38.0, 48.0, 23.0, 44.0, 23.0, 25.0);
        meat.curveTo(23.0, 8.0, 34.0, -1.0, 48.0, -1.0);
        meat.curveTo(62.0, -1.0, 73.0, 8.0, 73.0, 25.0);
        meat.curveTo(73.0, 44.0, 58.0, 48.0, 53.0, 62.0);
        meat.closePath();
        g.fill(meat);
        g.fill(box(43.5, 58.0, 9.0, 27.0, 2.0));
        g.fill(circle(41.5, 88.0, 8.0));
        g.fill(circle(54.5, 88.0, 8.0));
        g.setComposite(AlphaComposite.Clear);
        stroke(5.5f);
        g.draw(new Arc2D.Double(32.5, 8.5, 32.0, 32.0, 100.0, 75.0, Arc2D.OPEN));
        g.setTransform(before);
        g.setComposite(AlphaComposite.SrcOver);
    }

    private void tnt() {
        g.fill(box(15.0, 33.0, 66.0, 15.0, 4.0));
        g.fill(box(15.0, 71.0, 66.0, 15.0, 4.0));
        stroke(5.0f);
        for (double x : new double[]{17.5, 40.5}) {
            double left = x + (x > 20.0 ? 24.0 : 0.0);
            line(left, 53.5, left + 14.0, 53.5);
            line(left + 7.0, 53.5, left + 7.0, 65.5);
        }
        g.draw(path(41.5, 65.5, 41.5, 53.5, 54.0, 65.5, 54.0, 53.5));
        Path2D.Double fuse = new Path2D.Double();
        fuse.moveTo(48.0, 32.0);
        fuse.curveTo(48.0, 22.0, 52.0, 18.0, 62.0, 18.0);
        g.draw(fuse);
        stroke(4.5f);
        line(71.0, 18.0, 78.0, 18.0);
        line(68.0, 11.0, 72.0, 6.0);
        line(68.0, 25.0, 72.0, 29.0);
    }

    private void tiltedCamera() {
        AffineTransform before = g.getTransform();
        g.rotate(Math.toRadians(-16.0), 48.0, 48.0);
        g.fill(closed(33.0, 32.0, 38.0, 21.0, 58.0, 21.0, 63.0, 32.0));
        g.fill(box(16.0, 29.0, 64.0, 44.0, 8.0));
        cut(circle(48.0, 51.0, 16.0));
        g.fill(circle(48.0, 51.0, 9.5));
        g.setTransform(before);
        stroke(5.0f);
        g.draw(new Arc2D.Double(4.0, 4.0, 88.0, 88.0, 22.0, 24.0, Arc2D.OPEN));
        g.draw(new Arc2D.Double(4.0, 4.0, 88.0, 88.0, 202.0, 24.0, Arc2D.OPEN));
    }

    private void skullAndBar() {
        g.fill(box(27.0, 8.0, 42.0, 34.0, 11.0));
        g.fill(box(35.0, 34.0, 26.0, 18.0, 4.0));
        cut(box(34.0, 23.0, 10.5, 11.0, 3.0));
        cut(box(51.5, 23.0, 10.5, 11.0, 3.0));
        cut(new Rectangle2D.Double(42.0, 45.0, 3.5, 8.0));
        cut(new Rectangle2D.Double(50.5, 45.0, 3.5, 8.0));
        stroke(5.5f);
        g.draw(box(9.0, 65.0, 78.0, 19.0, 6.0));
        g.fill(box(15.5, 71.5, 44.0, 6.0, 2.0));
    }

    private void lineAndHotbar() {
        g.fill(box(24.0, 24.0, 48.0, 10.0, 5.0));
        stroke(5.0f);
        g.draw(box(8.0, 50.0, 80.0, 26.0, 4.0));
        line(34.7, 50.0, 34.7, 76.0);
        line(61.3, 50.0, 61.3, 76.0);
        g.fill(box(41.5, 56.5, 13.0, 13.0, 2.0));
    }

    private void titleOnScreen() {
        g.draw(box(9.0, 17.0, 78.0, 62.0, 9.0));
        g.fill(box(24.0, 36.0, 48.0, 13.0, 4.0));
        g.fill(box(34.0, 57.0, 28.0, 7.0, 3.0));
    }

    private void taggedPlayer() {
        g.fill(box(14.0, 9.0, 68.0, 21.0, 6.0));
        cut(box(25.0, 16.5, 46.0, 6.0, 3.0));
        g.fill(circle(48.0, 49.0, 12.5));
        Path2D.Double body = new Path2D.Double();
        body.moveTo(23.0, 88.0);
        body.curveTo(23.0, 60.0, 73.0, 60.0, 73.0, 88.0);
        body.closePath();
        g.fill(body);
    }

    private void colorDrop() {
        Path2D.Double drop = new Path2D.Double();
        drop.moveTo(42.0, 14.0);
        drop.curveTo(48.0, 28.0, 67.0, 42.0, 67.0, 60.0);
        drop.curveTo(67.0, 75.0, 56.0, 85.0, 42.0, 85.0);
        drop.curveTo(28.0, 85.0, 17.0, 75.0, 17.0, 60.0);
        drop.curveTo(17.0, 42.0, 36.0, 28.0, 42.0, 14.0);
        drop.closePath();
        g.fill(drop);
        g.setComposite(AlphaComposite.Clear);
        g.draw(new Arc2D.Double(28.0, 46.0, 28.0, 28.0, 185.0, 75.0, Arc2D.OPEN));
        g.setComposite(AlphaComposite.SrcOver);
        stroke(6.0f);
        line(62.0, 26.0, 68.0, 13.0);
        line(71.0, 34.0, 83.0, 26.0);
        line(76.0, 46.0, 88.0, 46.0);
    }

    private void outlinedBlock() {
        g.setColor(new Color(255, 255, 255, 95));
        g.fill(closed(48.0, 10.0, 82.0, 29.0, 48.0, 48.0, 14.0, 29.0));
        g.setColor(Color.WHITE);
        stroke(6.5f);
        g.draw(closed(48.0, 10.0, 82.0, 29.0, 82.0, 67.0, 48.0, 86.0, 14.0, 67.0, 14.0, 29.0));
        g.draw(path(14.0, 29.0, 48.0, 48.0, 82.0, 29.0));
        line(48.0, 48.0, 48.0, 86.0);
    }
}