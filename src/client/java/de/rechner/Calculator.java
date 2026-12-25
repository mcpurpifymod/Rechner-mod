package de.rechner;

import java.math.BigDecimal;
import java.math.MathContext;

/** Reine Rechenlogik ohne Minecraft-Abhaengigkeiten. */
public final class Calculator {
    private static final int MAX_DIGITS = 12;

    private String entry = "0";
    private BigDecimal stored;
    private char op;
    private boolean fresh = true;   // naechste Ziffer beginnt eine neue Zahl
    private boolean error;

    public String display() {
        return error ? "Fehler" : entry.replace('.', ',');
    }

    public String history() {
        return stored == null || error ? "" : format(stored).replace('.', ',') + " " + op;
    }

    public void press(char key) {
        if (key == 'C') { clear(); return; }
        if (error) return;
        if (key >= '0' && key <= '9') digit(key);
        else if (key == ',') comma();
        else if (key == '<') backspace();
        else if (key == '±') negate();
        else if (key == '%') percent();
        else if (key == '=') equalsKey();
        else if ("+-*/".indexOf(key) >= 0) operator(key);
    }

    private void clear() {
        entry = "0";
        stored = null;
        op = 0;
        fresh = true;
        error = false;
    }

    private void digit(char d) {
        if (fresh) { entry = String.valueOf(d); fresh = false; return; }
        if (entry.replace("-", "").replace(".", "").length() >= MAX_DIGITS) return;
        if (entry.equals("0")) entry = String.valueOf(d);
        else if (entry.equals("-0")) entry = "-" + d;
        else entry += d;
    }

    private void comma() {
        if (fresh) { entry = "0."; fresh = false; }
        else if (!entry.contains(".")) entry += ".";
    }

    private void backspace() {
        if (fresh) return;
        entry = entry.substring(0, entry.length() - 1);
        if (entry.isEmpty() || entry.equals("-")) entry = "0";
    }

    private void negate() {
        if (new BigDecimal(entry).signum() == 0) return;
        entry = entry.startsWith("-") ? entry.substring(1) : "-" + entry;
    }

    // 200 + 10 % = 220, sonst Zahl / 100
    private void percent() {
        BigDecimal v = new BigDecimal(entry).movePointLeft(2);
        if (stored != null && (op == '+' || op == '-')) v = stored.multiply(v);
        show(v);
        fresh = false;
    }

    private void operator(char next) {
        if (stored != null && !fresh) equalsKey();
        if (error) return;
        stored = new BigDecimal(entry);
        op = next;
        fresh = true;
    }

    private void equalsKey() {
        if (stored == null) return;
        BigDecimal b = new BigDecimal(entry);
        if (op == '/' && b.signum() == 0) { error = true; return; }
        BigDecimal r = switch (op) {
            case '+' -> stored.add(b);
            case '-' -> stored.subtract(b);
            case '*' -> stored.multiply(b);
            default -> stored.divide(b, MathContext.DECIMAL64);
        };
        stored = null;
        show(r);
        fresh = true;
    }

    private void show(BigDecimal v) {
        entry = format(v);
    }

    private static String format(BigDecimal v) {
        v = v.round(new MathContext(MAX_DIGITS));
        if (v.signum() == 0) return "0";
        v = v.stripTrailingZeros();
        String plain = v.toPlainString();
        return plain.length() <= 14 ? plain : v.toString();
    }
}
