package mvc_crud_candy.view;

import java.io.File;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;

/**
 * The View, in a cute candy shop theme. It knows nothing about the
 * database. The controller feeds it data and reads its inputs.
 */
public class CandyView extends JFrame {

    // ----- Candy shop palette (change these hex codes to re-theme) -----
    private static final Color CREAM      = new Color(0xFFF7FB);
    private static final Color PINK       = new Color(0xFF6FB5);
    private static final Color LIGHT_PINK = new Color(0xFFE3F0);
    private static final Color PURPLE     = new Color(0x9B5DE5);
    private static final Color LAVENDER   = new Color(0xF3E8FF);
    private static final Color YELLOW     = new Color(0xFFD93D);
    private static final Color RASPBERRY  = new Color(0xD6336C);
    private static final Color DARK       = new Color(0x4A2C6D);

    private static final Font BODY_FONT  = new Font("SansSerif", Font.PLAIN, 14);
    private static final Font LABEL_FONT = new Font("SansSerif", Font.BOLD, 15);

    // Smaller fields (change the 16 to make them narrower or wider)
    private final JTextField nameField = new JTextField(16);
    private final JTextField priceField = new JTextField(16);

    private final JButton clearButton  = new CandyButton("Clear",  YELLOW,    DARK);
    private final JButton createButton = new CandyButton("Create", PINK,      Color.WHITE);
    private final JButton updateButton = new CandyButton("Update", PURPLE,    Color.WHITE);
    private final JButton deleteButton = new CandyButton("Delete", RASPBERRY, Color.WHITE);

    private final CandyTableModel tableModel = new CandyTableModel();

    // Table with striped rows, yellow selection, and prices shown as $1.25
    private final JTable table = new JTable(tableModel) {
        @Override
        public Component prepareRenderer(TableCellRenderer renderer, int row, int column) {
            Component c = super.prepareRenderer(renderer, row, column);

            if (isRowSelected(row)) {
                c.setBackground(YELLOW);
            } else {
                c.setBackground(row % 2 == 0 ? Color.WHITE : LIGHT_PINK);
            }
            c.setForeground(DARK);

            if (c instanceof JLabel) {
                JLabel label = (JLabel) c;
                label.setHorizontalAlignment(column == 1 ? SwingConstants.LEFT : SwingConstants.CENTER);
                if (column == 2) {
                    label.setText(String.format("$%.2f", getValueAt(row, column)));
                }
            }
            if (c instanceof JComponent) {
                ((JComponent) c).setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
            }
            return c;
        }
    };

    public CandyView() {
        super("Candy Shop");
        applyTheme();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(CREAM);
        setLayout(new BorderLayout());

        styleTable();

        add(buildBanner(), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 15));
        body.setBackground(CREAM);
        body.setBorder(BorderFactory.createEmptyBorder(15, 20, 20, 20));
        body.add(buildFormPanel(), BorderLayout.NORTH);
        body.add(buildTablePane(), BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);

