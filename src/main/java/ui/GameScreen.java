package ui;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import javafx.animation.AnimationTimer;
import javafx.geometry.Bounds;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.VPos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.TextAlignment;
import td.core.GameConstants;
import td.effect.BurnEffect;
import td.effect.CurseEffect;
import td.effect.PoisonEffect;
import td.effect.SlowEffect;
import td.enemy.Enemy;
import td.enemy.Stealthy;
import td.game.GameSession;
import td.map.StageMap;
import td.tower.ElementType;
import td.tower.Tower;
import td.tower.TowerCatalog;
import td.tower.TowerStats;
import wave.EnemyType;
import wave.Stage;
import wave.WaveManager;
import wave.WaveTemplate;

/**
 * หน้าเล่นเกม: แถบบน (HUD) + แมพ (Canvas 1024x576) + แถบล่าง (shop / ข้อมูลมอนสเตอร์)
 * ตรรกะทั้งหมดอยู่ใน {@link GameSession} คลาสนี้มีหน้าที่วาดและรับเมาส์เท่านั้น
 */
public class GameScreen implements Screen {

    private static final int MAP_W = StageMap.COLS * GameConstants.TILE;   // 1024
    private static final int MAP_H = StageMap.ROWS * GameConstants.TILE;   // 576
    private static final int TILE = GameConstants.TILE;
    private static final int PANEL_H = 104;

    /** ช่องหนึ่งช่องในร้านค้า (type = null คือป้อมพื้นฐาน) */
    private record ShopItem(ElementType type, TowerStats stats, VBox node, StackPane card, Label price) {}

    private final ScreenManager sm;
    private final Stage stage;
    private final GameSession session;
    private final StageMap map;

    private final StackPane root = new StackPane();
    private final Canvas canvas = new Canvas(MAP_W, MAP_H);
    private final GraphicsContext g = canvas.getGraphicsContext2D();
    private final AnimationTimer timer;
    private long lastNanos;

    // HUD
    private final Label coinsL = Theme.label("", 20, true, Color.GOLD);
    private final Label livesL = Theme.label("", 20, true, Color.web("#ff6b6b"));
    private final Label waveL = Theme.label("", 20, true, Color.WHITE);
    private final Button waveBtn = Theme.button("");
    private final Button speedBtn = Theme.button("x1");

    // แถบล่าง
    private final List<ShopItem> shopItems = new ArrayList<>();
    private final Button sellBtn = Theme.smallButton("Sell");

    // กล่องข้อมูลป้อม (โผล่ตอนเมาส์ชี้ป้อม)
    private final VBox infoBox = new VBox(2);
    private final Label[] infoLines = new Label[5];
    private boolean shopHover;

    // สถานะการเลือก
    private boolean placing;
    private ElementType placingType;
    private int hoverSpot = -1;
    private int selectedSpot = -1;
    private int speed = 1;
    private String message = "";
    private double messageTime;
    private double clock;
    private boolean overlayShown;
    private int lastWave;
    private String waveBanner = "";
    private double waveBannerTime;
    private boolean waveBannerBoss;

    public GameScreen(ScreenManager sm, Stage stage) {
        this.sm = sm;
        this.stage = stage;
        this.session = new GameSession(stage, new Random());
        this.map = session.getMap();

        BorderPane layout = new BorderPane();
        layout.setTop(buildHud());
        sellBtn.setManaged(false);
        sellBtn.setVisible(false);
        sellBtn.setPrefSize(96, 30);
        sellBtn.resize(96, 30);
        layout.setCenter(new Pane(canvas, sellBtn));
        layout.setBottom(buildPanel());
        buildInfoBox();
        root.getChildren().addAll(layout, infoBox);
        root.setPrefSize(ScreenManager.WIDTH, ScreenManager.HEIGHT);
        root.setStyle(Theme.BG_DARK);

        canvas.setOnMouseMoved(e -> hoverSpot = map.spotIndexAt((int) (e.getX() / TILE), (int) (e.getY() / TILE)));
        canvas.setOnMouseExited(e -> hoverSpot = -1);
        canvas.setOnMouseClicked(e -> {
            if (e.getButton() == MouseButton.SECONDARY) {
                placing = false;
                selectedSpot = -1;
            } else {
                onMapClick((int) (e.getX() / TILE), (int) (e.getY() / TILE));
            }
        });

        timer = new AnimationTimer() {
            @Override public void handle(long now) {
                if (lastNanos == 0) { lastNanos = now; return; }
                double dt = Math.min(0.05, (now - lastNanos) / 1e9);
                lastNanos = now;
                tick(dt);
            }
        };
        refreshHud();
        draw();
    }

