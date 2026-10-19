package traffic;

import javax.swing.Icon;
import java.awt.*;
import java.awt.geom.*;

/**
 * Pure Java2D vector icon renderer for Swing buttons, labels, and headers.
 * 100% immune to OS font missing glyph issues (eliminates tofu square boxes),
 * anti-aliased, and tailored to the #583714 (Espresso) and #FFEB97 (Gold) palette.
 */
public class UiIcon implements Icon {

    public enum Type {
        FLOW, PLAY, PAUSE, RESUME, RESET, SPEED,
        OVERRIDE, TRASH, ARROW_LEFT, ARROW_RIGHT, STOP, BOOST, CRASH, TARGET, CLOSE,
        JUNCTION, LANES, TRAFFIC, PEDESTRIAN, SIGNALS, CAMERA,
        CAR, TAXI, BUS, TRUCK, BIKE, CYCLE, POLICE, AMBULANCE, FIRE,
        WARNING, METRICS, CHECK, DOT, PLUS
    }

    private final Type type;
    private final int width;
    private final int height;
    private final Color color;
    private final Color secondaryColor;

    public UiIcon(Type type, int size, Color color) {
        this(type, size, size, color, null);
    }

    public UiIcon(Type type, int width, int height, Color color) {
        this(type, width, height, color, null);
    }

    public UiIcon(Type type, int width, int height, Color color, Color secondaryColor) {
        this.type = type;
        this.width = width;
        this.height = height;
        this.color = color;
        this.secondaryColor = secondaryColor;
    }

    public static UiIcon of(Type type, int size, Color color) {
        return new UiIcon(type, size, color);
    }

    public static UiIcon get(Type type, int size, Color color) {
        return new UiIcon(type, size, color);
    }

    public static UiIcon of(Type type, int size, Color color, Color secondary) {
        return new UiIcon(type, size, size, color, secondary);
    }

    public static UiIcon get(Type type, int size, Color color, Color secondary) {
        return new UiIcon(type, size, size, color, secondary);
    }

    @Override
    public int getIconWidth() {
        return width;
    }

