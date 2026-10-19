package traffic;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;
import java.awt.event.*;

/**
 * Modern Swing GUI with a sleek card-based sidebar and 3D isometric simulation canvas.
 * Featuring start/pause/resume flow controls, interactive vehicle inspection & override
 * (deletion, lane changes, braking, speed boosts), automatic collision detection,
 * real-time incident alert banners, full-width top navigation bar, and custom vector icons.
 */
public class Main extends JFrame {

    // ── Design System Color Tokens (#583714 & #FFEB97 Theme) ──
    public static final Color COLOR_PRIMARY_BROWN = new Color(0x58, 0x37, 0x14); // #583714 Warm Espresso Brown
    public static final Color COLOR_PRIMARY_GOLD  = new Color(0xFF, 0xEB, 0x97); // #FFEB97 Warm Champagne Gold
    private static final Color BG_SIDEBAR         = new Color(24, 15, 7);         // Ultra-dark roasted espresso
    private static final Color CARD_BG            = new Color(44, 27, 12);        // Rich layered espresso card body
    private static final Color CARD_BORDER        = new Color(98, 60, 26);        // Refined amber border
    private static final Color CARD_HEADER_LINE   = new Color(72, 44, 18);        // Subtle header divider
    private static final Color ACCENT_CYAN        = new Color(0xFF, 0xEB, 0x97); // Champagne Gold Accent
    private static final Color ACCENT_BLUE        = new Color(185, 125, 48);      // Caramel Amber Accent
    private static final Color ACCENT_EMERALD     = new Color(52, 211, 153);      // Modern Emerald Green
    private static final Color ACCENT_AMBER       = new Color(251, 191, 36);      // Bright Amber
    private static final Color ACCENT_ROSE        = new Color(239, 68, 68);       // Modern Danger Rose / Crimson
    private static final Color TEXT_WHITE         = new Color(255, 248, 235);     // Cream White
    private static final Color TEXT_SLATE         = new Color(218, 190, 144);     // Warm Sand / Latte Muted
    private static final Color INPUT_BG           = new Color(30, 18, 8);         // Recessed Dark Espresso

    private static final Font FONT_HEADER  = new Font("Segoe UI", Font.BOLD, 11);
    private static final Font FONT_REGULAR = new Font("Segoe UI", Font.PLAIN, 12);
    private static final Font FONT_BOLD    = new Font("Segoe UI", Font.BOLD, 12);
    private static final Font FONT_MONO    = new Font("Consolas", Font.BOLD, 12);

    // ── Simulation State ──
    Simulation sim;
    long last = System.nanoTime();
    final Renderer3D renderer3D = new Renderer3D();
    private Vehicle selectedVehicle = null;

    // ── Widgets: Flow Controls ──
    private final JLabel lblFlowStatus;
    private final JButton btnStart, btnPause, btnResume, btnResetSim;

    // ── Widgets: Selected Vehicle Override ──
    private final JPanel selectedVehDetailsPanel;
    private final JLabel lblNoVehSelected;
    private final JLabel lblSelVehName, lblSelVehSpeed, lblSelVehPos, lblSelVehStatus;
    private final JButton btnDeleteVeh, btnLaneLeft, btnLaneRight, btnBrakeVeh, btnBoostVeh, btnCrashVeh, btnFocusVeh, btnDeselectVeh;

    // ── Widgets: Settings & Spawner ──
    private final JComboBox<String> junctionCombo;
    private final JComboBox<String> laneCombo;
    private final JComboBox<String> trafficCombo;
    private final JComboBox<String> speedCombo;
    private final JComboBox<String> pedCombo;
    private final JComboBox<String> modeCombo;
    private final JComboBox<String> vehicleTypeCombo;
    private final JComboBox<String> autoAccCombo;
    private final JCheckBox freeLeftCheck;

    // ── Widgets: Incidents & Alerts ──
    private final JLabel lblAccidentBadge;
    private final DefaultListModel<String> alertListModel;
    private final JList<String> alertList;

    // ── Widgets: Metrics ──
    private final JLabel lblVehiclesVal, lblOutVal, lblCO2Val, lblWaitVal;
    private final JLabel[] lblQueueBars;
    private final JLabel[] lblArmCounts;
    private final SimCanvas canvas;

    private static final String[] JUNCTION_NAMES = {
        "4-Way Intersection", "3-Way T-Junction", "3-Way Y-Junction",
        "Roundabout (4 Arms)", "Roundabout (5 Arms)", "5-Way Intersection"
    };
    private static final String[] LANE_NAMES = {
        "1 Lane per Arm (Single)", "2 Lanes per Arm (Dual)", "3 Lanes per Arm (Triple)"
    };
    private static final String[] TRAFFIC_NAMES = {
        "Low Density (Normal)", "Moderate Density (Medium)", "High Density (Rush Hour)"
    };
    private static final String[] SPEED_NAMES = {
        "0.5x Slow", "1.0x Normal", "1.5x Fast", "2.0x Double", "3.0x Maximum"
    };
    private static final double[] SPEED_VALUES = {0.5, 1.0, 1.5, 2.0, 3.0};
    public double simSpeed = 1.0;

    private static final String[] PED_NAMES = {
        "Off (0% Pedestrians)", "Low Crowd (35%)", "Normal Crowd (100%)", "High Crowd (200%)"
    };
    private static final String[] MODE_NAMES = {
        "Fixed Timer Cycle", "Adaptive Sensor Signal", "Eco Wave Mode"
    };
    private static final String[] VEHICLE_OPTIONS = {
        "Random Traffic Mix", "Sedan Car", "Taxi Cab", "Motorbike", "Bicycle",
        "City Bus", "Cargo Truck", "Police Cruiser", "Emergency Ambulance", "Fire Engine"
    };
    private static final String[] AUTO_ACC_OPTIONS = {
        "Auto-Accidents: Normal (25s)",
        "Auto-Accidents: Frequent (12s)",
        "Auto-Accidents: Rare (45s)",
        "Auto-Accidents: OFF (Manual Only)"
    };

    private static final int MAX_ARMS = 5;

