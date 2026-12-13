package pe.poo.launcher;

import pe.poo.game.Arena;
import pe.poo.adaptive.DifficultyConfig;
import pe.poo.adaptive.LevelSelector;
import pe.poo.persistence.ProfileStore;
import java.nio.file.Path;
import java.sql.SQLException;
import pe.poo.game.Enemy;
import pe.poo.game.Enemy.Cell;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.IdentityHashMap;
import java.awt.image.BufferedImage;
import java.util.Map;
import java.util.Locale;

import static pe.poo.launcher.StationTheme.*;

public final class GameWindow {
    private static final int STEP = 25;
    private final Run run;
    private final ProfileStore store;
    private ProfilesPanel profiles;
    private ProfileStore.Profile activeProfile;
    private final JFrame frame = new JFrame("Untitled Bomberman Game");
    private final JPanel screen = new JPanel(new BorderLayout());
    private final JPanel rewards = new JPanel(new GridBagLayout());
    private final Board board = new Board();
    private final Map<Integer, Cell> held = new LinkedHashMap<>();
    private final Map<Enemy, Motion> enemyMotion = new IdentityHashMap<>();
    private Motion playerMotion;
    private long lastFrame;
    private long simulationDebt;
    private long animationTime;
    private final Timer timer = new Timer(16, event -> update());
    private boolean bombHeld;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                var config = DifficultyConfig.load(Path.of(System.getenv()
                    .getOrDefault("BOMBERMAN_CONFIG", "config/difficulty.json")));
                try {
                    var path = Path.of(System.getenv().getOrDefault("BOMBERMAN_DB", "bomberman.db"));
                    var store = new ProfileStore(path);
                    try {
                        new GameWindow(config, store).open();
                    } catch (SQLException | RuntimeException failure) {
                        try { store.close(); } catch (SQLException closing) { failure.addSuppressed(closing); }
                        throw failure;
                    }
                } catch (SQLException | java.io.IOException failure) {
                    throw new IllegalStateException("No se pudo abrir la base de datos", failure);
                }
            } catch (Exception error) {
                error.printStackTrace();
                JOptionPane.showMessageDialog(null, error.toString(), "Error al iniciar", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    private GameWindow(DifficultyConfig config, ProfileStore store) {
        this.run = new Run(new LevelSelector(config));
        this.store = store;
    }

    private void open() throws SQLException {
        screen.setBackground(BACKGROUND);
        screen.setPreferredSize(new Dimension(930, 744));
        frame.setIconImage(StationArt.PLAYER);
        profiles = new ProfilesPanel(store, profile -> {
            activeProfile = profile;
            run.restart();
            resetMotion();
            showScreen(board);
        });
        screen.add(profiles, BorderLayout.CENTER);
        rewards.setBackground(BACKGROUND);
        rewards.setOpaque(true);
        frame.setContentPane(screen);
        frame.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        frame.addWindowListener(new WindowAdapter() {
            @Override public void windowClosed(WindowEvent event) {
                timer.stop();
                try { store.close(); } catch (SQLException error) { error.printStackTrace(); }
            }
        });
        frame.addWindowFocusListener(new WindowAdapter() {
            public void windowLostFocus(WindowEvent event) {
                held.clear();
                bombHeld = false;
            }
        });
        frame.setMinimumSize(new Dimension(700, 590));
        frame.pack();
        frame.setLocationRelativeTo(null);
        int[] keys = {38, 39, 40, 37, 'W', 'D', 'S', 'A'};
        Cell[] directions = {new Cell(0, -1), new Cell(1, 0), new Cell(0, 1), new Cell(-1, 0)};
        for (int i = 0; i < keys.length; i++) {
            int key = keys[i];
            Cell direction = directions[i % directions.length];
            bind(key, false, () -> held.putIfAbsent(key, direction));
            bind(key, true, () -> held.remove(key));
        }
        bind(32, false, () -> {
            if (!bombHeld && activeProfile != null) run.placeBomb();
            bombHeld = true;
        });
        bind(32, true, () -> bombHeld = false);
        resetMotion();
        frame.setVisible(true);
        timer.start();
    }

    private void bind(int key, boolean release, Runnable action) {
        String name = key + "-" + release;
        screen.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
            .put(KeyStroke.getKeyStroke(key, 0, release), name);
        screen.getActionMap().put(name, new AbstractAction() {
            public void actionPerformed(java.awt.event.ActionEvent event) { action.run(); }
        });
    }

    private void update() {
        long now = System.nanoTime();
        long elapsed = lastFrame == 0 ? 0 : Math.min(now - lastFrame, 100_000_000L);
        lastFrame = now;
        if (!frame.isActive() || activeProfile == null || run.phase != Run.Phase.PLAY) return;
        animationTime += elapsed;
        simulationDebt += elapsed;
        while (simulationDebt >= STEP * 1_000_000L && run.phase == Run.Phase.PLAY) {
            simulationDebt -= STEP * 1_000_000L;
            if (!held.isEmpty()) run.move(held.values().stream().reduce((a, b) -> b).orElseThrow());
            run.tick(STEP);
            syncMotion();
        }
        if (run.phase == Run.Phase.PLAY) {
            board.repaint();
        } else {
            showOverlay();
        }
    }

    private void syncMotion() {
        playerMotion.moveTo(run.player, animationTime, run.currentMoveDelay());
        enemyMotion.keySet().retainAll(run.enemies);
        for (Enemy enemy : run.enemies) {
            enemyMotion.computeIfAbsent(enemy, actor -> new Motion(actor.cell()))
                .moveTo(enemy.cell(), animationTime, 120);
        }
    }

    private void resetMotion() {
        playerMotion = new Motion(run.player);
        enemyMotion.clear();
        simulationDebt = 0;
        syncMotion();
    }

    private static final class Motion {
        private Cell target;
        private double startX;
        private double startY;
        private long startTime;
        private long duration = 1;

        Motion(Cell cell) {
            target = cell;
            startX = cell.x();
            startY = cell.y();
        }

        void moveTo(Cell cell, long now, int millis) {
            if (cell.equals(target)) return;
            startX = x(now);
            startY = y(now);
            target = cell;
            startTime = now;
            duration = millis * 1_000_000L;
        }

        double x(long now) {
            return startX + (target.x() - startX) * progress(now);
        }

        double y(long now) {
            return startY + (target.y() - startY) * progress(now);
        }

        private double progress(long now) {
            return Math.max(0, Math.min(1, (now - startTime) / (double) duration));
        }
    }
    private void showOverlay() {
        held.clear();
        rewards.removeAll();
        boolean lost = run.phase == Run.Phase.LOST;
        if (lost) {
            try {
                store.save(activeProfile.id(), run.level, run.defeated, run.totalMillis / 1000);
                profiles.refresh(activeProfile);
            } catch (SQLException error) {
                JOptionPane.showMessageDialog(frame, "Error al guardar: " + error.getMessage(),
                    "Historial", JOptionPane.ERROR_MESSAGE);
            }
        }
        JPanel body = new JPanel();
        body.setBackground(PANEL);
        body.setBorder(insetPanel(20));
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        JLabel title = label(lost ? "Fin de la partida" : "Nivel " + run.level + " completado",
            pixel(36), lost ? AMBER : MINT);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        body.add(title);
        body.add(Box.createVerticalStrut(8));
        String message = lost
            ? "Nivel " + run.level + "  ·  Enemigos derrotados: " + run.defeated
            : "Elige una mejora para el siguiente nivel";
        JLabel subtitle = label(message, BODY, TEXT);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        body.add(subtitle);
        body.add(Box.createVerticalStrut(22));

        JPanel options = new JPanel(new GridLayout(1, 0, 12, 0));
        options.setOpaque(false);
        if (lost) {
            options.add(button("Nueva partida", "Vuelve al nivel 1", ">>>", MINT, run::restart));
            var menu = new UpgradeCard("Perfiles", "Consultar historial", "=", new Color(0x8fbbff));
            menu.addActionListener(event -> {
                activeProfile = null;
                showScreen(profiles);
            });
            options.add(menu);
        } else {
            run.offers.forEach(card -> {
                Color ink = switch (card) {
                    case EXTRA -> AMBER;
                    case RANGE -> new Color(0xffa17a);
                    case HEAL -> new Color(0xff94b5);
                    case SPEED -> new Color(0x8fbbff);
                    case SHIELD -> new Color(0xcaa9ff);
                    case HEART -> MINT;
                };
                String mark = switch (card) {
                    case EXTRA -> "+1";
                    case RANGE -> "*";
                    case HEAL -> "+";
                    case SPEED -> ">>";
                    case SHIELD -> "[]";
                    case HEART -> "++";
                };
                options.add(button(card.title, card.detail, mark, ink, () -> run.choose(card)));
            });
        }
        body.add(options);
        rewards.add(body);
        showScreen(rewards);
    }

    private void showScreen(JPanel panel) {
        screen.removeAll();
        screen.add(panel, BorderLayout.CENTER);
        screen.revalidate();
        screen.repaint();
        if (panel == board) board.requestFocusInWindow();
    }

    private JButton button(String title, String detail, String mark, Color ink, Runnable select) {
        JButton button = new UpgradeCard(title, detail, mark, ink);
        button.addActionListener(event -> {
            select.run();
            resetMotion();
            showScreen(board);
        });
        return button;
    }

    private static final class UpgradeCard extends JButton {
        private final String detail;
        private final String mark;
        private final Color ink;

        UpgradeCard(String title, String detail, String mark, Color ink) {
            super(title);
            this.detail = detail;
            this.mark = mark;
            this.ink = ink;
            setPreferredSize(new Dimension(188, 164));
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            getAccessibleContext().setAccessibleDescription(detail);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int width = getWidth();
            int height = getHeight();
            int centerX = width / 2;
            int top = getModel().isPressed() ? 4 : 1;
            boolean highlighted = getModel().isRollover() || hasFocus();
            plate(g, 1, top, width - 2, height - 6, highlighted ? PANEL_LIGHT : BACKGROUND, highlighted ? MINT : LINE);
            if (hasFocus()) {
                g.setColor(MINT);
                g.drawRect(5, top + 5, width - 11, height - 17);
            }
            plate(g, centerX - 30, top + 20, 60, 55, PANEL_LIGHT, ink);
            g.setFont(pixel(mark.length() == 3 ? 22 : 34));
            g.setColor(ink);
            center(g, mark, centerX, top + 57);
            g.setFont(pixel(18));
            g.setColor(TEXT);
            center(g, getText(), centerX, top + 106);
            g.setFont(BODY.deriveFont(12f));
            g.setColor(MUTED);
            center(g, detail, centerX, top + 132);
            g.dispose();
        }
    }
    private final class Board extends JPanel {
        Board() {
            setBackground(BACKGROUND);
            setFocusable(true);
            getAccessibleContext().setAccessibleName("Tablero de la partida");
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int size = Math.min((getWidth() - 52) / Arena.WIDTH, (getHeight() - 156) / Arena.HEIGHT);
            if (size <= 0) {
                g.dispose();
                return;
            }
            int width = size * Arena.WIDTH;
            int height = size * Arena.HEIGHT;
            int left = (getWidth() - width) / 2;
            int top = (getHeight() - height) / 2 + 19;
            hud(g, left, top, width);

            plate(g, left - 5, top - 5, width + 10, height + 10, PANEL, LINE);
            g.translate(left, top);
            for (int y = 0; y < Arena.HEIGHT; y++) {
                for (int x = 0; x < Arena.WIDTH; x++) {
                    var sprite = switch (run.arena.at(x, y)) {
                        case FLOOR -> (x + y) % 2 == 0 ? StationArt.FLOOR : StationArt.FLOOR_ALT;
                        case WALL -> wallAt(x, y);
                        case CRATE -> StationArt.CRATE;
                    };
                    g.drawImage(sprite, x * size, y * size, size, size, null);
                }
            }
            for (int y = 0; y < Arena.HEIGHT; y++) {
                for (int x = 0; x < Arena.WIDTH; x++) {
                    Arena.PowerUp item = run.arena.powerUpAt(x, y);
                    if (item != Arena.PowerUp.NONE) {
                        Color badgeColor = switch (item) {
                            case EXTRA_BOMB -> AMBER;
                            case FLAME -> new Color(0xff7b54);
                            case SPEED -> new Color(0x8fbbff);
                            case KICK -> new Color(0xffd166);
                            case GLOVE -> new Color(0x06d6a0);
                            case SHIELD -> new Color(0xcaa9ff);
                            case NONE -> MINT;
                        };
                        String code = switch (item) {
                            case EXTRA_BOMB -> "+B";
                            case FLAME -> "+F";
                            case SPEED -> "VEL";
                            case KICK -> "PAT";
                            case GLOVE -> "GUA";
                            case SHIELD -> "ESC";
                            case NONE -> "";
                        };
                        int pad = Math.max(4, size / 7);
                        plate(g, x * size + pad, y * size + pad, size - pad * 2, size - pad * 2, PANEL, badgeColor);
                        g.setFont(pixel(Math.max(11, size / 3)));
                        g.setColor(badgeColor);
                        center(g, code, x * size + size / 2, y * size + size / 2 + size / 8);
                    }
                }
            }
            g.drawImage(run.enemies.isEmpty() ? StationArt.EXIT_OPEN : StationArt.EXIT_CLOSED,
                run.exit.x() * size, run.exit.y() * size, size, size, null);
            run.flames.keySet().forEach(cell -> StationArt.flame(g, cell, size, run.flames, run.clock));
            run.bombs.forEach((cell, expiry) -> g.drawImage(
                (expiry - run.clock) / 150 % 2 == 0 ? StationArt.BOMB_FLASH : StationArt.BOMB,
                cell.x() * size, cell.y() * size, size, size, null));
            for (Enemy enemy : run.enemies) {
                Motion motion = enemyMotion.get(enemy);
                g.drawImage(enemy instanceof Enemy.Chaser ? StationArt.CHASER : StationArt.PATROL,
                    pixelAt(motion.x(animationTime), size), pixelAt(motion.y(animationTime), size), size, size, null);
            }
            int x = pixelAt(playerMotion.x(animationTime), size);
            int y = pixelAt(playerMotion.y(animationTime), size);
            g.drawImage(StationArt.PLAYER, x, y, size, size, null);
            if (run.shield || run.clock < run.protectedUntil) {
                g.setColor(run.shield ? MINT : AMBER);
                int bar = Math.max(4, size / 6);
                g.fillRect(x + 2, y + 2, bar, 2);
                g.fillRect(x + 2, y + 2, 2, bar);
                g.fillRect(x + size - bar - 2, y + size - 4, bar, 2);
                g.fillRect(x + size - 4, y + size - bar - 2, 2, bar);
            }
            g.translate(-left, -top);
            footer(g, left, top + height, width);
            g.dispose();
        }

        private int pixelAt(double tile, int size) {
            return (int) Math.round(tile * size);
        }

        private BufferedImage wallAt(int x, int y) {
            boolean side = x == 0 || x == Arena.WIDTH - 1;
            boolean rail = y == 0 || y == Arena.HEIGHT - 1;
            if (side && rail) return StationArt.FRAME_CORNER;
            if (rail && x % 5 != 0) return StationArt.FRAME_PIPE;
            return side || rail ? StationArt.FRAME : StationArt.WALL;
        }

        private void hud(Graphics2D g, int left, int top, int width) {
            String[] stats = {"Nivel " + run.level, "Vida " + run.health + "/" + run.maxHealth,
                "Bombas " + (run.capacity - run.bombs.size()) + "/" + run.capacity, "Alcance " + run.range};
            int gap = 6;
            int cardWidth = (width - gap * (stats.length - 1)) / stats.length;
            g.setFont(pixel(width < 600 ? 18 : 21));
            for (int i = 0; i < stats.length; i++) {
                int x = left + (cardWidth + gap) * i;
                int cardTop = top - 83;
                plate(g, x, cardTop, cardWidth, 45, PANEL, LINE);
                g.setColor(i == 1 && run.health == 1 ? AMBER : TEXT);
                center(g, stats[i], x + cardWidth / 2, cardTop + 29);
            }
            g.setFont(BODY.deriveFont(13f));
            g.setColor(MUTED);
            g.drawString(run.generator.toUpperCase(Locale.ROOT) + "  ·  " + run.reason, left, top - 16);
            List<String> activeBuffs = new ArrayList<>();
            if (run.shield) activeBuffs.add("Escudo");
            if (run.clock < run.speedBoostUntil) {
                long secs = Math.max(1, (run.speedBoostUntil - run.clock + 999) / 1000);
                activeBuffs.add("Vel " + secs + "s");
            }
            if (run.kickCharges > 0) activeBuffs.add("Patada x" + run.kickCharges);
            if (run.gloveCharges > 0) activeBuffs.add("Guante x" + run.gloveCharges);
            if (!activeBuffs.isEmpty()) {
                String statusText = String.join(" · ", activeBuffs);
                g.setColor(MINT);
                g.drawString(statusText, left + width - g.getFontMetrics().stringWidth(statusText), top - 16);
            }
        }

        private void footer(Graphics2D g, int left, int bottom, int width) {
            g.setFont(BODY.deriveFont(13f));
            g.setColor(TEXT);
            g.drawString("WASD o flechas: mover  ·  Espacio: bomba/lanzar", left, bottom + 26);
            String status = run.enemies.isEmpty() ? "Salida abierta" : "Enemigos: " + run.enemies.size();
            g.setFont(pixel(17));
            g.setColor(run.enemies.isEmpty() ? MINT : AMBER);
            g.drawString(status, left + width - g.getFontMetrics().stringWidth(status), bottom + 26);
        }
    }
}
