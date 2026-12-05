package util;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicButtonUI;

/** Utility for wrapping search text fields with an inline clear (×) button. */
public final class SearchFieldUtil {
    private SearchFieldUtil() {
    }

    public static JPanel wrapWithClearButton(JTextField field, Color borderColor, Color textColor,
            Color mutedColor, Dimension size, Runnable onClear) {
        field.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        field.setBackground(Color.WHITE);
        field.setForeground(textColor);
        field.setBorder(new EmptyBorder(6, 11, 6, 4));

        JButton clearButton = new JButton("\u00D7");
        clearButton.setUI(new BasicButtonUI());
        clearButton.setOpaque(false);
        clearButton.setContentAreaFilled(false);
        clearButton.setBorderPainted(false);
        clearButton.setFocusPainted(false);
        clearButton.setForeground(mutedColor);
        clearButton.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
        clearButton.setBorder(new EmptyBorder(0, 6, 0, 10));
        clearButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        clearButton.setToolTipText("Hapus teks pencarian");
        clearButton.getModel().addChangeListener(event -> clearButton.setForeground(
                clearButton.getModel().isRollover() ? textColor : mutedColor));
        clearButton.addActionListener(event -> {
            boolean hadText = !field.getText().isEmpty();
            if (hadText) {
                field.setText("");
            }
            field.requestFocusInWindow();
            if (hadText && onClear != null) {
                onClear.run();
            }
        });

        JPanel wrapper = new JPanel(new BorderLayout(0, 0));
        wrapper.setBackground(Color.WHITE);
        wrapper.setPreferredSize(size);
        wrapper.setMaximumSize(size);
        wrapper.setAlignmentX(Component.LEFT_ALIGNMENT);
        wrapper.setBorder(BorderFactory.createLineBorder(borderColor));
        wrapper.add(field, BorderLayout.CENTER);
        wrapper.add(clearButton, BorderLayout.EAST);
        return wrapper;
    }
}
