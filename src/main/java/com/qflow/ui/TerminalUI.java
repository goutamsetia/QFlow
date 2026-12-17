package com.qflow.ui;

import java.util.Random;
import java.util.Scanner;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Centralized ANSI terminal UI styling, animated snowfall splash screen,
 * color themes, spinners, progress bars, cards, badges, and safe input helpers.
 */
public final class TerminalUI {

    private static final boolean COLOR_ENABLED = System.getenv("NO_COLOR") == null;
    private static final int BOX_WIDTH = 64;

    // Reset & Styles
    public static final String RESET = code("\u001B[0m");
    public static final String BOLD = code("\u001B[1m");
    public static final String DIM = code("\u001B[2m");

    // Rich 256-color Palette
    public static final String CYAN = code("\u001B[38;5;51m");
    public static final String TEAL = code("\u001B[38;5;43m");
    public static final String SKY = code("\u001B[38;5;39m");
    public static final String BLUE = code("\u001B[38;5;75m");
    public static final String PURPLE = code("\u001B[38;5;141m");
    public static final String VIOLET = code("\u001B[38;5;177m");
    public static final String MAGENTA = code("\u001B[38;5;213m");
    public static final String PINK = code("\u001B[38;5;205m");
    public static final String EMERALD = code("\u001B[38;5;84m");
    public static final String LIME = code("\u001B[38;5;118m");
    public static final String AMBER = code("\u001B[38;5;220m");
    public static final String ORANGE = code("\u001B[38;5;214m");
    public static final String CORAL = code("\u001B[38;5;203m");
    public static final String SLATE = code("\u001B[38;5;245m");
    public static final String ICE = code("\u001B[38;5;195m");
    public static final String FROST = code("\u001B[38;5;159m");
    public static final String WHITE = code("\u001B[38;5;255m");

    // Pill Backgrounds
    public static final String BG_CYAN = code("\u001B[48;5;24m");
    public static final String BG_PURPLE = code("\u001B[48;5;54m");
    public static final String BG_EMERALD = code("\u001B[48;5;22m");
    public static final String BG_AMBER = code("\u001B[48;5;94m");
    public static final String BG_CORAL = code("\u001B[48;5;88m");

    private static final String[] RAINBOW = {
        CYAN, SKY, BLUE, PURPLE, MAGENTA, PINK, ORANGE, AMBER, EMERALD, TEAL
    };

    private static final String[] OPTION_COLORS = {
        CYAN, EMERALD, AMBER, MAGENTA, SKY, PURPLE, TEAL, PINK
    };

    private static final String[] OPTION_ICONS = {
        "◆", "◈", "★", "⚡", "●", "▣", "✦", "▸"
    };

    public enum Theme {
        MAIN(SKY, CYAN, PURPLE, AMBER),
        ADMIN(PURPLE, MAGENTA, SKY, CYAN),
        CUSTOMER(TEAL, EMERALD, CYAN, AMBER),
        SERVICE(ORANGE, AMBER, CORAL, CYAN),
        TOKEN(SKY, MAGENTA, CYAN, AMBER),
        QUEUE(EMERALD, CYAN, LIME, AMBER),
        REPORTS(VIOLET, PINK, SKY, EMERALD),
        NOTIFICATIONS(CORAL, AMBER, MAGENTA, CYAN);

        final String border;
        final String title;
        final String accent;
        final String highlight;

        Theme(String border, String title, String accent, String highlight) {
            this.border = border;
            this.title = title;
            this.accent = accent;
            this.highlight = highlight;
        }
    }

    private TerminalUI() {
    }

    private static String code(String ansi) {
        return COLOR_ENABLED ? ansi : "";
    }

    public static void clearScreen() {
        if (COLOR_ENABLED) {
            System.out.print("\u001B[H\u001B[2J");
            System.out.flush();
        }
    }

