package pe.poo.launcher;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.border.Border;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.io.IOException;

/** Shared palette, typography and controls for the power station interface. */
final class StationTheme {
    static final Color BACKGROUND = new Color(0x0c1426);
    static final Color PANEL = new Color(0x172640);
    static final Color PANEL_LIGHT = new Color(0x213653);
    static final Color LINE = new Color(0x506c91);
    static final Color TEXT = new Color(0xf2f7ff);
    static final Color MUTED = new Color(0xb3c5df);
    static final Color MINT = new Color(0x65f3c3);
    static final Color AMBER = new Color(0xffc764);
    static final Font BODY = new Font(Font.SANS_SERIF, Font.PLAIN, 14);
    private static final Font PIXEL = loadPixelFont();

    private StationTheme() {}

    static Font pixel(float size) {
        return PIXEL.deriveFont(size);
    }

    private static Font loadPixelFont() {
        try (var font = StationTheme.class.getResourceAsStream("/fonts/PixelifySans.ttf")) {
            if (font != null) {
                return Font.createFont(Font.TRUETYPE_FONT, font);
            }
        } catch (IOException | FontFormatException ignored) {
            // The interface can still start with a system font.
        }
        return new Font(Font.MONOSPACED, Font.BOLD, 14);
    }

    static JLabel label(String text, Font font, Color color) {
        var label = new JLabel(text);
        label.setFont(font);
        label.setForeground(color);
        return label;
    }

    static Border insetPanel(int inset) {
        return BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(LINE),
            BorderFactory.createEmptyBorder(inset, inset, inset, inset));
    }

    static void center(Graphics2D g, String text, int center, int baseline) {
        g.drawString(text, center - g.getFontMetrics().stringWidth(text) / 2, baseline);
    }

    static void plate(Graphics2D g, int x, int y, int width, int height, Color fill, Color edge) {
        g.setColor(BACKGROUND);
        g.fillRect(x, y + 3, width, height);
        g.setColor(fill);
        g.fillRect(x, y, width, height);
        g.setColor(edge);
        g.drawRect(x, y, width - 1, height - 1);
        g.drawLine(x + 2, y + 2, x + width - 3, y + 2);
    }

    static class Control extends JButton {
        private final boolean primary;

        Control(String text, boolean primary) {
            super(text);
            this.primary = primary;
            setFont(pixel(18));
            setMargin(new java.awt.Insets(12, 14, 12, 14));
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            boolean highlighted = isEnabled() && (getModel().isRollover() || hasFocus());
            int offset = getModel().isPressed() ? 3 : 1;
            Color fill = !isEnabled() ? BACKGROUND : primary
                ? (highlighted ? new Color(0x9affdd) : MINT)
                : (highlighted ? PANEL_LIGHT : PANEL);
            Color edge = highlighted ? MINT : LINE;
            plate(g, 1, offset, getWidth() - 2, getHeight() - 5, fill, edge);
            if (hasFocus()) {
                g.setColor(primary ? BACKGROUND : MINT);
                g.drawRect(5, offset + 5, getWidth() - 11, getHeight() - 16);
            }
            g.setFont(getFont());
            g.setColor(!isEnabled() ? MUTED : primary ? BACKGROUND : TEXT);
            center(g, getText(), getWidth() / 2,
                (getHeight() - g.getFontMetrics().getHeight()) / 2 + g.getFontMetrics().getAscent() + offset - 1);
            g.dispose();
        }
    }
}