        setSize(700, 580);
        setMinimumSize(new Dimension(600, 480));
        setLocationRelativeTo(null); // center on screen
    }

    // Colors the pop-up message dialogs
    private void applyTheme() {
        UIManager.put("OptionPane.background", LAVENDER);
        UIManager.put("Panel.background", LAVENDER);
        UIManager.put("OptionPane.messageForeground", DARK);
    }

    // ----- Building the pieces -----

    private JPanel buildBanner() {
        GradientPanel banner = new GradientPanel();
        banner.setLayout(new BorderLayout());
        banner.setBorder(BorderFactory.createEmptyBorder(18, 10, 18, 10));

        // \uD83C\uDF6C = candy emoji, \uD83C\uDF6D = lollipop emoji
        // (delete these escapes if they show up as boxes on your system)
        JLabel title = new JLabel("\uD83C\uDF6C Sweet Candy Shop \uD83C\uDF6D", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 30));
        title.setForeground(Color.WHITE);
        banner.add(title, BorderLayout.CENTER);

        // Thin yellow stripe under the banner
        JPanel stripe = new JPanel();
        stripe.setBackground(YELLOW);
        stripe.setPreferredSize(new Dimension(0, 8));

        JPanel top = new JPanel(new BorderLayout());
        top.add(banner, BorderLayout.CENTER);
        top.add(stripe, BorderLayout.SOUTH);
        return top;
    }

    private JPanel buildFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(LAVENDER);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(PINK, 2, true),
                BorderFactory.createEmptyBorder(15, 20, 15, 20)));

        styleField(nameField);
        styleField(priceField);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.NONE;   // fields keep their small preferred size

        // Row 0: name
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(makeLabel("Candy Name:"), gbc);

        gbc.gridx = 1;
        panel.add(nameField, gbc);

        // Row 1: price
        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(makeLabel("Price ($):"), gbc);

        gbc.gridx = 1;
        panel.add(priceField, gbc);

        // Column 2: photo, spans both rows, takes all the leftover space
        gbc.gridx = 2;
        gbc.gridy = 0;
        gbc.gridheight = 2;
        gbc.weightx = 1.0;
        gbc.anchor = GridBagConstraints.EAST;
        panel.add(new PhotoPanel("candystore.jpg", 170, 110), gbc);

        // Row 2: buttons (span all 3 columns, centered)
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        buttons.setOpaque(false);
        buttons.add(clearButton);
        buttons.add(createButton);
        buttons.add(updateButton);
        buttons.add(deleteButton);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 3;
        gbc.gridheight = 1;
        gbc.weightx = 0;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(14, 6, 0, 6);
        panel.add(buttons, gbc);

        return panel;
    }

    private JScrollPane buildTablePane() {
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(PURPLE, 2));
        scroll.getViewport().setBackground(LIGHT_PINK);
        return scroll;
    }

    private void styleTable() {
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(34);
        table.setFont(BODY_FONT);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));

        JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 38));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, column);
                setBackground(PURPLE);
                setForeground(Color.WHITE);
                setFont(new Font("SansSerif", Font.BOLD, 14));
                setHorizontalAlignment(column == 1 ? SwingConstants.LEFT : SwingConstants.CENTER);
                setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
                return this;
            }
        });
    }

    private JLabel makeLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(LABEL_FONT);
        label.setForeground(DARK);
        return label;
    }

    private void styleField(JTextField field) {
        field.setFont(BODY_FONT);
        field.setForeground(DARK);
        field.setBackground(Color.WHITE);
        field.setCaretColor(PURPLE);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(PURPLE, 2, true),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)));
    }

    // ----- Read the form -----
    // (named getNameInput, not getName, so it doesn't clash with JFrame.getName())
    public String getNameInput() {
        return nameField.getText();
    }

    public String getPriceInput() {
        return priceField.getText();
    }

    // ----- Change the form -----
    public void setFields(String name, String price) {
        nameField.setText(name);
        priceField.setText(price);
    }

    public void clearFields() {
        nameField.setText("");
        priceField.setText("");
    }

    // ----- Table access -----
    public CandyTableModel getTableModel() {
        return tableModel;
    }

    public int getSelectedRow() {
        return table.getSelectedRow();
    }

    public void clearSelection() {
        table.clearSelection();
    }

    // ----- Let the controller attach listeners -----
    public void addClearListener(ActionListener l) {
        clearButton.addActionListener(l);
    }

    public void addCreateListener(ActionListener l) {
        createButton.addActionListener(l);
    }

    public void addUpdateListener(ActionListener l) {
        updateButton.addActionListener(l);
    }

    public void addDeleteListener(ActionListener l) {
        deleteButton.addActionListener(l);
    }

    public void addTableSelectionListener(ListSelectionListener l) {
        table.getSelectionModel().addListSelectionListener(l);
    }

    // ----- Dialogs -----
    public void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message);
    }

    public boolean confirm(String message) {
        int choice = JOptionPane.showConfirmDialog(
                this, message, "Please confirm", JOptionPane.YES_NO_OPTION);
        return choice == JOptionPane.YES_OPTION;
    }

    // ================= Custom-painted helper components =================

    /** Panel with a pink-to-purple gradient background (the banner). */
    private static class GradientPanel extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setPaint(new GradientPaint(0, 0, PINK, getWidth(), 0, PURPLE));
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.dispose();
        }
    }

    /** Draws an image scaled to fill the box, with rounded corners and a pink border. */
    private static class PhotoPanel extends JPanel {
        private BufferedImage image;

        PhotoPanel(String resourceName, int width, int height) {
            setOpaque(false);
            setPreferredSize(new Dimension(width, height));
            try {
                URL url = CandyView.class.getResource(resourceName);
                if (url != null) {
                    image = ImageIO.read(url);                 // found inside the package
                } else {
                    File file = new File(resourceName);        // otherwise look in the project folder
                    if (file.exists()) {
                        image = ImageIO.read(file);
                    }
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);

            int w = getWidth();
            int h = getHeight();
            Shape shape = new RoundRectangle2D.Float(1, 1, w - 3, h - 3, 30, 30);

            if (image != null) {
                g2.setClip(shape);
                // "cover" scaling: fill the box, crop the overflow
                double scale = Math.max((double) w / image.getWidth(), (double) h / image.getHeight());
                int dw = (int) (image.getWidth() * scale);
                int dh = (int) (image.getHeight() * scale);
                g2.drawImage(image, (w - dw) / 2, (h - dh) / 2, dw, dh, null);
                g2.setClip(null);
            } else {
                g2.setColor(LIGHT_PINK);   // placeholder if the image wasn't found
                g2.fill(shape);
            }

            g2.setColor(PINK);
            g2.setStroke(new BasicStroke(3));
            g2.draw(shape);
            g2.dispose();
        }
    }

    /**
     * Rounded, colored button with hover and press effects.
     * Drawn by hand because native macOS buttons ignore background colors.
     */
    private static class CandyButton extends JButton {

        private final Color base;
        private boolean hovering = false;

        CandyButton(String text, Color base, Color textColor) {
            super(text);
            this.base = base;
            setForeground(textColor);
            setFont(new Font("SansSerif", Font.BOLD, 14));
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(100, 40));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovering = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovering = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            Color fill = base;
            if (getModel().isPressed()) {
                fill = base.darker();
            } else if (hovering) {
                fill = base.brighter();
            }

            // Rounded background
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);

            // Centered text
            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            int x = (getWidth() - fm.stringWidth(getText())) / 2;
            int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
            g2.setColor(getForeground());
            g2.drawString(getText(), x, y);

            g2.dispose();
        }
    }
}