    /**
     * Displays an animated snowfall splash screen with a glowing QFLOW banner
     * before starting anything, then proceeds once the user presses Enter.
     */
    public static void showSplashScreen(Scanner sc) {
        final int width = 70;
        final int height = 21;
        final int flakeCount = 34;

        String[] logo = {
            "  ██████╗  ███████╗ ██╗       ██████╗  ██╗    ██╗ ",
            " ██╔═══██╗ ██╔════╝ ██║      ██╔═══██╗ ██║    ██║ ",
            " ██║   ██║ █████╗   ██║      ██║   ██║ ██║ █╗ ██║ ",
            " ██║▄▄ ██║ ██╔══╝   ██║      ██║   ██║ ██║███╗██║ ",
            " ╚██████╔╝ ██║      ███████╗ ╚██████╔╝ ╚███╔███╔╝ ",
            "  ╚══▀▀═╝  ╚═╝      ╚══════╝  ╚═════╝   ╚══╝╚══╝  "
        };

        String[] aurora = {
            code("\u001B[38;5;51m"),
            code("\u001B[38;5;45m"),
            code("\u001B[38;5;39m"),
            code("\u001B[38;5;75m"),
            code("\u001B[38;5;141m"),
            code("\u001B[38;5;177m"),
            code("\u001B[38;5;213m"),
            code("\u001B[38;5;159m")
        };

        char[] flakeChars = {'*', '✦', '✧', '•', '·', '°'};
        String[] flakeColors = {WHITE, ICE, FROST, CYAN, VIOLET, SKY};

        Random rng = new Random(42);
        double[] fx = new double[flakeCount];
        double[] fy = new double[flakeCount];
        double[] speed = new double[flakeCount];
        double[] phase = new double[flakeCount];
        int[] fType = new int[flakeCount];

        for (int i = 0; i < flakeCount; i++) {
            fx[i] = rng.nextDouble() * width;
            fy[i] = rng.nextDouble() * height;
            speed[i] = 0.35 + rng.nextDouble() * 0.55;
            phase[i] = rng.nextDouble() * Math.PI * 2;
            fType[i] = rng.nextInt(flakeChars.length);
        }

        AtomicBoolean enterPressed = new AtomicBoolean(false);
        Thread inputThread = new Thread(() -> {
            try {
                if (sc.hasNextLine()) {
                    sc.nextLine();
                }
            } catch (Exception ignored) {
            } finally {
                enterPressed.set(true);
            }
        }, "qflow-splash-input");
        inputThread.setDaemon(true);
        inputThread.start();

        if (COLOR_ENABLED) {
            System.out.print("\u001B[?25l");
            clearScreen();
        }

        SoundEffects.playStartupChime();

        int tick = 0;
        try {
            do {
                char[][] grid = new char[height][width];
                String[][] colorGrid = new String[height][width];

                for (int r = 0; r < height; r++) {
                    for (int c = 0; c < width; c++) {
                        grid[r][c] = ' ';
                        colorGrid[r][c] = "";
                    }
                }

                // Populate snowfall particles
                for (int i = 0; i < flakeCount; i++) {
                    int r = ((int) Math.floor(fy[i])) % height;
                    if (r < 0) r += height;
                    int c = ((int) Math.floor(fx[i] + Math.sin(tick * 0.22 + phase[i]) * 1.4)) % width;
                    if (c < 0) c += width;
                    grid[r][c] = flakeChars[fType[i]];
                    colorGrid[r][c] = flakeColors[fType[i]];

                    fy[i] = (fy[i] + speed[i]) % height;
                    fx[i] = (fx[i] + 0.12) % width;
                }

                // Inner QFLOW card coordinates (centered inside snowy sky)
                int cardW = 56;
                int cardLeft = (width - cardW) / 2; // 7
                int cardRight = cardLeft + cardW - 1;
                int cardTop = 3;
                int cardBottom = 16;

                // Clear interior of card so QFLOW logo is crisp over the snowfall
                for (int r = cardTop; r <= cardBottom; r++) {
                    for (int c = cardLeft; c <= cardRight; c++) {
                        grid[r][c] = ' ';
                        colorGrid[r][c] = "";
                    }
                }

                // Card borders with live shifting border color
                String cardBorderColor = aurora[tick % aurora.length];
                grid[cardTop][cardLeft] = '╔';
                grid[cardTop][cardRight] = '╗';
                grid[cardBottom][cardLeft] = '╚';
                grid[cardBottom][cardRight] = '╝';
                colorGrid[cardTop][cardLeft] = cardBorderColor;
                colorGrid[cardTop][cardRight] = cardBorderColor;
                colorGrid[cardBottom][cardLeft] = cardBorderColor;
                colorGrid[cardBottom][cardRight] = cardBorderColor;

                for (int c = cardLeft + 1; c < cardRight; c++) {
                    String edgeColor = aurora[(tick + c / 6) % aurora.length];
                    grid[cardTop][c] = '═';
                    grid[cardBottom][c] = '═';
                    colorGrid[cardTop][c] = edgeColor;
                    colorGrid[cardBottom][c] = edgeColor;
                }
                for (int r = cardTop + 1; r < cardBottom; r++) {
                    String sideColor = aurora[(tick + r) % aurora.length];
                    grid[r][cardLeft] = '║';
                    grid[r][cardRight] = '║';
                    colorGrid[r][cardLeft] = sideColor;
                    colorGrid[r][cardRight] = sideColor;
                }

                // Place QFLOW logo inside card (rows 5..10)
                for (int i = 0; i < logo.length; i++) {
                    int row = cardTop + 2 + i;
                    String line = logo[i];
                    String lineColor = aurora[(i + tick / 2) % aurora.length] + BOLD;
                    int startCol = cardLeft + 2;
                    for (int j = 0; j < line.length() && startCol + j < cardRight; j++) {
                        grid[row][startCol + j] = line.charAt(j);
                        colorGrid[row][startCol + j] = lineColor;
                    }
                }

                // Subtitle & feature bar inside card
                String subtitle = "SMART QUEUE MANAGEMENT SYSTEM";
                placeText(grid, colorGrid, cardTop + 9, cardLeft + (cardW - subtitle.length()) / 2, subtitle, AMBER + BOLD);

                String tagline = "Priority Routing  •  Live Counters  •  Analytics";
                placeText(grid, colorGrid, cardTop + 10, cardLeft + (cardW - tagline.length()) / 2, tagline, FROST);

                String badges = "◆ Customers   ◆ Services   ◆ Tokens   ◆ Reports";
                placeText(grid, colorGrid, cardTop + 12, cardLeft + (cardW - badges.length()) / 2, badges, EMERALD + BOLD);

                // Snowdrift footer row inside canvas
                for (int c = 0; c < width; c++) {
                    if (grid[height - 1][c] == ' ') {
                        grid[height - 1][c] = (c % 5 == 0) ? '*' : ((c % 2 == 0) ? '▁' : '▂');
                        colorGrid[height - 1][c] = (c % 5 == 0) ? WHITE : FROST;
                    }
                }

                // Build frame string in one buffer for zero-flicker output
                StringBuilder frame = new StringBuilder(4096);
                if (COLOR_ENABLED) {
                    frame.append("\u001B[H");
                }
                frame.append("\n");
                frame.append("  ").append(SKY).append("╔");
                for (int c = 0; c < width; c++) {
                    frame.append(aurora[(c / 7 + tick) % aurora.length]).append("═");
                }
                frame.append(SKY).append("╗").append(RESET).append("\n");

                for (int r = 0; r < height; r++) {
                    String side = aurora[(r + tick) % aurora.length];
                    frame.append("  ").append(side).append("║").append(RESET);
                    String lastColor = "";
                    for (int c = 0; c < width; c++) {
                        String colColor = colorGrid[r][c];
                        if (!colColor.equals(lastColor)) {
                            frame.append(RESET).append(colColor);
                            lastColor = colColor;
                        }
                        frame.append(grid[r][c]);
                    }
                    frame.append(RESET).append(side).append("║").append(RESET).append("\n");
                }

                frame.append("  ").append(PURPLE).append("╚");
                for (int c = 0; c < width; c++) {
                    frame.append(aurora[(c / 7 + tick + 3) % aurora.length]).append("═");
                }
                frame.append(PURPLE).append("╝").append(RESET).append("\n\n");

                String arrowColor = (tick % 2 == 0) ? EMERALD : CYAN;
                String keyColor = (tick % 2 == 0) ? AMBER : MAGENTA;
                frame.append("  ").append(arrowColor).append(BOLD).append("▶ ")
                     .append(WHITE).append("Snowfall Active  •  Press ")
                     .append(keyColor).append(BOLD).append("[ENTER]")
                     .append(WHITE).append(" to start QFlow... ").append(RESET);

                System.out.print(frame.toString());
                System.out.flush();

                if (enterPressed.get()) {
                    break;
                }

                tick++;
                try {
                    Thread.sleep(95);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            } while (!enterPressed.get());
        } finally {
            if (COLOR_ENABLED) {
                System.out.print("\u001B[?25h");
                System.out.flush();
            }
        }

        System.out.println();
        SoundEffects.playLaunchChime();
        showProgressBar("Launching QFlow System", 360);
        clearScreen();
    }

    private static void placeText(char[][] grid, String[][] colorGrid, int row, int col, String text, String color) {
        if (row < 0 || row >= grid.length) {
            return;
        }
        for (int i = 0; i < text.length(); i++) {
            int c = col + i;
            if (c >= 0 && c < grid[row].length) {
                grid[row][c] = text.charAt(i);
                colorGrid[row][c] = color;
            }
        }
    }

    public static void printHeader(String title, String subtitle) {
        printHeader(Theme.MAIN, title, subtitle);
    }

    public static void printHeader(Theme theme, String title, String subtitle) {
        System.out.println();
        System.out.println("  " + theme.border + "╔" + buildGradientBar(BOX_WIDTH, '═', theme) + theme.border + "╗" + RESET);
        System.out.println("  " + theme.border + "║" + theme.title + BOLD + centerText("✦  " + title + "  ✦", BOX_WIDTH) + RESET + theme.border + "║" + RESET);
        if (subtitle != null && !subtitle.isEmpty()) {
            System.out.println("  " + theme.border + "║" + theme.highlight + centerText(subtitle, BOX_WIDTH) + RESET + theme.border + "║" + RESET);
        }
        System.out.println("  " + theme.border + "╚" + buildGradientBar(BOX_WIDTH, '═', theme) + theme.border + "╝" + RESET);
    }

    public static void printCompactBanner() {
        System.out.println();
        System.out.println(
            "  " + BG_CYAN + WHITE + BOLD + "  QFLOW  " + RESET + " "
            + BG_PURPLE + MAGENTA + BOLD + " LIVE " + RESET + " "
            + BG_EMERALD + EMERALD + BOLD + " ONLINE " + RESET + "  "
            + AMBER + BOLD + "Smart Queue Management System" + RESET
        );
        printGradientDivider();
    }

    public static void printGradientDivider() {
        System.out.print("  ");
        for (int i = 0; i < BOX_WIDTH + 2; i++) {
            System.out.print(RAINBOW[(i / 6) % RAINBOW.length] + "━");
        }
        System.out.println(RESET);
    }

    public static void printSection(String title) {
        printSection(Theme.MAIN, title);
    }

    public static void printSection(Theme theme, String title) {
        String label = " ◆ " + title + " ";
        int remaining = Math.max(4, BOX_WIDTH - label.length() - 2);
        System.out.println();
        System.out.println("  " + theme.accent + "┌─" + BOLD + theme.title + label + RESET + theme.accent + "─".repeat(remaining) + "┐" + RESET);
    }

    public static void printMenuLead(String lead) {
        System.out.println();
        System.out.println("  " + FROST + "▸ " + lead + RESET);
        System.out.println();
    }

    public static void printMenuOption(int number, String label) {
        if (number == 0) {
            System.out.println("    " + CORAL + BOLD + "[0]" + RESET + "  " + CORAL + "↩ " + label + RESET);
        } else {
            String color = OPTION_COLORS[(number - 1) % OPTION_COLORS.length];
            String icon = OPTION_ICONS[(number - 1) % OPTION_ICONS.length];
            System.out.println("    " + color + BOLD + "[" + number + "]" + RESET + "  " + color + icon + " " + WHITE + label + RESET);
        }
    }

    public static void printMenuOption(int number, String label, String hint) {
        if (number == 0) {
            System.out.println("    " + CORAL + BOLD + "[0]" + RESET + "  " + CORAL + "↩ " + label + RESET);
        } else {
            String color = OPTION_COLORS[(number - 1) % OPTION_COLORS.length];
            String icon = OPTION_ICONS[(number - 1) % OPTION_ICONS.length];
            System.out.printf(
                "    %s[%d]%s  %s%s%s %s%-26s%s %s%s%s%n",
                color + BOLD, number, RESET,
                color, icon, RESET,
                WHITE + BOLD, label, RESET,
                FROST, hint, RESET
            );
        }
    }

    public static void printMenuDivider() {
        System.out.println();
        printGradientDivider();
    }

    public static void printCardHeader(String title) {
        printCardHeader(Theme.MAIN, title);
    }

    public static void printCardHeader(Theme theme, String title) {
        String label = " ★ " + title + " ";
        int remaining = Math.max(4, BOX_WIDTH - label.length() - 2);
        System.out.println();
        System.out.println("  " + theme.border + "┌─" + theme.highlight + BOLD + label + RESET + theme.border + "─".repeat(remaining) + "┐" + RESET);
    }

    public static void printCardSeparator() {
        System.out.println("  " + PURPLE + "├" + "─".repeat(BOX_WIDTH) + "┤" + RESET);
    }

    public static void printCardFooter() {
        System.out.println("  " + SKY + "└" + "─".repeat(BOX_WIDTH) + "┘" + RESET);
    }

    public static void printField(String label, Object value) {
        String val = value == null ? SLATE + "-" + RESET : String.valueOf(value);
        System.out.printf("  %s│%s  %s%-18s%s %s:%s %s%s%s%n",
                SKY, RESET,
                CYAN + BOLD, label, RESET,
                PURPLE, RESET,
                WHITE, val, RESET);
    }

    public static void printRawLine(String text) {
        System.out.println("  " + SKY + "│" + RESET + "  " + text);
    }

    public static void printSuccess(String message) {
        printSuccess(message, false);
    }

    public static void printSuccess(String message, boolean fanfare) {
        if (fanfare) {
            SoundEffects.playSuccessChime();
        } else {
            SoundEffects.playCoinBlip();
        }
        System.out.println("\n  " + BG_EMERALD + EMERALD + BOLD + " ✓ " + RESET + " " + EMERALD + BOLD + message + RESET);
    }

    public static void printError(String message) {
        SoundEffects.playErrorBuzz();
        System.out.println("\n  " + BG_CORAL + CORAL + BOLD + " ✗ " + RESET + " " + CORAL + BOLD + message + RESET);
    }

    public static void printWarning(String message) {
        SoundEffects.playWarningBlip();
        System.out.println("\n  " + BG_AMBER + AMBER + BOLD + " ▲ " + RESET + " " + AMBER + BOLD + message + RESET);
    }

    public static void printInfo(String message) {
        System.out.println("  " + CYAN + "✦ " + FROST + message + RESET);
    }

    public static void showSpinner(String message, int durationMs) {
        if (!COLOR_ENABLED || durationMs <= 0) {
            printInfo(message);
            return;
        }
        String[] frames = {"⠋", "⠙", "⠹", "⠸", "⠼", "⠴", "⠦", "⠧", "⠇", "⠏"};
        int steps = Math.max(4, durationMs / 55);
        System.out.println();
        for (int i = 0; i < steps; i++) {
            String color = RAINBOW[i % RAINBOW.length];
            System.out.print("\r  " + color + BOLD + frames[i % frames.length] + " " + FROST + message + "..." + RESET);
            System.out.flush();
            try {
                Thread.sleep(55);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        System.out.print("\r  " + EMERALD + BOLD + "✓ " + WHITE + message + " — Ready!          " + RESET + "\n");
        System.out.flush();
    }

    public static void showProgressBar(String label, int durationMs) {
        if (!COLOR_ENABLED || durationMs <= 0) {
            printSuccess(label);
            return;
        }
        int totalBlocks = 24;
        int sleepPerStep = Math.max(10, durationMs / totalBlocks);
        System.out.println();
        for (int i = 0; i <= totalBlocks; i++) {
            StringBuilder bar = new StringBuilder();
            bar.append("\r  ").append(CYAN).append(BOLD).append("⚡ ").append(WHITE).append(label).append("  ").append(SLATE).append("[");
            for (int b = 0; b < totalBlocks; b++) {
                if (b < i) {
                    bar.append(RAINBOW[(b * RAINBOW.length) / totalBlocks]).append("█");
                } else {
                    bar.append(SLATE).append("░");
                }
            }
            int pct = (i * 100) / totalBlocks;
            bar.append(SLATE).append("] ").append(EMERALD).append(BOLD).append(pct).append("%").append(RESET);
            System.out.print(bar);
            System.out.flush();
            if (i < totalBlocks) {
                try {
                    Thread.sleep(sleepPerStep);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
        System.out.println();
    }

    public static String formatStatus(String status) {
        if (status == null) {
            return SLATE + "-" + RESET;
        }
        String upper = status.trim().toUpperCase();
        switch (upper) {
            case "WAITING":
                return BG_AMBER + AMBER + BOLD + " " + upper + " " + RESET;
            case "SERVING":
                return BG_CYAN + CYAN + BOLD + " " + upper + " " + RESET;
            case "COMPLETED":
            case "ACTIVE":
            case "SUCCESS":
            case "READ":
                return BG_EMERALD + EMERALD + BOLD + " " + status.trim().toUpperCase() + " " + RESET;
            case "CANCELLED":
            case "INACTIVE":
            case "ALERT":
                return BG_CORAL + CORAL + BOLD + " " + status.trim().toUpperCase() + " " + RESET;
            case "WARNING":
            case "UNREAD":
                return BG_AMBER + AMBER + BOLD + " " + status.trim().toUpperCase() + " " + RESET;
            default:
                return WHITE + status + RESET;
        }
    }

    public static String formatPriority(String priority) {
        if (priority == null) {
            return SLATE + "-" + RESET;
        }
        String upper = priority.trim().toUpperCase();
        switch (upper) {
            case "EMERGENCY":
                return BG_CORAL + CORAL + BOLD + " ⚡ " + upper + " " + RESET;
            case "SENIOR":
                return BG_PURPLE + MAGENTA + BOLD + " ★ " + upper + " " + RESET;
            case "NORMAL":
                return BG_CYAN + CYAN + BOLD + " ◆ " + upper + " " + RESET;
            default:
                return WHITE + priority + RESET;
        }
    }

    public static int readInt(Scanner sc, String prompt) {
        while (true) {
            SoundEffects.playPromptTick();
            System.out.print("  " + AMBER + BOLD + "❯ " + CYAN + prompt + RESET);
            if (!sc.hasNextLine()) {
                return 0;
            }
            String line = sc.nextLine().trim();
            try {
                int value = Integer.parseInt(line);
                SoundEffects.playInputConfirm();
                return value;
            } catch (NumberFormatException e) {
                SoundEffects.playErrorBuzz();
                System.out.println("  " + CORAL + BOLD + "✗ Please enter a valid number." + RESET);
            }
        }
    }

    public static String readLine(Scanner sc, String prompt) {
        SoundEffects.playPromptTick();
        System.out.print("  " + MAGENTA + BOLD + "▸ " + CYAN + prompt + RESET);
        if (!sc.hasNextLine()) {
            return "";
        }
        String input = sc.nextLine();
        SoundEffects.playInputConfirm();
        return input;
    }

    public static void printGoodbye() {
        System.out.println();
        System.out.println("  " + PURPLE + "╔" + buildGradientBar(BOX_WIDTH, '═', Theme.ADMIN) + PURPLE + "╗" + RESET);
        System.out.println("  " + PURPLE + "║" + FROST + centerText("✦   *   ✧   •   ·   *   ✦   ✧   •   ·   ✦", BOX_WIDTH) + RESET + PURPLE + "║" + RESET);
        System.out.println("  " + PURPLE + "║" + CYAN + BOLD + centerText("THANK YOU FOR USING QFLOW", BOX_WIDTH) + RESET + PURPLE + "║" + RESET);
        System.out.println("  " + PURPLE + "║" + AMBER + centerText("Have a wonderful day! Goodbye & see you again.", BOX_WIDTH) + RESET + PURPLE + "║" + RESET);
        System.out.println("  " + PURPLE + "║" + FROST + centerText("✦   *   ✧   •   ·   *   ✦   ✧   •   ·   ✦", BOX_WIDTH) + RESET + PURPLE + "║" + RESET);
        System.out.println("  " + PURPLE + "╚" + buildGradientBar(BOX_WIDTH, '═', Theme.ADMIN) + PURPLE + "╝" + RESET);
        System.out.println();
        SoundEffects.playGoodbyeChime();
    }

    private static String buildGradientBar(int length, char ch, Theme theme) {
        if (!COLOR_ENABLED) {
            return String.valueOf(ch).repeat(length);
        }
        String[] palette = {theme.border, theme.accent, theme.title, theme.highlight};
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append(palette[(i / 8) % palette.length]).append(ch);
        }
        return sb.toString();
    }

    private static String centerText(String text, int width) {
        if (text.length() >= width) {
            return text.substring(0, width);
        }
        int left = (width - text.length()) / 2;
        int right = width - text.length() - left;
        return " ".repeat(left) + text + " ".repeat(right);
    }
}
