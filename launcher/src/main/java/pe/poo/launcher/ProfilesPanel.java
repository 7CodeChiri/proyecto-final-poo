package pe.poo.launcher;

import pe.poo.persistence.ProfileStore;
import pe.poo.persistence.ProfileStore.Profile;

import javax.swing.*;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.Locale;
import java.util.function.Consumer;

import static pe.poo.launcher.StationTheme.*;

/** Profile selection, history and profile management. */
final class ProfilesPanel extends JPanel {
    private final ProfileStore store;
    private final JComboBox<Profile> profiles = new JComboBox<>();
    private final DefaultTableModel history = new DefaultTableModel(
        new Object[]{"Nivel", "Enemigos", "Tiempo", "Fecha UTC"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JButton play = new Control("Jugar", true);
    private final JButton edit = new Control("Editar alias", false);
    private final JButton delete = new Control("Eliminar perfil", false);
    private final CardLayout historyLayout = new CardLayout();
    private final JPanel historyBody = new JPanel(historyLayout);
    private final JLabel empty = label("", BODY, MUTED);

    ProfilesPanel(ProfileStore store, Consumer<Profile> start) throws SQLException {
        super(new BorderLayout(0, 16));
        this.store = store;
        setBackground(BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        var actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        var create = new Control("Crear perfil", false);
        actions.add(create);
        actions.add(edit);
        actions.add(delete);
        actions.add(play);
        add(createHeader(), BorderLayout.NORTH);
        add(createHistory(), BorderLayout.CENTER);
        add(actions, BorderLayout.SOUTH);

        create.addActionListener(event -> alias(false));
        edit.addActionListener(event -> alias(true));
        delete.addActionListener(event -> {
            Profile profile = selected();
            if (profile != null && JOptionPane.showConfirmDialog(this,
                    "¿Eliminar el perfil y su historial?", "Eliminar perfil",
                    JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                apply(() -> { store.delete(profile.id()); refresh(null); });
            }
        });
        play.addActionListener(event -> {
            if (selected() != null) start.accept(selected());
        });
        profiles.addActionListener(event -> apply(this::refreshHistory));
        refresh(null);
    }

    private JPanel createHeader() {
        var header = new JPanel(new BorderLayout(20, 12));
        header.setBackground(PANEL);
        header.setBorder(insetPanel(16));
        var heading = label("Perfiles", pixel(40), TEXT);
        var profileLabel = label("Perfil activo", BODY, MUTED);
        profileLabel.setLabelFor(profiles);

        var picker = new JPanel(new BorderLayout(0, 8));
        picker.setOpaque(false);
        picker.add(profileLabel, BorderLayout.NORTH);
        picker.add(profiles, BorderLayout.CENTER);
        profiles.setFont(BODY.deriveFont(Font.BOLD, 16f));
        profiles.setBackground(BACKGROUND);
        profiles.setForeground(TEXT);
        profiles.setPreferredSize(new Dimension(280, 42));
        profiles.setBorder(BorderFactory.createLineBorder(LINE));
        profiles.setUI(new BasicComboBoxUI() {
            @Override public void paintCurrentValue(Graphics g, Rectangle bounds, boolean hasFocus) {
                Component value = comboBox.getRenderer().getListCellRendererComponent(listBox,
                    comboBox.getSelectedItem(), -1, false, false);
                value.setFont(comboBox.getFont());
                currentValuePane.paintComponent(g, value, comboBox,
                    bounds.x, bounds.y, bounds.width, bounds.height, true);
                if (hasFocus) {
                    g.setColor(MINT);
                    g.drawRect(bounds.x, bounds.y, bounds.width - 1, bounds.height - 1);
                }
            }

            @Override public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
                g.setColor(BACKGROUND);
                g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
            }

            @Override protected JButton createArrowButton() {
                var button = new Control("▼", false);
                button.setFont(BODY);
                button.setMargin(new Insets(0, 10, 0, 10));
                return button;
            }
        });
        profiles.setRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean selected, boolean focus) {
                super.getListCellRendererComponent(list,
                    value instanceof Profile profile ? profile.alias() : "Sin perfil", index, selected, focus);
                setBackground(selected ? PANEL_LIGHT : BACKGROUND);
                setForeground(selected ? MINT : TEXT);
                setBorder(BorderFactory.createEmptyBorder(7, 10, 7, 10));
                return this;
            }
        });

        var robot = new JComponent() {
            @Override protected void paintComponent(Graphics graphics) {
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
                int size = 48;
                int x = (getWidth() - size) / 2;
                int y = (getHeight() - size) / 2;
                g.drawImage(StationArt.FRAME, x - 8, y - 8, size + 16, size + 16, null);
                g.drawImage(StationArt.PLAYER, x, y, size, size, null);
                g.dispose();
            }
        };
        robot.setPreferredSize(new Dimension(84, 64));
        header.add(heading, BorderLayout.NORTH);
        header.add(picker, BorderLayout.CENTER);
        header.add(robot, BorderLayout.EAST);
        return header;
    }

