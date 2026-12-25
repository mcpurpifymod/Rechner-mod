package de.rechner;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import org.lwjgl.glfw.GLFW;

/** Zeichnet den Rechner am rechten Bildschirmrand und verarbeitet Eingaben. */
final class CalculatorPanel {
    private static final int W = 92, H = 162, BW = 20, BH = 18, GAP = 2;
    private static final char[][] KEYS = {
            {'C', '<', '%', '/'},
            {'7', '8', '9', '*'},
            {'4', '5', '6', '-'},
            {'1', '2', '3', '+'},
            {'±', '0', ',', '='}
    };

    private static final int BLUE_DARK = 0xFF0B1437, BLUE = 0xFF1E50D8, BLUE_LIGHT = 0xFF4C82FF;
    private static final int RED = 0xFFD8232A, RED_LIGHT = 0xFFFF5159, WHITE = 0xFFFFFFFF;

    private final Calculator calc = new Calculator();
    private boolean open = true;
    private int x, y, tx, ty;

    void layout(int width, int height) {
        x = width - W - 4;
        y = Math.max(18, (height - H) / 2);
        tx = width - 18;    // Ein/Aus-Knopf oben rechts
        ty = y - 16;
    }

    boolean contains(double mx, double my) {
        return inside(mx, my, tx, ty, 14, 14) || (open && inside(mx, my, x, y, W, H));
    }

    void render(GuiGraphics g, Font font, int mx, int my) {
        button(g, font, tx, ty, 14, 14, open ? "x" : "=", open ? RED : BLUE,
                open ? RED_LIGHT : BLUE_LIGHT, mx, my);
        if (!open) return;

        // Rahmen: links blau, rechts rot
        g.fill(x, y, x + W / 2, y + H, BLUE);
        g.fill(x + W / 2, y, x + W, y + H, RED);
        g.fillGradient(x + 2, y + 2, x + W - 2, y + H - 2, BLUE_DARK, 0xFF37091A);

        // Anzeige
        g.fill(x + 3, y + 5, x + W - 3, y + 49, 0xFF02040D);
        g.fill(x + 3, y + 49, x + W / 2, y + 50, BLUE_LIGHT);
        g.fill(x + W / 2, y + 49, x + W - 3, y + 50, RED_LIGHT);
        right(g, font, calc.history().replace('*', 'x'), y + 12, 0xFF8FB0FF);
        right(g, font, calc.display(), y + 31, WHITE);

        for (int row = 0; row < KEYS.length; row++) {
            for (int col = 0; col < KEYS[row].length; col++) {
                char k = KEYS[row][col];
                boolean red = col == 3 || k == 'C';
                String label = k == '*' ? "x" : String.valueOf(k);
                button(g, font, keyX(col), keyY(row), BW, BH, label,
                        red ? RED : BLUE, red ? RED_LIGHT : BLUE_LIGHT, mx, my);
            }
        }
    }

    boolean click(double mx, double my, int mouseButton) {
        if (!contains(mx, my)) return false;
        if (mouseButton != 0) return true;
        if (inside(mx, my, tx, ty, 14, 14)) {
            open = !open;
            sound();
            return true;
        }
        for (int row = 0; row < KEYS.length; row++) {
            for (int col = 0; col < KEYS[row].length; col++) {
                if (inside(mx, my, keyX(col), keyY(row), BW, BH)) {
                    calc.press(KEYS[row][col]);
                    sound();
                }
            }
        }
        return true;
    }

    /** Nur der Nummernblock, damit die Hotbar-Tasten 1-9 normal funktionieren. */
    boolean key(int code) {
        if (!open) return false;
        char k = 0;
        if (code >= GLFW.GLFW_KEY_KP_0 && code <= GLFW.GLFW_KEY_KP_9) {
            k = (char) ('0' + code - GLFW.GLFW_KEY_KP_0);
        } else {
            switch (code) {
                case GLFW.GLFW_KEY_KP_ADD -> k = '+';
                case GLFW.GLFW_KEY_KP_SUBTRACT -> k = '-';
                case GLFW.GLFW_KEY_KP_MULTIPLY -> k = '*';
                case GLFW.GLFW_KEY_KP_DIVIDE -> k = '/';
                case GLFW.GLFW_KEY_KP_DECIMAL -> k = ',';
                case GLFW.GLFW_KEY_KP_ENTER, GLFW.GLFW_KEY_ENTER -> k = '=';
                case GLFW.GLFW_KEY_BACKSPACE -> k = '<';
                case GLFW.GLFW_KEY_DELETE -> k = 'C';
                default -> { }
            }
        }
        if (k == 0) return false;
        calc.press(k);
        return true;
    }

    private int keyX(int col) { return x + 3 + col * (BW + GAP); }

    private int keyY(int row) { return y + 55 + row * (BH + GAP + 1); }

    private void right(GuiGraphics g, Font font, String text, int ty, int color) {
        float scale = Math.min(1f, (W - 12f) / Math.max(1, font.width(text)));
        g.pose().pushMatrix();
        g.pose().translate(x + W - 6 - font.width(text) * scale, ty);
        g.pose().scale(scale, scale);
        g.drawString(font, text, 0, 0, color, false);
        g.pose().popMatrix();
    }

    private static void button(GuiGraphics g, Font font, int bx, int by, int w, int h, String label,
                               int color, int hover, int mx, int my) {
        g.fill(bx, by, bx + w, by + h, inside(mx, my, bx, by, w, h) ? hover : color);
        g.fill(bx, by + h - 2, bx + w, by + h, 0x55000000);
        g.drawString(font, label, bx + (w - font.width(label)) / 2, by + (h - 8) / 2, WHITE, true);
    }

    private static boolean inside(double mx, double my, int bx, int by, int w, int h) {
        return mx >= bx && mx < bx + w && my >= by && my < by + h;
    }

    private static void sound() {
        Minecraft.getInstance().getSoundManager()
                .play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0f));
    }
}