    @Override public Parent getRoot() { return root; }

    @Override public void onShow() {
        SoundManager.get().startMusic();
        lastNanos = 0;
        timer.start();
    }

    @Override public void onHide() { timer.stop(); }

    // ------------------------------------------------------------------ สร้าง UI

    private HBox buildHud() {
        Button pause = Theme.button("II  Pause");
        pause.setOnAction(e -> showPause());
        speedBtn.setOnAction(e -> {
            speed = speed == 1 ? 2 : 1;
            speedBtn.setText("x" + speed);
        });
        waveBtn.setOnAction(e -> {
            if (session.skipWait()) SoundManager.get().play("wave");
        });
        waveBtn.setPrefWidth(140);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Label stageL = Theme.label("Stage " + (stage.ordinal() + 1), 18, true, Theme.accentOf(stage).brighter());
        HBox hud = new HBox(16, pause, coinsL, livesL, waveL, spacer, stageL, waveBtn, speedBtn, Theme.soundButton());
        for (Node n : hud.getChildren()) {
            if (n instanceof Region r && r != spacer) r.setMinWidth(Region.USE_PREF_SIZE);   // กันข้อความถูกตัดเป็น ...
        }
        waveBtn.setMinWidth(175);
        hud.setAlignment(Pos.CENTER_LEFT);
        hud.setPadding(new Insets(0, 12, 0, 12));
        hud.setPrefHeight(56);
        hud.setMinHeight(56);
        hud.setStyle("-fx-background-color: #151b24;");
        return hud;
    }