    private JPanel createHistory() {
        var panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(PANEL);
        panel.setBorder(insetPanel(14));
        panel.add(label("Historial", pixel(24), TEXT), BorderLayout.NORTH);

        var table = new JTable(history);
        table.getAccessibleContext().setAccessibleName("Historial de partidas");
        table.setFont(BODY);
        table.setRowHeight(34);
        table.setRowSelectionAllowed(false);
        table.setFocusable(false);
        table.setShowGrid(false);
        table.setFillsViewportHeight(true);
        table.setBackground(BACKGROUND);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setPreferredSize(new Dimension(0, 34));
        var headerRenderer = new DefaultTableCellRenderer();
        headerRenderer.setBackground(PANEL_LIGHT);
        headerRenderer.setForeground(TEXT);
        headerRenderer.setFont(BODY.deriveFont(Font.BOLD));
        headerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        table.getTableHeader().setDefaultRenderer(headerRenderer);
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean selected, boolean focus, int row, int column) {
                super.getTableCellRendererComponent(table, value, selected, focus, row, column);
                setHorizontalAlignment(SwingConstants.CENTER);
                setBackground(row % 2 == 0 ? BACKGROUND : PANEL);
                setForeground(TEXT);
                return this;
            }
        });
        table.getColumnModel().getColumn(3).setPreferredWidth(165);
        var scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(LINE));
        scroll.getViewport().setBackground(BACKGROUND);
        historyBody.setBackground(BACKGROUND);
        empty.setHorizontalAlignment(SwingConstants.CENTER);
        historyBody.add(scroll, "partidas");
        historyBody.add(empty, "vacío");
        panel.add(historyBody, BorderLayout.CENTER);
        return panel;
    }

    void refresh(Profile current) throws SQLException {
        var options = store.profiles();
        profiles.setModel(new DefaultComboBoxModel<>(options.toArray(Profile[]::new)));
        if (current != null) options.stream().filter(p -> p.id() == current.id()).findFirst()
            .ifPresent(profiles::setSelectedItem);
        refreshHistory();
    }

    private void alias(boolean rename) {
        Profile profile = selected();
        if (rename && profile == null) return;
        String value = JOptionPane.showInputDialog(this, "Alias del perfil", rename ? profile.alias() : "");
        if (value == null) return;
        apply(() -> {
            if (rename) {
                store.rename(profile.id(), value);
                refresh(profile);
            } else {
                store.create(value);
                refresh(null);
                for (int index = 0; index < profiles.getItemCount(); index++) {
                    if (profiles.getItemAt(index).alias().equals(value.strip())) {
                        profiles.setSelectedIndex(index);
                        break;
                    }
                }
            }
        });
    }

    private void refreshHistory() throws SQLException {
        Profile profile = selected();
        play.setEnabled(profile != null);
        edit.setEnabled(profile != null);
        delete.setEnabled(profile != null);
        history.setRowCount(0);
        if (profile != null) {
            for (var score : store.history(profile.id())) {
                String time = String.format(Locale.ROOT, "%d:%02d", score.seconds() / 60, score.seconds() % 60);
                history.addRow(new Object[]{score.level(), score.enemies(), time, score.date()});
            }
        }
        empty.setText(profile == null ? "Crea un perfil para empezar." : "Aún no hay partidas registradas.");
        historyLayout.show(historyBody, history.getRowCount() == 0 ? "vacío" : "partidas");
    }

    private Profile selected() { return (Profile) profiles.getSelectedItem(); }

    private void apply(SqlAction action) {
        try {
            action.run();
        } catch (SQLException | IllegalArgumentException error) {
            JOptionPane.showMessageDialog(this, error.getMessage(), "Perfiles", JOptionPane.ERROR_MESSAGE);
        }
    }

    @FunctionalInterface
    private interface SqlAction { void run() throws SQLException; }
}