    @Override
    public int getIconHeight() {
        return height;
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2.setColor(color);

        double w = width;
        double h = height;

        switch (type) {
            case PLAY: {
                // Right-pointing triangle
                Path2D p = new Path2D.Double();
                p.moveTo(x + w * 0.22, y + h * 0.16);
                p.lineTo(x + w * 0.84, y + h * 0.50);
                p.lineTo(x + w * 0.22, y + h * 0.84);
                p.closePath();
                g2.fill(p);
                break;
            }
            case PAUSE: {
                // Two vertical rounded bars
                double barW = w * 0.26;
                double barH = h * 0.70;
                double topY = y + h * 0.15;
                g2.fill(new RoundRectangle2D.Double(x + w * 0.16, topY, barW, barH, 2, 2));
                g2.fill(new RoundRectangle2D.Double(x + w * 0.58, topY, barW, barH, 2, 2));
                break;
            }
            case RESUME: {
                // Play triangle + vertical bar
                Path2D p = new Path2D.Double();
                p.moveTo(x + w * 0.14, y + h * 0.18);
                p.lineTo(x + w * 0.62, y + h * 0.50);
                p.lineTo(x + w * 0.14, y + h * 0.82);
                p.closePath();
                g2.fill(p);
                g2.fill(new RoundRectangle2D.Double(x + w * 0.72, y + h * 0.18, w * 0.16, h * 0.64, 2, 2));
                break;
            }
            case RESET: {
                // Circular arc with arrow
                g2.setStroke(new BasicStroke((float) (w * 0.16), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                Arc2D arc = new Arc2D.Double(x + w * 0.18, y + h * 0.18, w * 0.64, h * 0.64, 45, 270, Arc2D.OPEN);
                g2.draw(arc);
                // Arrowhead
                Path2D arrow = new Path2D.Double();
                double ax = x + w * 0.62;
                double ay = y + h * 0.14;
                arrow.moveTo(ax, ay);
                arrow.lineTo(ax + w * 0.22, ay + h * 0.08);
                arrow.lineTo(ax + w * 0.14, ay + h * 0.28);
                arrow.closePath();
                g2.fill(arrow);
                break;
            }
            case SPEED: {
                // Speedometer dial
                g2.setStroke(new BasicStroke((float) (w * 0.14), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(new Arc2D.Double(x + w * 0.14, y + h * 0.14, w * 0.72, h * 0.72, 190, 160, Arc2D.OPEN));
                // Needle
                g2.setStroke(new BasicStroke((float) (w * 0.12), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine((int) (x + w * 0.5), (int) (y + h * 0.62), (int) (x + w * 0.72), (int) (y + h * 0.32));
                g2.fillOval((int) (x + w * 0.42), (int) (y + h * 0.54), (int) (w * 0.16), (int) (h * 0.16));
                break;
            }
            case FLOW: {
                // Wave/flow tracks
                g2.setStroke(new BasicStroke((float) (w * 0.16), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine((int) (x + w * 0.16), (int) (y + h * 0.30), (int) (x + w * 0.84), (int) (y + h * 0.30));
                g2.drawLine((int) (x + w * 0.16), (int) (y + h * 0.52), (int) (x + w * 0.64), (int) (y + h * 0.52));
                g2.drawLine((int) (x + w * 0.16), (int) (y + h * 0.74), (int) (x + w * 0.84), (int) (y + h * 0.74));
                break;
            }
            case OVERRIDE: {
                // Gamepad controller / manual control D-pad
                g2.setStroke(new BasicStroke((float) (w * 0.12)));
                g2.drawRoundRect((int) (x + w * 0.14), (int) (y + h * 0.24), (int) (w * 0.72), (int) (h * 0.52), 6, 6);
                // Dpad cross
                double cx = x + w * 0.36;
                double cy = y + h * 0.50;
                g2.drawLine((int) (cx - w * 0.10), (int) cy, (int) (cx + w * 0.10), (int) cy);
                g2.drawLine((int) cx, (int) (cy - h * 0.10), (int) cx, (int) (cy + h * 0.10));
                // Buttons
                g2.fillOval((int) (x + w * 0.66), (int) (y + h * 0.44), (int) (w * 0.10), (int) (h * 0.10));
                break;
            }
            case TRASH: {
                // Trash can body & lid
                g2.setStroke(new BasicStroke((float) (w * 0.12), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                // Lid
                g2.drawLine((int) (x + w * 0.20), (int) (y + h * 0.28), (int) (x + w * 0.80), (int) (y + h * 0.28));
                g2.drawArc((int) (x + w * 0.38), (int) (y + h * 0.16), (int) (w * 0.24), (int) (h * 0.22), 0, 180);
                // Can
                Path2D can = new Path2D.Double();
                can.moveTo(x + w * 0.28, y + h * 0.32);
                can.lineTo(x + w * 0.32, y + h * 0.84);
                can.lineTo(x + w * 0.68, y + h * 0.84);
                can.lineTo(x + w * 0.72, y + h * 0.32);
                g2.draw(can);
                g2.drawLine((int) (x + w * 0.44), (int) (y + h * 0.42), (int) (x + w * 0.44), (int) (y + h * 0.74));
                g2.drawLine((int) (x + w * 0.56), (int) (y + h * 0.42), (int) (x + w * 0.56), (int) (y + h * 0.74));
                break;
            }
            case ARROW_LEFT: {
                Path2D p = new Path2D.Double();
                p.moveTo(x + w * 0.76, y + h * 0.20);
                p.lineTo(x + w * 0.24, y + h * 0.50);
                p.lineTo(x + w * 0.76, y + h * 0.80);
                p.closePath();
                g2.fill(p);
                break;
            }
            case ARROW_RIGHT: {
                Path2D p = new Path2D.Double();
                p.moveTo(x + w * 0.24, y + h * 0.20);
                p.lineTo(x + w * 0.76, y + h * 0.50);
                p.lineTo(x + w * 0.24, y + h * 0.80);
                p.closePath();
                g2.fill(p);
                break;
            }
            case STOP: {
                // Octagon stop
                Path2D oct = new Path2D.Double();
                double o1 = 0.28, o2 = 0.72;
                oct.moveTo(x + w * o1, y + h * 0.12);
                oct.lineTo(x + w * o2, y + h * 0.12);
                oct.lineTo(x + w * 0.88, y + h * o1);
                oct.lineTo(x + w * 0.88, y + h * o2);
                oct.lineTo(x + w * o2, y + h * 0.88);
                oct.lineTo(x + w * o1, y + h * 0.88);
                oct.lineTo(x + w * 0.12, y + h * o2);
                oct.lineTo(x + w * 0.12, y + h * o1);
                oct.closePath();
                g2.fill(oct);
                // Center square/cross
                if (secondaryColor != null) g2.setColor(secondaryColor);
                else g2.setColor(new Color(255, 255, 255, 220));
                g2.fillRect((int) (x + w * 0.36), (int) (y + h * 0.36), (int) (w * 0.28), (int) (h * 0.28));
                break;
            }
            case BOOST: {
                // Dual upward/forward chevrons
                g2.setStroke(new BasicStroke((float) (w * 0.15), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                Path2D c1 = new Path2D.Double();
                c1.moveTo(x + w * 0.20, y + h * 0.52);
                c1.lineTo(x + w * 0.50, y + h * 0.22);
                c1.lineTo(x + w * 0.80, y + h * 0.52);
                g2.draw(c1);

                Path2D c2 = new Path2D.Double();
                c2.moveTo(x + w * 0.20, y + h * 0.80);
                c2.lineTo(x + w * 0.50, y + h * 0.50);
                c2.lineTo(x + w * 0.80, y + h * 0.80);
                g2.draw(c2);
                break;
            }
            case CRASH: {
                // Collision starburst
                Path2D burst = new Path2D.Double();
                int points = 8;
                double outR = w * 0.44;
                double inR = w * 0.20;
                double midX = x + w * 0.50;
                double midY = y + h * 0.50;
                for (int i = 0; i < points * 2; i++) {
                    double ang = i * Math.PI / points;
                    double r = (i % 2 == 0) ? outR : inR;
                    double px = midX + Math.cos(ang) * r;
                    double py = midY + Math.sin(ang) * r;
                    if (i == 0) burst.moveTo(px, py);
                    else burst.lineTo(px, py);
                }
                burst.closePath();
                g2.fill(burst);
                break;
            }
            case TARGET: {
                // Crosshairs / camera reticle
                g2.setStroke(new BasicStroke((float) (w * 0.12), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawOval((int) (x + w * 0.22), (int) (y + h * 0.22), (int) (w * 0.56), (int) (h * 0.56));
                g2.drawLine((int) (x + w * 0.50), (int) (y + h * 0.10), (int) (x + w * 0.50), (int) (y + h * 0.26));
                g2.drawLine((int) (x + w * 0.50), (int) (y + h * 0.74), (int) (x + w * 0.50), (int) (y + h * 0.90));
                g2.drawLine((int) (x + w * 0.10), (int) (y + h * 0.50), (int) (x + w * 0.26), (int) (y + h * 0.50));
                g2.drawLine((int) (x + w * 0.74), (int) (y + h * 0.50), (int) (x + w * 0.90), (int) (y + h * 0.50));
                break;
            }
            case CLOSE: {
                g2.setStroke(new BasicStroke((float) (w * 0.16), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine((int) (x + w * 0.24), (int) (y + h * 0.24), (int) (x + w * 0.76), (int) (y + h * 0.76));
                g2.drawLine((int) (x + w * 0.76), (int) (y + h * 0.24), (int) (x + w * 0.24), (int) (y + h * 0.76));
                break;
            }
            case JUNCTION: {
                // 4 intersecting road arms
                g2.setStroke(new BasicStroke((float) (w * 0.24), BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER));
                g2.drawLine((int) (x + w * 0.50), (int) (y + h * 0.12), (int) (x + w * 0.50), (int) (y + h * 0.88));
                g2.drawLine((int) (x + w * 0.12), (int) (y + h * 0.50), (int) (x + w * 0.88), (int) (y + h * 0.50));
                break;
            }
            case LANES: {
                // Dual road lanes with dashed divider
                g2.setStroke(new BasicStroke((float) (w * 0.12)));
                g2.drawRoundRect((int) (x + w * 0.16), (int) (y + h * 0.16), (int) (w * 0.68), (int) (h * 0.68), 4, 4);
                g2.setStroke(new BasicStroke((float) (w * 0.08), BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{3, 3}, 0));
                g2.drawLine((int) (x + w * 0.50), (int) (y + h * 0.20), (int) (x + w * 0.50), (int) (y + h * 0.80));
                break;
            }
            case TRAFFIC: {
                // Stack of 2 vehicle blocks
                g2.fillRoundRect((int) (x + w * 0.20), (int) (y + h * 0.22), (int) (w * 0.60), (int) (h * 0.24), 3, 3);
                g2.fillRoundRect((int) (x + w * 0.20), (int) (y + h * 0.54), (int) (w * 0.60), (int) (h * 0.24), 3, 3);
                break;
            }
            case PEDESTRIAN: {
                // Walking figure: head + body/legs
                g2.fillOval((int) (x + w * 0.42), (int) (y + h * 0.12), (int) (w * 0.20), (int) (h * 0.20));
                g2.setStroke(new BasicStroke((float) (w * 0.12), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                // Torso & legs
                g2.drawLine((int) (x + w * 0.52), (int) (y + h * 0.34), (int) (x + w * 0.50), (int) (y + h * 0.58));
                g2.drawLine((int) (x + w * 0.50), (int) (y + h * 0.58), (int) (x + w * 0.32), (int) (y + h * 0.88));
                g2.drawLine((int) (x + w * 0.50), (int) (y + h * 0.58), (int) (x + w * 0.68), (int) (y + h * 0.88));
                // Arms
                g2.drawLine((int) (x + w * 0.34), (int) (y + h * 0.46), (int) (x + w * 0.66), (int) (y + h * 0.42));
                break;
            }
            case SIGNALS: {
                // Traffic light body with 3 round lenses
                g2.setStroke(new BasicStroke((float) (w * 0.10)));
                g2.drawRoundRect((int) (x + w * 0.28), (int) (y + h * 0.12), (int) (w * 0.44), (int) (h * 0.76), 6, 6);
                double lw = w * 0.20;
                double lx = x + w * 0.40;
                g2.setColor(new Color(239, 68, 68));
                g2.fillOval((int) lx, (int) (y + h * 0.20), (int) lw, (int) lw);
                g2.setColor(new Color(245, 158, 11));
                g2.fillOval((int) lx, (int) (y + h * 0.40), (int) lw, (int) lw);
                g2.setColor(new Color(16, 185, 129));
                g2.fillOval((int) lx, (int) (y + h * 0.60), (int) lw, (int) lw);
                break;
            }
            case CAMERA: {
                // Camera body + lens
                g2.setStroke(new BasicStroke((float) (w * 0.12), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawRoundRect((int) (x + w * 0.14), (int) (y + h * 0.28), (int) (w * 0.72), (int) (h * 0.54), 4, 4);
                // Flash / viewfinder bump
                g2.fillRect((int) (x + w * 0.32), (int) (y + h * 0.18), (int) (w * 0.20), (int) (h * 0.12));
                // Lens
                g2.drawOval((int) (x + w * 0.36), (int) (y + h * 0.40), (int) (w * 0.28), (int) (h * 0.28));
                break;
            }
            case CAR: {
                // Sedan car silhouette
                Path2D car = new Path2D.Double();
                car.moveTo(x + w * 0.14, y + h * 0.62);
                car.lineTo(x + w * 0.14, y + h * 0.50);
                car.lineTo(x + w * 0.32, y + h * 0.48);
                car.lineTo(x + w * 0.44, y + h * 0.26);
                car.lineTo(x + w * 0.72, y + h * 0.26);
                car.lineTo(x + w * 0.84, y + h * 0.50);
                car.lineTo(x + w * 0.90, y + h * 0.52);
                car.lineTo(x + w * 0.90, y + h * 0.62);
                car.closePath();
                g2.fill(car);
                // Wheels
                g2.setColor(new Color(30, 20, 10));
                g2.fillOval((int) (x + w * 0.24), (int) (y + h * 0.56), (int) (w * 0.18), (int) (h * 0.18));
                g2.fillOval((int) (x + w * 0.66), (int) (y + h * 0.56), (int) (w * 0.18), (int) (h * 0.18));
                break;
            }
            case POLICE: {
                // Shield badge
                Path2D shield = new Path2D.Double();
                shield.moveTo(x + w * 0.20, y + h * 0.18);
                shield.lineTo(x + w * 0.80, y + h * 0.18);
                shield.lineTo(x + w * 0.80, y + h * 0.52);
                shield.quadTo(x + w * 0.80, y + h * 0.84, x + w * 0.50, y + h * 0.90);
                shield.quadTo(x + w * 0.20, y + h * 0.84, x + w * 0.20, y + h * 0.52);
                shield.closePath();
                g2.fill(shield);
                // Star in center
                g2.setColor(new Color(255, 255, 255, 230));
                g2.fillOval((int) (x + w * 0.42), (int) (y + h * 0.42), (int) (w * 0.16), (int) (h * 0.16));
                break;
            }
            case AMBULANCE: {
                // Medical red/white cross
                Path2D cross = new Path2D.Double();
                double c1 = 0.36, c2 = 0.64;
                cross.moveTo(x + w * c1, y + h * 0.14);
                cross.lineTo(x + w * c2, y + h * 0.14);
                cross.lineTo(x + w * c2, y + h * c1);
                cross.lineTo(x + w * 0.86, y + h * c1);
                cross.lineTo(x + w * 0.86, y + h * c2);
                cross.lineTo(x + w * c2, y + h * c2);
                cross.lineTo(x + w * c2, y + h * 0.86);
                cross.lineTo(x + w * c1, y + h * 0.86);
                cross.lineTo(x + w * c1, y + h * c2);
                cross.lineTo(x + w * 0.14, y + h * c2);
                cross.lineTo(x + w * 0.14, y + h * c1);
                cross.lineTo(x + w * c1, y + h * c1);
                cross.closePath();
                g2.fill(cross);
                break;
            }
            case FIRE: {
                // Fire flame
                Path2D flame = new Path2D.Double();
                flame.moveTo(x + w * 0.50, y + h * 0.12);
                flame.quadTo(x + w * 0.78, y + h * 0.36, x + w * 0.78, y + h * 0.64);
                flame.quadTo(x + w * 0.78, y + h * 0.88, x + w * 0.50, y + h * 0.88);
                flame.quadTo(x + w * 0.22, y + h * 0.88, x + w * 0.22, y + h * 0.64);
                flame.quadTo(x + w * 0.22, y + h * 0.44, x + w * 0.44, y + h * 0.34);
                flame.quadTo(x + w * 0.48, y + h * 0.24, x + w * 0.50, y + h * 0.12);
                flame.closePath();
                g2.fill(flame);
                break;
            }
            case WARNING: {
                // Warning triangle with exclamation
                Path2D tri = new Path2D.Double();
                tri.moveTo(x + w * 0.50, y + h * 0.14);
                tri.lineTo(x + w * 0.88, y + h * 0.82);
                tri.lineTo(x + w * 0.12, y + h * 0.82);
                tri.closePath();
                g2.fill(tri);
                // Exclamation inside
                if (secondaryColor != null) g2.setColor(secondaryColor);
                else g2.setColor(new Color(20, 12, 4));
                g2.setStroke(new BasicStroke((float) (w * 0.11), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine((int) (x + w * 0.50), (int) (y + h * 0.36), (int) (x + w * 0.50), (int) (y + h * 0.58));
                g2.fillOval((int) (x + w * 0.45), (int) (y + h * 0.68), (int) (w * 0.10), (int) (h * 0.10));
                break;
            }
            case METRICS: {
                // 3 ascending bar chart columns
                double bw = w * 0.18;
                g2.fillRoundRect((int) (x + w * 0.16), (int) (y + h * 0.56), (int) bw, (int) (h * 0.30), 2, 2);
                g2.fillRoundRect((int) (x + w * 0.41), (int) (y + h * 0.36), (int) bw, (int) (h * 0.50), 2, 2);
                g2.fillRoundRect((int) (x + w * 0.66), (int) (y + h * 0.18), (int) bw, (int) (h * 0.68), 2, 2);
                break;
            }
            case CHECK: {
                // Checkmark
                g2.setStroke(new BasicStroke((float) (w * 0.16), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                Path2D chk = new Path2D.Double();
                chk.moveTo(x + w * 0.20, y + h * 0.54);
                chk.lineTo(x + w * 0.42, y + h * 0.76);
                chk.lineTo(x + w * 0.82, y + h * 0.24);
                g2.draw(chk);
                break;
            }
            case PLUS: {
                g2.setStroke(new BasicStroke((float) (w * 0.18), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine((int) (x + w * 0.50), (int) (y + h * 0.20), (int) (x + w * 0.50), (int) (y + h * 0.80));
                g2.drawLine((int) (x + w * 0.20), (int) (y + h * 0.50), (int) (x + w * 0.80), (int) (y + h * 0.50));
                break;
            }
            case DOT:
            default: {
                g2.fillOval((int) (x + w * 0.25), (int) (y + h * 0.25), (int) (w * 0.50), (int) (h * 0.50));
                break;
            }
        }

        g2.dispose();
    }
}