    private HBox buildPanel() {
        Label shopTitle = Theme.label("shop", 26, false, Color.WHITE);
        shopTitle.setMinWidth(70);

        HBox cards = new HBox(10);
        cards.setAlignment(Pos.CENTER_LEFT);
        cards.getChildren().add(makeShopItem(null));
        // ป้อมพื้นฐาน + ป้อมของด่านก่อนหน้าที่ผ่านมาแล้ว + ป้อมของด่านปัจจุบัน
        for (int i = 0; i <= stage.ordinal(); i++) {
            cards.getChildren().add(makeShopItem(ProgressStore.elementOf(Stage.values()[i])));
        }

        sellBtn.setOnAction(e -> {
            Tower t = selectedTower();
            if (t != null && session.sell(t)) {
                SoundManager.get().play("sell");
                selectedSpot = -1;
            }
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox panel = new HBox(14, shopTitle, cards, spacer);
        panel.setAlignment(Pos.CENTER_LEFT);
        panel.setPadding(new Insets(6, 14, 6, 14));
        panel.setPrefHeight(PANEL_H);
        panel.setMinHeight(PANEL_H);
        panel.setStyle("-fx-background-color: #151b24;");
        return panel;
    }

    /** ช่องในร้านค้า: ภาพป้อมในกรอบมน + เหรียญและราคาด้านล่าง */
    private VBox makeShopItem(ElementType type) {
        TowerStats stats = type == null ? TowerCatalog.BASIC : TowerCatalog.of(type);

        Canvas icon = new Canvas(44, 44);
        GraphicsContext ig = icon.getGraphicsContext2D();
        ig.setFill(Theme.towerColor(type));
        ig.fillRoundRect(3, 3, 38, 38, 12, 12);
        ig.setStroke(Color.web("#102010"));
        ig.setLineWidth(2);
        ig.strokeRoundRect(3, 3, 38, 38, 12, 12);
        ig.setFill(Color.WHITE);
        ig.fillOval(15, 15, 14, 14);

        StackPane card = new StackPane(icon);
        card.setPrefSize(74, 56);
        card.setMinSize(74, 56);
        card.setMaxSize(74, 56);
        setCardStyle(card, false);

        Label price = Theme.label(String.valueOf(stats.price()), 16, true, Color.WHITE);
        HBox priceRow = new HBox(5, Theme.coinIcon(10), price);
        priceRow.setAlignment(Pos.CENTER);

        VBox node = new VBox(3, card, priceRow);
        node.setAlignment(Pos.CENTER);
        ShopItem item = new ShopItem(type, stats, node, card, price);
        shopItems.add(item);

        node.setOnMouseEntered(e -> {
            shopHover = true;
            Bounds b = node.localToScene(node.getBoundsInLocal());
            showInfo(stats.name(), stats.damage(), stats.cooldown(), stats.range(), stats.description(), b.getMinX());
        });
        node.setOnMouseExited(e -> {
            shopHover = false;
            infoBox.setVisible(false);
        });
        node.setOnMouseClicked(e -> {
            if (session.getState() != GameSession.State.RUNNING) return;
            if (placing && placingType == type) {
                placing = false;
            } else if (session.getPlayer().canAfford(stats.price())) {
                placing = true;
                placingType = type;
                selectedSpot = -1;
                SoundManager.get().play("click");
            } else {
                SoundManager.get().play("error");
                notifyPlayer("Not enough coins");
            }
        });
        return node;
    }

    private static void setCardStyle(StackPane card, boolean selected) {
        card.setStyle("-fx-background-color: #cbd2db; -fx-background-radius: 18; -fx-cursor: hand;"
                + (selected ? "-fx-border-color: #ffd600; -fx-border-width: 3; -fx-border-radius: 18;" : ""));
    }

    /** กล่องข้อมูลป้อมสีขาวกรอบดำ ตามแบบในสไลด์ */
    private void buildInfoBox() {
        for (int i = 0; i < infoLines.length; i++) {
            infoLines[i] = Theme.label("", 15, true, Color.BLACK);
            infoLines[i].setWrapText(true);
            infoLines[i].setMaxWidth(290);
            infoBox.getChildren().add(infoLines[i]);
        }
        infoBox.setPadding(new Insets(10, 14, 10, 14));
        infoBox.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        infoBox.setStyle("-fx-background-color: white; -fx-border-color: black; -fx-border-width: 3;");
        infoBox.setMouseTransparent(true);
        infoBox.setVisible(false);
        StackPane.setAlignment(infoBox, Pos.BOTTOM_LEFT);
    }

    private void showInfo(String name, double damage, double cooldown, double range, String description, double left) {
        infoLines[0].setText("Name : " + name);
        infoLines[1].setText(String.format("damage : %.0f", damage));
        infoLines[2].setText(String.format("time refresh : %.1f s", cooldown));
        infoLines[3].setText(String.format("radius : %.1f", range));
        infoLines[4].setText("description : " + description);
        StackPane.setMargin(infoBox, new Insets(0, 0, PANEL_H + 6, Math.max(8, Math.min(left, MAP_W - 340))));
        infoBox.setVisible(true);
    }

    private Tower selectedTower() {
        return selectedSpot < 0 ? null : session.towerAtSpot(selectedSpot);
    }

    // ------------------------------------------------------------------ game loop

    private void tick(double dt) {
        var player = session.getPlayer();
        int coinsBefore = player.getCoins();
        int livesBefore = player.getLives();

        for (int i = 0; i < speed; i++) session.update(dt);
        clock += dt;

        if (player.getCoins() > coinsBefore) SoundManager.get().play("coin", 80);
        if (player.getLives() < livesBefore) SoundManager.get().play("hurt", 200);
        int waveNow = session.getWaves().getWave();
        if (waveNow > lastWave) {
            lastWave = waveNow;
            waveBanner = waveNow == WaveTemplate.WAVE_COUNT ? "WARNING!  BOSS INCOMING!" : "WAVE " + waveNow;
            waveBannerBoss = waveNow == WaveTemplate.WAVE_COUNT;
            waveBannerTime = 3.0;
        }
        for (Tower t : session.getWorld().getTowers()) {
            if (t.getSecondsSinceShot() < 1e-9) { SoundManager.get().play("shoot", 90); break; }
        }

        if (messageTime > 0) messageTime -= dt;
        if (waveBannerTime > 0) waveBannerTime -= dt;
        refreshHud();
        draw();
        checkEnd();
    }

    private void refreshHud() {
        var player = session.getPlayer();
        WaveManager w = session.getWaves();
        coinsL.setText("● " + player.getCoins());
        livesL.setText("♥ " + player.getLives() + "/" + player.getMaxLives());
        waveL.setText("Wave " + Math.max(1, w.getWave()) + "/" + WaveTemplate.WAVE_COUNT);

        switch (w.getState()) {
            case WAITING -> {
                waveBtn.setDisable(false);
                waveBtn.setText(w.getWave() == 0
                        ? "Start"
                        : "Skip (" + (int) Math.ceil(w.getSecondsUntilNextWave()) + "s)");
            }
            case SPAWNING, CLEARING -> {
                waveBtn.setDisable(true);
                waveBtn.setText(w.isBossWave() ? "Boss wave!" : "Wave running");
            }
            case FINISHED -> {
                waveBtn.setDisable(true);
                waveBtn.setText("All waves done");
            }
        }

        // ร้านค้า: กรอบที่เลือกอยู่ + ราคาแดงถ้าเงินไม่พอ
        for (ShopItem item : shopItems) {
            boolean afford = player.canAfford(item.stats().price());
            item.price().setTextFill(afford ? Color.WHITE : Color.web("#ff8a80"));
            item.card().setOpacity(afford ? 1.0 : 0.55);
            setCardStyle(item.card(), placing && placingType == item.type());
        }

        // ปุ่มขาย (โผล่เมื่อเลือกป้อมที่วางแล้ว)
        Tower sel = selectedTower();
        sellBtn.setVisible(sel != null);
        if (sel != null) {
            sellBtn.setText("Sell +" + sel.getSellValue());
            double bx = sel.getX() + 28;
            if (bx + 96 > MAP_W) bx = sel.getX() - 28 - 96;
            double by = Math.max(2, Math.min(MAP_H - 32, sel.getY() - 15));
            sellBtn.relocate(bx, by);
        }

        // กล่องข้อมูลป้อมที่วางแล้ว (เมาส์ชี้บนแมพ)
        if (!shopHover) {
            Tower hovered = hoverSpot >= 0 ? session.towerAtSpot(hoverSpot) : null;
            if (hovered != null) {
                showInfo(hovered.getName(), hovered.getDamage(), hovered.getCooldown(), hovered.getRange(),
                        hovered.getDescription(), 14);
            } else {
                infoBox.setVisible(false);
            }
        }

    }

    private void checkEnd() {
        if (overlayShown) return;
        switch (session.getState()) {
            case WON -> {
                ProgressStore.markCleared(stage);
                SoundManager.get().play("win");
                showResult(true);
            }
            case LOST -> {
                SoundManager.get().play("lose");
                showResult(false);
            }
            default -> { }
        }
    }

    // ------------------------------------------------------------------ รับเมาส์

    private void onMapClick(int col, int row) {
        if (session.getState() != GameSession.State.RUNNING) return;
        int idx = map.spotIndexAt(col, row);
        if (idx < 0) {
            selectedSpot = -1;
            return;
        }
        if (session.towerAtSpot(idx) != null) {
            selectedSpot = idx;
            placing = false;
        } else if (placing) {
            if (session.placeAt(idx, placingType)) {
                SoundManager.get().play("place");
                placing = false;
                selectedSpot = idx;
            } else {
                SoundManager.get().play("error");
                notifyPlayer("Not enough coins");
            }
        } else {
            selectedSpot = -1;
        }
    }

    private void notifyPlayer(String text) {
        message = text;
        messageTime = 1.5;
    }

    // ------------------------------------------------------------------ วาด

    private void draw() {
        // พื้น: ขาว / ทางเดิน: ดำ / จุดวางป้อม: เขียว
        for (int r = 0; r < StageMap.ROWS; r++) {
            for (int c = 0; c < StageMap.COLS; c++) {
                if (map.isPath(c, r)) {
                    g.setFill(Theme.PATH);
                    g.fillRect(c * TILE, r * TILE, TILE, TILE);
                } else if (map.spotIndexAt(c, r) >= 0) {
                    g.setFill(Theme.SPOT);
                    g.fillRect(c * TILE, r * TILE, TILE, TILE);
                    g.setStroke(Theme.SPOT_BORDER);
                    g.setLineWidth(2);
                    g.strokeRect(c * TILE + 1, r * TILE + 1, TILE - 2, TILE - 2);
                } else {
                    g.setFill(Theme.EMPTY);
                    g.fillRect(c * TILE, r * TILE, TILE, TILE);
                    g.setStroke(Theme.GRID);
                    g.setLineWidth(1);
                    g.strokeRect(c * TILE + 0.5, r * TILE + 0.5, TILE - 1, TILE - 1);
                }
            }
        }
        g.setTextAlign(TextAlignment.CENTER);
        g.setTextBaseline(VPos.CENTER);
        int[] start = map.getStart();
        int[] base = map.getBase();
        g.setFont(Theme.font(true, 11));
        g.setFill(Color.WHITE);
        g.fillText("START", start[0] * TILE + TILE / 2.0, start[1] * TILE + 10);
        g.setFill(Color.GOLD);
        g.setFont(Theme.font(true, 34));
        g.fillText("★", base[0] * TILE + TILE / 2.0, base[1] * TILE + TILE / 2.0);

        drawHighlights();
        drawTowers();
        drawEnemies();
        drawBanner();
    }

    private void drawHighlights() {
        // วงระยะยิงของป้อมที่เลือก หรือตัวอย่างระยะตอนกำลังวาง
        Tower sel = selectedTower();
        if (sel != null) {
            rangeCircle(sel.getX(), sel.getY(), sel.getRangePixels());
            outlineCell(selectedSpot, Color.YELLOW);
        } else if (placing && hoverSpot >= 0 && session.towerAtSpot(hoverSpot) == null) {
            int[] s = map.getSpot(hoverSpot);
            TowerStats stats = placingType == null ? TowerCatalog.BASIC : TowerCatalog.of(placingType);
            rangeCircle(s[0] * TILE + TILE / 2.0, s[1] * TILE + TILE / 2.0, stats.range() * TILE);
            outlineCell(hoverSpot, Color.YELLOW);
        } else if (hoverSpot >= 0) {
            outlineCell(hoverSpot, Color.WHITE);
        }
    }

    private void rangeCircle(double x, double y, double radius) {
        g.setFill(Color.rgb(30, 144, 255, 0.20));
        g.fillOval(x - radius, y - radius, radius * 2, radius * 2);
        g.setStroke(Color.rgb(30, 144, 255, 0.8));
        g.setLineWidth(2);
        g.strokeOval(x - radius, y - radius, radius * 2, radius * 2);
    }

    private void outlineCell(int spot, Color color) {
        if (spot < 0) return;
        int[] s = map.getSpot(spot);
        g.setStroke(color);
        g.setLineWidth(3);
        g.strokeRect(s[0] * TILE + 2, s[1] * TILE + 2, TILE - 4, TILE - 4);
    }

    private void drawTowers() {
        for (Tower t : session.getWorld().getTowers()) {
            Color c = towerColor(t);
            if (t.getSecondsSinceShot() < 0.12) {
                g.setStroke(c.brighter());
                g.setLineWidth(3);
                g.strokeLine(t.getX(), t.getY(), t.getLastTargetX(), t.getLastTargetY());
            }
            g.setFill(c);
            g.fillRoundRect(t.getX() - 21, t.getY() - 21, 42, 42, 12, 12);
            g.setStroke(Color.web("#102010"));
            g.setLineWidth(2);
            g.strokeRoundRect(t.getX() - 21, t.getY() - 21, 42, 42, 12, 12);
            g.setFill(Color.WHITE);
            g.fillOval(t.getX() - 7, t.getY() - 7, 14, 14);
        }
    }

    private static Color towerColor(Tower t) {
        return switch (t.getSpriteKey()) {
            case "tower_fire" -> Theme.towerColor(ElementType.FIRE);
            case "tower_wind" -> Theme.towerColor(ElementType.WIND);
            case "tower_dark" -> Theme.towerColor(ElementType.DARK);
            case "tower_ice" -> Theme.towerColor(ElementType.ICE);
            case "tower_poison" -> Theme.towerColor(ElementType.POISON);
            default -> Theme.towerColor(null);
        };
    }

    private void drawEnemies() {
        for (Enemy e : session.getWorld().getEnemies()) {
            double r = e.isBoss() ? 26 : (e.getMaxHp() <= 40 ? 11 : (e.getMaxHp() <= 100 ? 13 : 16));
            g.setGlobalAlpha(e instanceof Stealthy ? 0.6 : 1.0);
            g.setFill(enemyColor(e));
            g.fillOval(e.getX() - r, e.getY() - r, r * 2, r * 2);
            g.setGlobalAlpha(1.0);

            // วงสีบอกสถานะ
            Color ring = null;
            if (e.hasEffect(BurnEffect.NAME)) ring = Color.ORANGE;
            else if (e.hasEffect(PoisonEffect.NAME)) ring = Color.LIMEGREEN;
            else if (e.hasEffect(CurseEffect.NAME)) ring = Color.MEDIUMORCHID;
            else if (e.hasEffect(SlowEffect.NAME)) ring = Color.DEEPSKYBLUE;
            g.setStroke(ring != null ? ring : Color.web("#202020"));
            g.setLineWidth(ring != null ? 4 : 2);
            g.strokeOval(e.getX() - r, e.getY() - r, r * 2, r * 2);

            // แถบเลือด
            double w = Math.max(28, r * 2);
            double frac = Math.max(0, e.getHp() / e.getMaxHp());
            g.setFill(Color.web("#b71c1c"));
            g.fillRect(e.getX() - w / 2, e.getY() - r - 9, w, 5);
            g.setFill(Color.web("#66bb6a"));
            g.fillRect(e.getX() - w / 2, e.getY() - r - 9, w * frac, 5);
        }
    }

    private Color enemyColor(Enemy e) {
        if (e.isBoss()) return Color.CRIMSON;
        if (e.getName().equals(stage.nameFor(EnemyType.SOLDIER))) return Color.web("#a1887f");
        if (e.getName().equals(stage.nameFor(EnemyType.RUNNER))) return Color.web("#ffb300");
        return Color.web("#ec407a");
    }

    private void drawBanner() {
        g.setTextAlign(TextAlignment.CENTER);
        g.setTextBaseline(VPos.CENTER);

        // ข้อความเล็กบนสุด: เหรียญไม่พอ / คำใบ้ตอนวางป้อม
        String top = null;
        Color topColor = Color.WHITE;
        if (messageTime > 0) {
            top = message;
            topColor = Color.web("#ff8a80");
        } else if (placing) {
            top = "Click a green tile to place  -  right-click to cancel";
        }
        if (top != null) {
            g.setFont(Theme.font(true, 20));
            double width = Math.max(220, top.length() * 11.5 + 30);
            g.setFill(Color.rgb(0, 0, 0, 0.75));
            g.fillRoundRect(MAP_W / 2.0 - width / 2, 10, width, 38, 12, 12);
            g.setFill(topColor);
            g.fillText(top, MAP_W / 2.0, 29);
        }

        // ป้ายใหญ่กลางจอตอนเริ่มเวฟใหม่ (เวฟสุดท้ายเตือนว่าบอสจะมา)
        if (waveBannerTime > 0) {
            g.setGlobalAlpha(Math.min(1.0, waveBannerTime));
            g.setFont(Theme.font(true, 44));
            double width = waveBanner.length() * 30 + 60;
            g.setFill(Color.rgb(0, 0, 0, 0.7));
            g.fillRoundRect(MAP_W / 2.0 - width / 2, MAP_H / 2.0 - 40, width, 80, 20, 20);
            g.setFill(waveBannerBoss ? Color.web("#ff5252") : Color.WHITE);
            g.fillText(waveBanner, MAP_W / 2.0, MAP_H / 2.0);
            g.setGlobalAlpha(1.0);
        }
    }

    // ------------------------------------------------------------------ หน้าต่างซ้อน

    private void showPause() {
        if (session.getState() != GameSession.State.RUNNING || overlayShown) return;
        session.pause();
        overlayShown = true;
        Button resume = Theme.button("Continue");
        Button restart = Theme.button("Restart");
        Button menu = Theme.button("Main Menu");
        StackPane overlay = overlay("PAUSED", "", resume, restart, menu);
        resume.setOnAction(e -> {
            root.getChildren().remove(overlay);
            overlayShown = false;
            session.resume();
            lastNanos = 0;
        });
        restart.setOnAction(e -> sm.startGame(stage));
        menu.setOnAction(e -> sm.showMainMenu());
        root.getChildren().add(overlay);
    }

    private void showResult(boolean won) {
        overlayShown = true;
        Button again = Theme.button("Play Again");
        Button menu = Theme.button("Main Menu");
        again.setOnAction(e -> sm.startGame(stage));
        menu.setOnAction(e -> sm.showMainMenu());

        StackPane overlay;
        if (won && stage.ordinal() + 1 < Stage.values().length) {
            Stage next = Stage.values()[stage.ordinal() + 1];
            Button nextBtn = Theme.button("Next Stage");
            nextBtn.setOnAction(e -> sm.startGame(next));
            String unlocked = TowerCatalog.of(ProgressStore.elementOf(stage)).name();
            overlay = overlay("VICTORY!", "Unlocked: " + unlocked + "  and  Stage " + (next.ordinal() + 1),
                    nextBtn, again, menu);
        } else if (won) {
            overlay = overlay("CONGRATULATIONS!", "You defended the base in all 5 stages", again, menu);
        } else {
            overlay = overlay("GAME OVER", "Your base was destroyed", again, menu);
        }
        root.getChildren().add(overlay);
    }

    private StackPane overlay(String title, String sub, Button... buttons) {
        VBox box = new VBox(14);
        box.setAlignment(Pos.CENTER);
        box.getChildren().add(Theme.label(title, 44, true, Color.WHITE));
        if (!sub.isEmpty()) box.getChildren().add(Theme.label(sub, 18, false, Color.web("#d0d8e4")));
        for (Button b : buttons) {
            b.setPrefWidth(240);
            box.getChildren().add(b);
        }
        StackPane p = new StackPane(box);
        p.setStyle("-fx-background-color: rgba(0,0,0,0.70);");
        return p;
    }
}