    public Main() {
        super("Traffic Junction Simulator - Autonomous Flow, Overrides & Collision System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        sim = new Simulation(new Junction(Junction.Kind.FOUR, 1));
        canvas = new SimCanvas();
        canvas.setMinimumSize(new Dimension(500, 0));

        // ── Main Sidebar Container with Viewport Width Tracking ──
        ScrollableSidebar sidebar = new ScrollableSidebar();
        sidebar.setBackground(BG_SIDEBAR);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(14, 14, 18, 14));

        // ── BRANDING HEADER BANNER ──
        JPanel brandBanner = new JPanel(new BorderLayout(10, 0));
        brandBanner.setBackground(new Color(36, 22, 10));
        brandBanner.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(110, 70, 30), 1, true),
            BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));
        brandBanner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
        brandBanner.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblLogo = new JLabel(UiIcon.get(UiIcon.Type.JUNCTION, 20, COLOR_PRIMARY_GOLD));
        brandBanner.add(lblLogo, BorderLayout.WEST);

        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));

        JLabel lblBrandTitle = new JLabel("TRAFFIC COMMAND");
        lblBrandTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblBrandTitle.setForeground(COLOR_PRIMARY_GOLD);
        titlePanel.add(lblBrandTitle);

        JLabel lblBrandSub = new JLabel("Autonomous Junction Engine 2.0");
        lblBrandSub.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        lblBrandSub.setForeground(TEXT_SLATE);
        titlePanel.add(lblBrandSub);
        brandBanner.add(titlePanel, BorderLayout.CENTER);

        // Status pill
        JPanel liveTag = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 2));
        liveTag.setOpaque(true);
        liveTag.setBackground(new Color(24, 46, 24));
        liveTag.setBorder(BorderFactory.createLineBorder(new Color(52, 211, 153, 140), 1, true));
        JLabel dotTag = new JLabel("●");
        dotTag.setFont(new Font("Segoe UI", Font.BOLD, 8));
        dotTag.setForeground(new Color(52, 211, 153));
        liveTag.add(dotTag);
        JLabel txtTag = new JLabel("ONLINE");
        txtTag.setFont(new Font("Segoe UI", Font.BOLD, 9));
        txtTag.setForeground(new Color(209, 250, 229));
        liveTag.add(txtTag);
        brandBanner.add(liveTag, BorderLayout.EAST);

        sidebar.add(brandBanner);
        sidebar.add(Box.createVerticalStrut(12));

        // ── CARD 0: SIMULATION FLOW CONTROL ──
        JPanel cardFlow = createCard(UiIcon.Type.FLOW, "SIMULATION CONTROL", COLOR_PRIMARY_GOLD);

        // Status Row
        JPanel statusRow = new JPanel(new BorderLayout(8, 0));
        statusRow.setBackground(INPUT_BG);
        statusRow.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(CARD_BORDER, 1, true),
            BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
        statusRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));

        JLabel lblStatusLabel = new JLabel("Engine Status:", UiIcon.get(UiIcon.Type.METRICS, 14, TEXT_SLATE), SwingConstants.LEFT);
        lblStatusLabel.setFont(FONT_REGULAR);
        lblStatusLabel.setForeground(TEXT_SLATE);
        lblStatusLabel.setIconTextGap(6);
        statusRow.add(lblStatusLabel, BorderLayout.WEST);

        lblFlowStatus = new JLabel("RUNNING", UiIcon.get(UiIcon.Type.DOT, 10, ACCENT_EMERALD), SwingConstants.RIGHT);
        lblFlowStatus.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblFlowStatus.setForeground(ACCENT_EMERALD);
        lblFlowStatus.setIconTextGap(6);
        statusRow.add(lblFlowStatus, BorderLayout.EAST);
        cardFlow.add(statusRow);
        cardFlow.add(Box.createVerticalStrut(8));

        // Modern Flow Buttons Grid (Start, Pause, Resume)
        JPanel btnFlowGrid = new JPanel(new GridLayout(1, 3, 6, 0));
        btnFlowGrid.setBackground(CARD_BG);
        btnFlowGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));

        btnStart = createCompactButton("Start", UiIcon.Type.PLAY, new Color(27, 94, 32), COLOR_PRIMARY_GOLD);
        btnStart.addActionListener(e -> {
            sim.flowState = Simulation.FlowState.RUNNING;
            updateFlowStatus();
            canvas.repaint();
        });
        btnFlowGrid.add(btnStart);

        btnPause = createCompactButton("Pause", UiIcon.Type.PAUSE, new Color(141, 79, 18), TEXT_WHITE);
        btnPause.addActionListener(e -> {
            sim.flowState = Simulation.FlowState.PAUSED;
            updateFlowStatus();
            canvas.repaint();
        });
        btnFlowGrid.add(btnPause);

        btnResume = createCompactButton("Resume", UiIcon.Type.RESUME, new Color(212, 175, 55), COLOR_PRIMARY_BROWN);
        btnResume.addActionListener(e -> {
            sim.flowState = Simulation.FlowState.RUNNING;
            updateFlowStatus();
            canvas.repaint();
        });
        btnFlowGrid.add(btnResume);
        cardFlow.add(btnFlowGrid);
        cardFlow.add(Box.createVerticalStrut(6));

        btnResetSim = createStyledButton("Reset Simulation", UiIcon.Type.RESET, new Color(52, 32, 16), TEXT_WHITE);
        btnResetSim.addActionListener(e -> {
            sim.clearAllVehicles();
            selectedVehicle = null;
            renderer3D.selectedVehicle = null;
            updateSelectedVehicleUI();
            updateStats();
            canvas.repaint();
        });
        cardFlow.add(btnResetSim);
        cardFlow.add(Box.createVerticalStrut(8));

        speedCombo = createStyledCombo(SPEED_NAMES);
        speedCombo.setSelectedIndex(1);
        speedCombo.addActionListener(e -> {
            simSpeed = SPEED_VALUES[speedCombo.getSelectedIndex()];
        });
        cardFlow.add(createInputRow(UiIcon.Type.SPEED, "Sim Speed:", speedCombo));

        sidebar.add(cardFlow);
        sidebar.add(Box.createVerticalStrut(10));

        // ── CARD 1: JUNCTION & TRAFFIC FLOW ──
        JPanel card2 = createCard(UiIcon.Type.JUNCTION, "JUNCTION & TRAFFIC FLOW", COLOR_PRIMARY_GOLD);
        junctionCombo = createStyledCombo(JUNCTION_NAMES);
        junctionCombo.addActionListener(e -> switchJunction());
        card2.add(createInputRow(UiIcon.Type.JUNCTION, "Layout:", junctionCombo));
        card2.add(Box.createVerticalStrut(6));

        laneCombo = createStyledCombo(LANE_NAMES);
        laneCombo.addActionListener(e -> switchJunction());
        card2.add(createInputRow(UiIcon.Type.LANES, "Lanes:", laneCombo));
        card2.add(Box.createVerticalStrut(6));

        trafficCombo = createStyledCombo(TRAFFIC_NAMES);
        trafficCombo.addActionListener(e -> {
            int i = trafficCombo.getSelectedIndex();
            sim.rate = i == 0 ? .12 : i == 1 ? .25 : .45;
        });
        card2.add(createInputRow(UiIcon.Type.TRAFFIC, "Density:", trafficCombo));
        card2.add(Box.createVerticalStrut(6));

        pedCombo = createStyledCombo(PED_NAMES);
        pedCombo.setSelectedIndex(2);
        pedCombo.addActionListener(e -> {
            int idx = pedCombo.getSelectedIndex();
            Simulation.PedestrianDensity pd = Simulation.PedestrianDensity.values()[idx];
            sim.setPedestrianDensity(pd);
        });
        card2.add(createInputRow(UiIcon.Type.PEDESTRIAN, "Pedestrians:", pedCombo));
        card2.add(Box.createVerticalStrut(6));

        modeCombo = createStyledCombo(MODE_NAMES);
        modeCombo.setSelectedIndex(1);
        modeCombo.addActionListener(e -> sim.mode = Simulation.Mode.values()[modeCombo.getSelectedIndex()]);
        card2.add(createInputRow(UiIcon.Type.SIGNALS, "Signals:", modeCombo));
        card2.add(Box.createVerticalStrut(6));

        freeLeftCheck = createStyledCheckBox("Free Left Turn Rule (Key: L)", true);
        freeLeftCheck.addActionListener(e -> sim.j.freeLeftEnabled = freeLeftCheck.isSelected());
        card2.add(freeLeftCheck);
        sidebar.add(card2);
        sidebar.add(Box.createVerticalStrut(10));

        // ── CARD 2: VEHICLE DISPATCHER & SPAWNER ──
        JPanel card4 = createCard(UiIcon.Type.CAR, "VEHICLE DISPATCHER", COLOR_PRIMARY_GOLD);
        vehicleTypeCombo = createStyledCombo(VEHICLE_OPTIONS);
        card4.add(createInputRow(UiIcon.Type.CAR, "Vehicle:", vehicleTypeCombo));
        card4.add(Box.createVerticalStrut(6));

        JButton spawnBtn = createStyledButton("Spawn Selected Vehicle (Space)", UiIcon.Type.PLUS, ACCENT_BLUE, TEXT_WHITE);
        spawnBtn.addActionListener(e -> spawnSelectedVehicle());
        card4.add(spawnBtn);
        card4.add(Box.createVerticalStrut(8));

        // Quick Emergency Buttons Grid
        JPanel emgRow = new JPanel(new GridLayout(1, 3, 6, 0));
        emgRow.setBackground(CARD_BG);
        emgRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        emgRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnPolice = createCompactButton("Police", UiIcon.Type.POLICE, new Color(30, 58, 138), TEXT_WHITE);
        btnPolice.addActionListener(e -> sim.spawn(Vehicle.Type.POLICE));
        emgRow.add(btnPolice);

        JButton btnMedic = createCompactButton("Medic", UiIcon.Type.AMBULANCE, new Color(153, 27, 27), TEXT_WHITE);
        btnMedic.addActionListener(e -> sim.spawn(Vehicle.Type.AMBULANCE));
        emgRow.add(btnMedic);

        JButton btnFire = createCompactButton("Fire", UiIcon.Type.FIRE, new Color(185, 28, 28), TEXT_WHITE);
        btnFire.addActionListener(e -> sim.spawn(Vehicle.Type.FIRE_TRUCK));
        emgRow.add(btnFire);
        card4.add(emgRow);
        sidebar.add(card4);
        sidebar.add(Box.createVerticalStrut(10));

        // ── CARD 3: SELECTED VEHICLE MANUAL OVERRIDE ──
        JPanel cardOverride = createCard(UiIcon.Type.OVERRIDE, "SELECTED VEHICLE OVERRIDE", COLOR_PRIMARY_GOLD);

        lblNoVehSelected = new JLabel("<html><body style='width: 260px; color: #dac59c; font-size: 11px; line-height: 1.3;'>Click any moving vehicle on the 3D map to inspect telemetry, override lane, brake, nitro boost, or delete.</body></html>",
            UiIcon.get(UiIcon.Type.TARGET, 16, COLOR_PRIMARY_GOLD), SwingConstants.LEFT);
        lblNoVehSelected.setIconTextGap(8);
        lblNoVehSelected.setAlignmentX(Component.LEFT_ALIGNMENT);
        cardOverride.add(lblNoVehSelected);

        selectedVehDetailsPanel = new JPanel();
        selectedVehDetailsPanel.setLayout(new BoxLayout(selectedVehDetailsPanel, BoxLayout.Y_AXIS));
        selectedVehDetailsPanel.setBackground(CARD_BG);
        selectedVehDetailsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        selectedVehDetailsPanel.setVisible(false);

        lblSelVehName = new JLabel("Vehicle: --", UiIcon.get(UiIcon.Type.CAR, 15, COLOR_PRIMARY_GOLD), SwingConstants.LEFT);
        lblSelVehName.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblSelVehName.setForeground(COLOR_PRIMARY_GOLD);
        lblSelVehName.setIconTextGap(6);
        selectedVehDetailsPanel.add(lblSelVehName);
        selectedVehDetailsPanel.add(Box.createVerticalStrut(4));

        lblSelVehSpeed = new JLabel("Speed: 0.0 km/h", UiIcon.get(UiIcon.Type.SPEED, 13, TEXT_WHITE), SwingConstants.LEFT);
        lblSelVehSpeed.setFont(FONT_REGULAR);
        lblSelVehSpeed.setForeground(TEXT_WHITE);
        lblSelVehSpeed.setIconTextGap(6);
        selectedVehDetailsPanel.add(lblSelVehSpeed);
        selectedVehDetailsPanel.add(Box.createVerticalStrut(2));

        lblSelVehPos = new JLabel("Location: --", UiIcon.get(UiIcon.Type.LANES, 13, TEXT_SLATE), SwingConstants.LEFT);
        lblSelVehPos.setFont(FONT_REGULAR);
        lblSelVehPos.setForeground(TEXT_SLATE);
        lblSelVehPos.setIconTextGap(6);
        selectedVehDetailsPanel.add(lblSelVehPos);
        selectedVehDetailsPanel.add(Box.createVerticalStrut(2));

        lblSelVehStatus = new JLabel("Status: Normal", UiIcon.get(UiIcon.Type.SIGNALS, 13, ACCENT_AMBER), SwingConstants.LEFT);
        lblSelVehStatus.setFont(FONT_REGULAR);
        lblSelVehStatus.setForeground(ACCENT_AMBER);
        lblSelVehStatus.setIconTextGap(6);
        selectedVehDetailsPanel.add(lblSelVehStatus);
        selectedVehDetailsPanel.add(Box.createVerticalStrut(8));

        // Actions: Delete Button
        btnDeleteVeh = createStyledButton("Delete Vehicle (Manual Override)", UiIcon.Type.TRASH, ACCENT_ROSE, TEXT_WHITE);
        btnDeleteVeh.addActionListener(e -> {
            if (selectedVehicle != null) {
                sim.deleteVehicle(selectedVehicle);
                selectedVehicle = null;
                renderer3D.selectedVehicle = null;
                updateSelectedVehicleUI();
                updateStats();
                canvas.repaint();
            }
        });
        selectedVehDetailsPanel.add(btnDeleteVeh);
        selectedVehDetailsPanel.add(Box.createVerticalStrut(6));

        // Actions: Lane Change Grid
        JPanel laneRow = new JPanel(new GridLayout(1, 2, 6, 0));
        laneRow.setBackground(CARD_BG);
        laneRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));

        btnLaneLeft = createCompactButton("Lane Left", UiIcon.Type.ARROW_LEFT, ACCENT_BLUE, TEXT_WHITE);
        btnLaneLeft.addActionListener(e -> {
            if (selectedVehicle != null) {
                sim.changeVehicleLane(selectedVehicle, selectedVehicle.route.lane - 1);
                updateSelectedVehicleUI();
                canvas.repaint();
            }
        });
        laneRow.add(btnLaneLeft);

        btnLaneRight = createCompactButton("Lane Right", UiIcon.Type.ARROW_RIGHT, ACCENT_BLUE, TEXT_WHITE);
        btnLaneRight.addActionListener(e -> {
            if (selectedVehicle != null) {
                sim.changeVehicleLane(selectedVehicle, selectedVehicle.route.lane + 1);
                updateSelectedVehicleUI();
                canvas.repaint();
            }
        });
        laneRow.add(btnLaneRight);
        selectedVehDetailsPanel.add(laneRow);
        selectedVehDetailsPanel.add(Box.createVerticalStrut(6));

        // Actions: Brake / Boost Grid
        JPanel driveRow = new JPanel(new GridLayout(1, 2, 6, 0));
        driveRow.setBackground(CARD_BG);
        driveRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));

        btnBrakeVeh = createCompactButton("Emergency Halt", UiIcon.Type.STOP, new Color(141, 79, 18), COLOR_PRIMARY_GOLD);
        btnBrakeVeh.addActionListener(e -> {
            if (selectedVehicle != null) {
                sim.brakeVehicle(selectedVehicle);
                updateSelectedVehicleUI();
                canvas.repaint();
            }
        });
        driveRow.add(btnBrakeVeh);

        btnBoostVeh = createCompactButton("Nitro Boost", UiIcon.Type.BOOST, COLOR_PRIMARY_GOLD, COLOR_PRIMARY_BROWN);
        btnBoostVeh.addActionListener(e -> {
            if (selectedVehicle != null) {
                sim.boostVehicle(selectedVehicle);
                updateSelectedVehicleUI();
                canvas.repaint();
            }
        });
        driveRow.add(btnBoostVeh);
        selectedVehDetailsPanel.add(driveRow);
        selectedVehDetailsPanel.add(Box.createVerticalStrut(6));

        // Actions: Force Crash & Focus
        JPanel crashRow = new JPanel(new GridLayout(1, 2, 6, 0));
        crashRow.setBackground(CARD_BG);
        crashRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));

        btnCrashVeh = createCompactButton("Force Crash", UiIcon.Type.CRASH, new Color(185, 28, 28), TEXT_WHITE);
        btnCrashVeh.addActionListener(e -> {
            if (selectedVehicle != null) {
                sim.triggerAccident(selectedVehicle, "Manual Forced Crash");
                updateSelectedVehicleUI();
                canvas.repaint();
            }
        });
        crashRow.add(btnCrashVeh);

        btnFocusVeh = createCompactButton("Track Cam", UiIcon.Type.CAMERA, new Color(92, 54, 20), COLOR_PRIMARY_GOLD);
        btnFocusVeh.addActionListener(e -> {
            if (selectedVehicle != null) {
                renderer3D.focusOn(selectedVehicle.x, selectedVehicle.y, canvas.getWidth(), canvas.getHeight());
                canvas.repaint();
            }
        });
        crashRow.add(btnFocusVeh);
        selectedVehDetailsPanel.add(crashRow);
        selectedVehDetailsPanel.add(Box.createVerticalStrut(6));

        btnDeselectVeh = createCompactButton("Deselect Vehicle", UiIcon.Type.CLOSE, new Color(60, 36, 16), TEXT_WHITE);
        btnDeselectVeh.addActionListener(e -> {
            selectedVehicle = null;
            renderer3D.selectedVehicle = null;
            updateSelectedVehicleUI();
            canvas.repaint();
        });
        selectedVehDetailsPanel.add(btnDeselectVeh);

        cardOverride.add(selectedVehDetailsPanel);
        sidebar.add(cardOverride);
        sidebar.add(Box.createVerticalStrut(10));

        // ── CARD 4: INCIDENTS, ACCIDENTS & ALERTS ──
        JPanel card5 = createCard(UiIcon.Type.WARNING, "INCIDENTS & COLLISION MONITOR", ACCENT_ROSE);

        autoAccCombo = createStyledCombo(AUTO_ACC_OPTIONS);
        autoAccCombo.addActionListener(e -> {
            int idx = autoAccCombo.getSelectedIndex();
            if (idx == 0) { sim.autoAccidentsEnabled = true; sim.autoAccidentInterval = 25.0; }
            else if (idx == 1) { sim.autoAccidentsEnabled = true; sim.autoAccidentInterval = 12.0; }
            else if (idx == 2) { sim.autoAccidentsEnabled = true; sim.autoAccidentInterval = 45.0; }
            else { sim.autoAccidentsEnabled = false; }
        });
        card5.add(createInputRow(UiIcon.Type.WARNING, "Auto-Acc:", autoAccCombo));
        card5.add(Box.createVerticalStrut(6));

        JButton triggerAccBtn = createStyledButton("Trigger Accident / Crash (Key: X)", UiIcon.Type.CRASH, new Color(225, 29, 72), TEXT_WHITE);
        triggerAccBtn.addActionListener(e -> sim.triggerAccident());
        card5.add(triggerAccBtn);
        card5.add(Box.createVerticalStrut(8));

        lblAccidentBadge = new JLabel("Active Incidents: 0  |  Cleared: 0", UiIcon.get(UiIcon.Type.WARNING, 14, ACCENT_AMBER), SwingConstants.LEFT);
        lblAccidentBadge.setFont(FONT_REGULAR);
        lblAccidentBadge.setForeground(TEXT_SLATE);
        lblAccidentBadge.setIconTextGap(6);
        lblAccidentBadge.setAlignmentX(Component.LEFT_ALIGNMENT);
        card5.add(lblAccidentBadge);
        card5.add(Box.createVerticalStrut(8));

        // Incident Alert Feed Log
        JLabel lblLogTitle = new JLabel("INCIDENT ALERT FEED", UiIcon.get(UiIcon.Type.METRICS, 12, COLOR_PRIMARY_GOLD), SwingConstants.LEFT);
        lblLogTitle.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblLogTitle.setForeground(new Color(230, 205, 160));
        lblLogTitle.setIconTextGap(6);
        card5.add(lblLogTitle);
        card5.add(Box.createVerticalStrut(4));

        alertListModel = new DefaultListModel<>();
        alertListModel.addElement("[System] Traffic monitoring active.");
        alertList = new JList<>(alertListModel);
        alertList.setBackground(new Color(30, 18, 8));
        alertList.setForeground(new Color(255, 240, 205));
        alertList.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        alertList.setSelectionBackground(new Color(138, 92, 42));
        alertList.setFocusable(false);

        JScrollPane alertScroll = new JScrollPane(alertList);
        alertScroll.setPreferredSize(new Dimension(300, 80));
        alertScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
        alertScroll.setBorder(BorderFactory.createLineBorder(CARD_BORDER, 1));
        alertScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        card5.add(alertScroll);

        sidebar.add(card5);
        sidebar.add(Box.createVerticalStrut(10));

        // ── CARD 5: LIVE SIMULATION METRICS ──
        JPanel card6 = createCard(UiIcon.Type.METRICS, "LIVE TELEMETRY & METRICS", COLOR_PRIMARY_GOLD);
        JPanel kpiGrid = new JPanel(new GridLayout(2, 2, 8, 8));
        kpiGrid.setBackground(CARD_BG);
        kpiGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 118));
        kpiGrid.setPreferredSize(new Dimension(320, 112));
        kpiGrid.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblVehiclesVal = createKpiBox(kpiGrid, UiIcon.Type.CAR, "ACTIVE CARS", "0", ACCENT_CYAN);
        lblOutVal = createKpiBox(kpiGrid, UiIcon.Type.CHECK, "EXITED CARS", "0", ACCENT_EMERALD);
        lblWaitVal = createKpiBox(kpiGrid, UiIcon.Type.SPEED, "AVG WAIT TIME", "0.0s", ACCENT_AMBER);
        lblCO2Val = createKpiBox(kpiGrid, UiIcon.Type.WARNING, "CO2 EMISSION", "0g", ACCENT_ROSE);
        card6.add(kpiGrid);
        card6.add(Box.createVerticalStrut(12));

        JLabel qHeader = new JLabel("INCOMING QUEUES BY ARM", UiIcon.get(UiIcon.Type.LANES, 13, new Color(203, 213, 225)), SwingConstants.LEFT);
        qHeader.setFont(new Font("Segoe UI", Font.BOLD, 11));
        qHeader.setForeground(new Color(203, 213, 225));
        qHeader.setIconTextGap(6);
        qHeader.setAlignmentX(Component.LEFT_ALIGNMENT);
        card6.add(qHeader);
        card6.add(Box.createVerticalStrut(8));

        lblQueueBars = new JLabel[MAX_ARMS];
        lblArmCounts = new JLabel[MAX_ARMS];
        for (int i = 0; i < MAX_ARMS; i++) {
            JPanel row = new JPanel(new BorderLayout(8, 0));
            row.setBackground(new Color(32, 19, 8));
            row.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
            row.setPreferredSize(new Dimension(300, 24));
            row.setAlignmentX(Component.LEFT_ALIGNMENT);

            JLabel name = new JLabel("Arm " + (i + 1) + ":", UiIcon.get(UiIcon.Type.DOT, 8, COLOR_PRIMARY_GOLD), SwingConstants.LEFT);
            name.setFont(new Font("Segoe UI", Font.BOLD, 11));
            name.setForeground(new Color(230, 205, 160));
            name.setIconTextGap(5);
            name.setPreferredSize(new Dimension(72, 18));
            row.add(name, BorderLayout.WEST);

            lblQueueBars[i] = new JLabel("□□□□□");
            lblQueueBars[i].setFont(FONT_MONO);
            lblQueueBars[i].setForeground(COLOR_PRIMARY_GOLD);
            row.add(lblQueueBars[i], BorderLayout.CENTER);

            lblArmCounts[i] = new JLabel("0 cars");
            lblArmCounts[i].setFont(new Font("Segoe UI", Font.BOLD, 11));
            lblArmCounts[i].setForeground(Color.WHITE);
            lblArmCounts[i].setHorizontalAlignment(SwingConstants.RIGHT);
            lblArmCounts[i].setPreferredSize(new Dimension(64, 18));
            row.add(lblArmCounts[i], BorderLayout.EAST);

            card6.add(row);
            card6.add(Box.createVerticalStrut(4));
        }

        sidebar.add(card6);
        sidebar.add(Box.createVerticalStrut(20));

        // ── Custom Modern ScrollPane ──
        JScrollPane scrollPane = new JScrollPane(sidebar);
        scrollPane.setBorder(null);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getVerticalScrollBar().setUnitIncrement(24);
        scrollPane.getVerticalScrollBar().setBlockIncrement(96);
        scrollPane.getVerticalScrollBar().setUI(new ModernScrollBarUI());
        scrollPane.setPreferredSize(new Dimension(400, 0));
        scrollPane.setMinimumSize(new Dimension(340, 0));

        // Connect vehicle picking listener
        renderer3D.vehicleSelectListener = (v, sx, sy) -> {
            selectedVehicle = v;
            updateSelectedVehicleUI();
            if (v != null) {
                showVehicleContextMenu(v, sx, sy);
            }
        };

        // ── Resizable SplitPane ──
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, scrollPane, canvas);
        splitPane.setDividerLocation(400);
        splitPane.setDividerSize(6);
        splitPane.setContinuousLayout(true);
        splitPane.setBorder(null);
        splitPane.setBackground(BG_SIDEBAR);

        setLayout(new BorderLayout());
        add(splitPane, BorderLayout.CENTER);
        setSize(1520, 930);
        setMinimumSize(new Dimension(1100, 720));
        setLocationRelativeTo(null);

        // ── Keyboard Shortcuts Listener ──
        canvas.addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) {
                char c = Character.toLowerCase(e.getKeyChar());
                if (c == 'p') {
                    if (sim.flowState == Simulation.FlowState.RUNNING) {
                        sim.flowState = Simulation.FlowState.PAUSED;
                    } else {
                        sim.flowState = Simulation.FlowState.RUNNING;
                    }
                    updateFlowStatus();
                    canvas.repaint();
                }
                else if (e.getKeyCode() == KeyEvent.VK_DELETE && selectedVehicle != null) {
                    sim.deleteVehicle(selectedVehicle);
                    selectedVehicle = null;
                    renderer3D.selectedVehicle = null;
                    updateSelectedVehicleUI();
                    canvas.repaint();
                }
                else if (c >= '1' && c <= '6') { junctionCombo.setSelectedIndex(c - '1'); }
                else if (c == 'n') { trafficCombo.setSelectedIndex(0); }
                else if (c == 'm') { trafficCombo.setSelectedIndex(1); }
                else if (c == 'h') { trafficCombo.setSelectedIndex(2); }
                else if (c == 'f') { modeCombo.setSelectedIndex(0); }
                else if (c == 'a') { modeCombo.setSelectedIndex(1); }
                else if (c == 'e') { modeCombo.setSelectedIndex(2); }
                else if (c == 'l') { freeLeftCheck.doClick(); }
                else if (c == 'c') { renderer3D.toggleOrbit(); canvas.repaint(); }
                else if (c == 'r') { renderer3D.resetCamera(); canvas.repaint(); }
                else if (c == 'x') { triggerAccBtn.doClick(); }
                else if (c == ' ') sim.spawn(true);
            }
        });

        // ── 60 FPS Animation Timer ──
        new Timer(16, x -> {
            long n = System.nanoTime();
            double dt = Math.min(.05, (n - last) / 1e9);
            last = n;

            if (sim.flowState == Simulation.FlowState.RUNNING) {
                sim.step(dt * simSpeed);
            }
            updateStats();
            canvas.repaint();
        }).start();

        setVisible(true);
        canvas.requestFocusInWindow();
    }

    private void updateFlowStatus() {
        if (sim.flowState == Simulation.FlowState.RUNNING) {
            lblFlowStatus.setIcon(UiIcon.get(UiIcon.Type.DOT, 10, ACCENT_EMERALD));
            lblFlowStatus.setText("RUNNING");
            lblFlowStatus.setForeground(ACCENT_EMERALD);
        } else if (sim.flowState == Simulation.FlowState.PAUSED) {
            lblFlowStatus.setIcon(UiIcon.get(UiIcon.Type.PAUSE, 10, ACCENT_AMBER));
            lblFlowStatus.setText("PAUSED");
            lblFlowStatus.setForeground(ACCENT_AMBER);
        } else {
            lblFlowStatus.setIcon(UiIcon.get(UiIcon.Type.STOP, 10, TEXT_SLATE));
            lblFlowStatus.setText("STOPPED");
            lblFlowStatus.setForeground(TEXT_SLATE);
        }
    }

    private void updateSelectedVehicleUI() {
        if (selectedVehicle == null || !sim.vehicles.contains(selectedVehicle)) {
            selectedVehicle = null;
            renderer3D.selectedVehicle = null;
            selectedVehDetailsPanel.setVisible(false);
            lblNoVehSelected.setVisible(true);
        } else {
            lblNoVehSelected.setVisible(false);
            selectedVehDetailsPanel.setVisible(true);
            lblSelVehName.setText(selectedVehicle.type.label + " #" + selectedVehicle.id);
            lblSelVehSpeed.setText(String.format("Speed: %.1f km/h  (Wait: %.1fs)", selectedVehicle.getSpeedKmH(), selectedVehicle.wait));
            lblSelVehPos.setText(String.format("Arm %d  |  Lane %d of %d", selectedVehicle.route.from + 1, selectedVehicle.route.lane + 1, sim.j.laneCount));
            String status = selectedVehicle.isAccident ? "In Accident" :
                            selectedVehicle.isClearing ? "Clearing Scene" :
                            selectedVehicle.breakdown > 0 ? "Emergency Braked" :
                            selectedVehicle.boosted ? "Nitro Boosted" :
                            selectedVehicle.emergency ? "Emergency Siren" : "Normal Driving";
            lblSelVehStatus.setText("Status: " + status);
            btnLaneLeft.setEnabled(selectedVehicle.route.lane > 0);
            btnLaneRight.setEnabled(selectedVehicle.route.lane < sim.j.laneCount - 1);
        }
    }

    private void showVehicleContextMenu(Vehicle v, int screenX, int screenY) {
        if (v == null) return;
        JPopupMenu menu = new JPopupMenu();
        menu.setBackground(new Color(38, 24, 10));
        menu.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(COLOR_PRIMARY_GOLD, 1),
            BorderFactory.createEmptyBorder(4, 4, 4, 4)
        ));

        // Header
        JMenuItem header = new JMenuItem(v.type.label + " #" + v.id + " (" + v.getSpeedKmH() + " km/h)");
        header.setIcon(UiIcon.get(UiIcon.Type.CAR, 14, COLOR_PRIMARY_GOLD));
        header.setIconTextGap(6);
        header.setEnabled(false);
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setBackground(new Color(38, 24, 10));
        header.setForeground(COLOR_PRIMARY_GOLD);
        menu.add(header);
        menu.addSeparator();

        // 1. Delete Vehicle
        JMenuItem delItem = createStyledMenuItem("Delete Vehicle (Manual Override)", UiIcon.Type.TRASH, ACCENT_ROSE);
        delItem.addActionListener(e -> {
            sim.deleteVehicle(v);
            selectedVehicle = null;
            renderer3D.selectedVehicle = null;
            updateSelectedVehicleUI();
            updateStats();
            canvas.repaint();
        });
        menu.add(delItem);

        // 2. Change Lane Left / Right
        if (sim.j.laneCount > 1) {
            JMenuItem leftItem = createStyledMenuItem("Switch to Left Lane", UiIcon.Type.ARROW_LEFT, TEXT_WHITE);
            leftItem.setEnabled(v.route.lane > 0);
            leftItem.addActionListener(e -> {
                sim.changeVehicleLane(v, v.route.lane - 1);
                updateSelectedVehicleUI();
                canvas.repaint();
            });
            menu.add(leftItem);

            JMenuItem rightItem = createStyledMenuItem("Switch to Right Lane", UiIcon.Type.ARROW_RIGHT, TEXT_WHITE);
            rightItem.setEnabled(v.route.lane < sim.j.laneCount - 1);
            rightItem.addActionListener(e -> {
                sim.changeVehicleLane(v, v.route.lane + 1);
                updateSelectedVehicleUI();
                canvas.repaint();
            });
            menu.add(rightItem);
        }

        // 3. Emergency Brake
        JMenuItem brakeItem = createStyledMenuItem("Emergency Brake (Full Stop)", UiIcon.Type.STOP, ACCENT_AMBER);
        brakeItem.addActionListener(e -> {
            sim.brakeVehicle(v);
            updateSelectedVehicleUI();
            canvas.repaint();
        });
        menu.add(brakeItem);

        // 4. Nitro Boost
        JMenuItem boostItem = createStyledMenuItem("Nitro Speed Boost (+50 km/h)", UiIcon.Type.BOOST, ACCENT_EMERALD);
        boostItem.addActionListener(e -> {
            sim.boostVehicle(v);
            updateSelectedVehicleUI();
            canvas.repaint();
        });
        menu.add(boostItem);

        // 5. Force Crash
        JMenuItem crashItem = createStyledMenuItem("Force Collision / Crash", UiIcon.Type.CRASH, new Color(225, 29, 72));
        crashItem.addActionListener(e -> {
            sim.triggerAccident(v, "Manual Override Crash");
            updateSelectedVehicleUI();
            canvas.repaint();
        });
        menu.add(crashItem);

        menu.addSeparator();

        // 6. Center Camera
        JMenuItem camItem = createStyledMenuItem("Focus & Track Camera", UiIcon.Type.CAMERA, ACCENT_CYAN);
        camItem.addActionListener(e -> {
            renderer3D.focusOn(v.x, v.y, canvas.getWidth(), canvas.getHeight());
            canvas.repaint();
        });
        menu.add(camItem);

        menu.show(canvas, screenX, screenY);
    }

    private JMenuItem createStyledMenuItem(String text, UiIcon.Type iconType, Color fg) {
        JMenuItem item = new JMenuItem(text);
        if (iconType != null) {
            item.setIcon(UiIcon.get(iconType, 13, fg));
            item.setIconTextGap(6);
        }
        item.setFont(FONT_REGULAR);
        item.setForeground(fg);
        item.setBackground(new Color(48, 30, 12));
        item.setBorder(BorderFactory.createEmptyBorder(5, 8, 5, 8));
        return item;
    }

    // ── Modern Scrollable Sidebar (Constrains children to viewport width) ──
    private static class ScrollableSidebar extends JPanel implements Scrollable {
        public ScrollableSidebar() {
            super();
        }
        @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        @Override public int getScrollableUnitIncrement(Rectangle r, int orientation, int direction) { return 24; }
        @Override public int getScrollableBlockIncrement(Rectangle r, int orientation, int direction) { return 96; }
        @Override public boolean getScrollableTracksViewportWidth() { return true; }
        @Override public boolean getScrollableTracksViewportHeight() { return false; }
    }

    // ── Helper UI Factory Methods ──

    private JPanel createCard(UiIcon.Type iconType, String title, Color accent) {
        JPanel card = new JPanel();
        card.setBackground(CARD_BG);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(CARD_BORDER, 1, true),
            BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 450));

        // Modern Card Header Row
        JPanel titleRow = new JPanel(new BorderLayout(8, 0));
        titleRow.setBackground(CARD_BG);
        titleRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        titleRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));

        JPanel leftTitle = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        leftTitle.setOpaque(false);

        if (iconType != null) {
            JLabel iconLbl = new JLabel(UiIcon.get(iconType, 14, accent));
            leftTitle.add(iconLbl);
        }

        JLabel lbl = new JLabel(title);
        lbl.setFont(FONT_HEADER);
        lbl.setForeground(COLOR_PRIMARY_GOLD);
        leftTitle.add(lbl);
        titleRow.add(leftTitle, BorderLayout.WEST);

        card.add(titleRow);
        card.add(Box.createVerticalStrut(6));

        // Thin accent divider line
        JPanel divider = new JPanel();
        divider.setBackground(CARD_HEADER_LINE);
        divider.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        divider.setPreferredSize(new Dimension(300, 1));
        divider.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(divider);
        card.add(Box.createVerticalStrut(8));

        return card;
    }

    private JPanel createInputRow(UiIcon.Type iconType, String labelText, JComponent input) {
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setBackground(CARD_BG);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));

        JLabel lbl = new JLabel(labelText);
        if (iconType != null) {
            lbl.setIcon(UiIcon.get(iconType, 13, TEXT_SLATE));
            lbl.setIconTextGap(6);
        }
        lbl.setFont(FONT_REGULAR);
        lbl.setForeground(TEXT_SLATE);
        lbl.setPreferredSize(new Dimension(86, 26));
        row.add(lbl, BorderLayout.WEST);
        row.add(input, BorderLayout.CENTER);
        return row;
    }

    private JComboBox<String> createStyledCombo(String[] items) {
        JComboBox<String> cb = new JComboBox<>(items);
        cb.setBackground(INPUT_BG);
        cb.setForeground(TEXT_WHITE);
        cb.setFont(FONT_REGULAR);
        cb.setFocusable(false);
        cb.setBorder(BorderFactory.createLineBorder(CARD_BORDER, 1));
        cb.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object val, int idx, boolean isSel, boolean hasFoc) {
                JLabel l = (JLabel) super.getListCellRendererComponent(list, val, idx, isSel, hasFoc);
                l.setBorder(BorderFactory.createEmptyBorder(5, 8, 5, 8));
                l.setBackground(isSel ? new Color(138, 92, 42) : INPUT_BG);
                l.setForeground(isSel ? COLOR_PRIMARY_GOLD : TEXT_WHITE);
                l.setFont(FONT_REGULAR);
                return l;
            }
        });
        return cb;
    }

    private JCheckBox createStyledCheckBox(String text, boolean sel) {
        JCheckBox cb = new JCheckBox(text, sel);
        cb.setBackground(CARD_BG);
        cb.setForeground(TEXT_WHITE);
        cb.setFont(FONT_REGULAR);
        cb.setFocusable(false);
        cb.setAlignmentX(Component.LEFT_ALIGNMENT);
        return cb;
    }

    private JButton createStyledButton(String text, UiIcon.Type iconType, Color bg, Color fg) {
        JButton btn = new JButton(text);
        if (iconType != null) {
            btn.setIcon(UiIcon.get(iconType, 14, fg));
            btn.setIconTextGap(6);
        }
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFont(FONT_BOLD);
        btn.setFocusable(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(bg.getRed() + 25 > 255 ? 255 : bg.getRed() + 25,
                                                    bg.getGreen() + 25 > 255 ? 255 : bg.getGreen() + 25,
                                                    bg.getBlue() + 25 > 255 ? 255 : bg.getBlue() + 25), 1, true),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));

        btn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { btn.setBackground(bg.brighter()); }
            @Override public void mouseExited(MouseEvent e) { btn.setBackground(bg); }
        });
        return btn;
    }

    private JButton createCompactButton(String text, UiIcon.Type iconType, Color bg, Color fg) {
        JButton btn = new JButton(text);
        if (iconType != null) {
            btn.setIcon(UiIcon.get(iconType, 13, fg));
            btn.setIconTextGap(5);
        }
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btn.setFocusable(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(bg.getRed() + 25 > 255 ? 255 : bg.getRed() + 25,
                                                    bg.getGreen() + 25 > 255 ? 255 : bg.getGreen() + 25,
                                                    bg.getBlue() + 25 > 255 ? 255 : bg.getBlue() + 25), 1, true),
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { btn.setBackground(bg.brighter()); }
            @Override public void mouseExited(MouseEvent e) { btn.setBackground(bg); }
        });
        return btn;
    }

    private JLabel createKpiBox(JPanel parent, UiIcon.Type iconType, String title, String initialVal, Color accent) {
        JPanel box = new JPanel(new BorderLayout(0, 4));
        box.setBackground(INPUT_BG);
        box.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(2, 0, 0, 0, accent),
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(95, 60, 26), 1, true),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
            )
        ));

        JPanel topRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        topRow.setOpaque(false);
        if (iconType != null) {
            JLabel icon = new JLabel(UiIcon.get(iconType, 12, accent));
            topRow.add(icon);
        }

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 10));
        titleLbl.setForeground(new Color(230, 205, 160));
        topRow.add(titleLbl);
        box.add(topRow, BorderLayout.NORTH);

        JLabel valLbl = new JLabel(initialVal);
        valLbl.setFont(new Font("Segoe UI", Font.BOLD, 18));
        valLbl.setForeground(accent);
        box.add(valLbl, BorderLayout.CENTER);

        parent.add(box);
        return valLbl;
    }

    // ── Modern Custom ScrollBar UI ──
    private static class ModernScrollBarUI extends BasicScrollBarUI {
        @Override protected void configureScrollBarColors() {
            this.thumbColor = new Color(138, 92, 42);
            this.trackColor = BG_SIDEBAR;
        }
        @Override public Dimension getPreferredSize(JComponent c) {
            return new Dimension(8, super.getPreferredSize(c).height);
        }
        @Override protected JButton createDecreaseButton(int orientation) { return createZeroButton(); }
        @Override protected JButton createIncreaseButton(int orientation) { return createZeroButton(); }
        private JButton createZeroButton() {
            JButton b = new JButton();
            b.setPreferredSize(new Dimension(0, 0));
            b.setMinimumSize(new Dimension(0, 0));
            b.setMaximumSize(new Dimension(0, 0));
            return b;
        }
        @Override protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
            g.setColor(trackColor);
            g.fillRect(r.x, r.y, r.width, r.height);
        }
        @Override protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            if (r.isEmpty() || !scrollbar.isEnabled()) return;
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(isThumbRollover() ? COLOR_PRIMARY_GOLD : thumbColor);
            g2.fillRoundRect(r.x + 1, r.y + 2, r.width - 2, r.height - 4, 6, 6);
            g2.dispose();
        }
    }

    private void spawnSelectedVehicle() {
        int idx = vehicleTypeCombo.getSelectedIndex();
        switch (idx) {
            case 1: sim.spawn(Vehicle.Type.CAR); break;
            case 2: sim.spawn(Vehicle.Type.TAXI); break;
            case 3: sim.spawn(Vehicle.Type.BIKE); break;
            case 4: sim.spawn(Vehicle.Type.CYCLE); break;
            case 5: sim.spawn(Vehicle.Type.BUS); break;
            case 6: sim.spawn(Vehicle.Type.TRUCK); break;
            case 7: sim.spawn(Vehicle.Type.POLICE); break;
            case 8: sim.spawn(Vehicle.Type.AMBULANCE); break;
            case 9: sim.spawn(Vehicle.Type.FIRE_TRUCK); break;
            case 0:
            default:
                sim.spawn(false);
                break;
        }
    }

    private void switchJunction() {
        int index = junctionCombo.getSelectedIndex();
        int lanes = laneCombo.getSelectedIndex() + 1;
        if (index < 0 || index >= Junction.Kind.values().length) return;
        double r = sim.rate;
        Simulation.Mode m = sim.mode;
        boolean fl = sim.j.freeLeftEnabled;
        Simulation.PedestrianDensity pd = sim.pedDensity;
        Simulation.FlowState fs = sim.flowState;
        boolean aae = sim.autoAccidentsEnabled;
        double aai = sim.autoAccidentInterval;

        sim = new Simulation(new Junction(Junction.Kind.values()[index], lanes));
        sim.rate = r;
        sim.mode = m;
        sim.j.freeLeftEnabled = fl;
        sim.setPedestrianDensity(pd);
        sim.flowState = fs;
        sim.autoAccidentsEnabled = aae;
        sim.autoAccidentInterval = aai;

        selectedVehicle = null;
        renderer3D.selectedVehicle = null;
        updateSelectedVehicleUI();
    }

    private void updateStats() {
        lblVehiclesVal.setText(String.valueOf(sim.vehicles.size()));
        lblOutVal.setText(String.valueOf(sim.out));
        lblWaitVal.setText(String.format("%.1fs", sim.avgWait()));
        lblCO2Val.setText(String.format("%dg", (int) sim.co2));

        lblAccidentBadge.setText(String.format("Active Incidents: %d  |  Cleared: %d",
            sim.accidents.size(), sim.accidentsCleared));

        // Update live alert feed if changes occurred
        if (alertListModel.size() != sim.alertHistory.size()) {
            alertListModel.clear();
            for (String item : sim.alertHistory) {
                alertListModel.addElement(item);
            }
        }

        // Live telemetry refresh if a vehicle is currently selected
        if (selectedVehicle != null) {
            if (sim.vehicles.contains(selectedVehicle)) {
                lblSelVehSpeed.setText(String.format("Speed: %.1f km/h  (Wait: %.1fs)", selectedVehicle.getSpeedKmH(), selectedVehicle.wait));
                String status = selectedVehicle.isAccident ? "In Accident" :
                                selectedVehicle.isClearing ? "Clearing Scene" :
                                selectedVehicle.breakdown > 0 ? "Emergency Braked" :
                                selectedVehicle.boosted ? "Nitro Boosted" :
                                selectedVehicle.emergency ? "Emergency Siren" : "Normal Driving";
                lblSelVehStatus.setText("Status: " + status);
            } else {
                selectedVehicle = null;
                renderer3D.selectedVehicle = null;
                updateSelectedVehicleUI();
            }
        }

        int arms = sim.j.dir.length;
        for (int i = 0; i < MAX_ARMS; i++) {
            if (i < arms) {
                int q = sim.queue[i];
                int total = sim.armCount[i];
                StringBuilder sb = new StringBuilder();
                int filled = Math.min(8, q);
                for (int k = 0; k < filled; k++) sb.append("■");
                for (int k = filled; k < 8; k++) sb.append("□");
                lblQueueBars[i].setText(sb.toString());
                lblArmCounts[i].setText(total + " cars");
                lblQueueBars[i].setVisible(true);
                lblArmCounts[i].setVisible(true);
            } else {
                lblQueueBars[i].setVisible(false);
                lblArmCounts[i].setVisible(false);
            }
        }
    }

    private class SimCanvas extends JPanel {
        SimCanvas() {
            setBackground(new Color(24, 15, 7));
            setFocusable(true);
            renderer3D.attachControls(this);
        }

        @Override protected void paintComponent(Graphics g0) {
            super.paintComponent(g0);
            Graphics2D g = (Graphics2D) g0;
            renderer3D.render(g, getWidth(), getHeight(), sim);
        }
    }

    public static void main(String[] a) {
        SwingUtilities.invokeLater(Main::new);
    }
}
