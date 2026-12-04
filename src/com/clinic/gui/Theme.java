package com.clinic.gui;

import java.awt.Color;
import javax.swing.UIManager;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.metal.MetalLookAndFeel;
import javax.swing.plaf.metal.OceanTheme;

/** Dark defaults for the components that don't set their own colours. */
final class Theme {
    private Theme() {}

    static void install() {
        // The macOS look and feel ignores button background colours, so use Java's own.
        try {
            MetalLookAndFeel.setCurrentTheme(new OceanTheme() {
                @Override public ColorUIResource getControlInfo() { // dropdown arrows, ticks
                    return new ColorUIResource(241, 245, 249);
                }
            });
            UIManager.setLookAndFeel(new MetalLookAndFeel());
        } catch (Exception e) {
            e.printStackTrace();
        }
        ColorUIResource page = new ColorUIResource(15, 23, 42);
        ColorUIResource card = new ColorUIResource(30, 41, 59);
        ColorUIResource field = new ColorUIResource(51, 65, 85);
        ColorUIResource text = new ColorUIResource(241, 245, 249);
        ColorUIResource muted = new ColorUIResource(148, 163, 184);
        ColorUIResource accent = new ColorUIResource(67, 56, 202);

        for (String k : new String[]{"Panel", "OptionPane", "Viewport", "ScrollPane", "CheckBox", "ScrollBar"}) {
            UIManager.put(k + ".background", card);
        }
        for (String k : new String[]{"TextField", "PasswordField", "TextArea", "ComboBox", "List", "Table"}) {
            UIManager.put(k + ".background", field);
            UIManager.put(k + ".foreground", text);
            UIManager.put(k + ".selectionBackground", accent);
            UIManager.put(k + ".selectionForeground", Color.WHITE);
        }
        for (String k : new String[]{"TextField", "PasswordField", "TextArea"}) {
            UIManager.put(k + ".caretForeground", text);
            UIManager.put(k + ".inactiveForeground", muted);
        }
        UIManager.put("TextField.inactiveBackground", card);
        UIManager.put("Table.background", card);
        UIManager.put("TableHeader.background", page);
        UIManager.put("TableHeader.foreground", text);
        UIManager.put("Label.foreground", text);
        UIManager.put("CheckBox.foreground", text);
        UIManager.put("OptionPane.messageForeground", text);
        UIManager.put("Button.background", field);
        UIManager.put("Button.foreground", text);
        UIManager.put("Button.select", accent);
        UIManager.put("Button.gradient", null);
    }
}
