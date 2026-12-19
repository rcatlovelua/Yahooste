package com.yahoostee.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import net.minecraft.world.World;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.logging.Logger;

public class YahoosteePanel {

    private static final Logger LOGGER =
            Logger.getLogger("YahoosteePanel");

    private static final int PANEL_WIDTH = 230;
    private static final int ELEMENT_HEIGHT = 20;
    private static final int SPACING = 4;
    private static final int MARGIN_RIGHT = 6;
    private static final int MARGIN_BOTTOM = 90;

    private static final int HEADER_HEIGHT = 18;
    private static int panelOffsetX = 0;
    private static int panelOffsetY = 0;
    private static boolean dragging = false;
    private static double dragLastX;
    private static double dragLastY;


    private static final int MAX_MACROS = 5;
    private static final int FIXED_ROWS = 7;

    private static String savedCoords = "";
    private static String currentCustomText = "";

    private static final List<CustomBtn> customButtons =
            new ArrayList<>();

    private static final java.util.Set<ClickableWidget> panelWidgets =
            java.util.Collections.newSetFromMap(
                    new java.util.IdentityHashMap<>()
            );

    private static final java.util.Set<ClickableWidget> panelButtons =
            java.util.Collections.newSetFromMap(
                    new java.util.IdentityHashMap<>()
            );

    // =========================================================
    // ФОКУС
    // =========================================================

    public static boolean isPanelWidgetFocused(
            net.minecraft.client.gui.screen.Screen screen
    ) {
        var focused = screen.getFocused();

        return focused instanceof ClickableWidget widget
                && panelWidgets.contains(widget);
    }
    public static boolean isPanelWidget(ClickableWidget widget) {
        return panelWidgets.contains(widget);
    }

    public static boolean isPanelButton(ClickableWidget widget) {
        return panelButtons.contains(widget);
    }
    // =========================================================
    // ФАЙЛЫ
    // =========================================================

    private static Path getSavePath() {
        return MinecraftClient.getInstance()
                .runDirectory
                .toPath()
                .resolve("yahoostee_nether_coords.txt");
    }

    private static Path getPanelPositionPath() {
        return MinecraftClient.getInstance()
                .runDirectory.toPath()
                .resolve("yahoostee_panel_position.txt");
    }

    private static Path getMacrosPath() {
        return MinecraftClient.getInstance()
                .runDirectory
                .toPath()
                .resolve("yahoostee_macros.txt");
    }

    // =========================================================
    // ЗАГРУЗКА
    // =========================================================

    private static void loadFiles() {

        try {

            Path coordsPath = getSavePath();

            if (Files.exists(coordsPath)) {
                savedCoords =
                        Files.readString(coordsPath).trim();
            }

            Path panelPath = getPanelPositionPath();
            if (Files.exists(panelPath)) {
                String[] position = Files.readString(panelPath).trim().split(",", 2);
                if (position.length == 2) {
                    try {
                        panelOffsetX = Integer.parseInt(position[0].trim());
                        panelOffsetY = Integer.parseInt(position[1].trim());
                    } catch (NumberFormatException ignored) {
                        panelOffsetX = 0;
                        panelOffsetY = 0;
                    }
                }
            }

            customButtons.clear();

            Path macrosPath = getMacrosPath();

            if (Files.exists(macrosPath)) {

                List<String> lines =
                        Files.readAllLines(macrosPath);

                for (String line : lines) {

                    String[] parts =
                            line.split("\\|", 2);

                    if (parts.length == 2) {

                        try {

                            customButtons.add(
                                    new CustomBtn(
                                            Action.valueOf(parts[0]),
                                            parts[1]
                                    )
                            );

                        } catch (Exception ignored) {
                        }
                    }
                }
            }

        } catch (Exception e) {

            LOGGER.warning(
                    "YahoosteePanel: ошибка загрузки файлов: "
                            + e.getMessage()
            );
        }
    }

    // =========================================================
    // СОХРАНЕНИЕ
    // =========================================================

    private static void saveCoords(String coords) {

        savedCoords = coords;

        try {

            Files.writeString(
                    getSavePath(),
                    coords
            );

        } catch (Exception e) {

            LOGGER.warning(
                    "YahoosteePanel: ошибка сохранения координат: "
                            + e.getMessage()
            );
        }
    }

    private static void saveMacros() {

        try {

            List<String> lines =
                    new ArrayList<>();

            for (CustomBtn btn : customButtons) {

                lines.add(
                        btn.action.name()
                                + "|"
                                + btn.payload
                );
            }

            Files.write(
                    getMacrosPath(),
                    lines
            );

        } catch (Exception e) {

            LOGGER.warning(
                    "YahoosteePanel: ошибка сохранения макросов: "
                            + e.getMessage()
            );
        }
    }

    // =========================================================
    // РАЗМЕР
    // =========================================================

    private static int getPanelHeight() {

        int totalElements =
                FIXED_ROWS + customButtons.size();

        return totalElements * ELEMENT_HEIGHT
                + (totalElements + 1) * SPACING;
    }

    // =========================================================
    // ПЕРЕЗАГРУЗКА
    // =========================================================

    private static void reloadScreen(
            TextFieldWidget chatField
    ) {

        String currentChat =
                chatField.getText();

        MinecraftClient.getInstance()
                .setScreen(
                        new ChatScreen(
                                currentChat,
                                false
                        )
                );
    }

    // =========================================================
    // КНОПКА БЕЗ ФОКУСА
    // =========================================================

    private static ButtonWidget createButton(
        Text text,
        int x,
        int y,
        int width,
        Runnable action
) {
    ButtonWidget button = ButtonWidget.builder(
            text,
            btn -> action.run()
    ).dimensions(
            x,
            y,
            width,
            ELEMENT_HEIGHT
    ).build();

    button.setFocused(false);
    panelButtons.add(button);

    return button;
}
    

    // =========================================================
    // GUI
    // =========================================================

    public static void init(
            ChatScreen screen,
            int screenWidth,
            int screenHeight,
            Consumer<ClickableWidget> widgetAdder,
            TextFieldWidget chatField
    ) {

        loadFiles();

        panelWidgets.clear();
        panelButtons.clear();

        int panelHeight =
                getPanelHeight();

        int x = clampX(screenWidth,
                screenWidth - PANEL_WIDTH - MARGIN_RIGHT + panelOffsetX);

        int y = clampY(screenHeight, panelHeight,
                screenHeight - MARGIN_BOTTOM - panelHeight + panelOffsetY);

        int currentY =
                y + SPACING;

        int elemWidth =
                PANEL_WIDTH - SPACING * 2;

        int buttonWidth =
                (elemWidth - SPACING) / 2;

        // =====================================================
        // КАСТОМНЫЙ ТЕКСТ
        // =====================================================

        TextFieldWidget customTextField =
                new TextFieldWidget(
                        MinecraftClient.getInstance()
                                .textRenderer,
                        x + SPACING,
                        currentY,
                        elemWidth,
                        ELEMENT_HEIGHT,
                        Text.empty()
                );

        customTextField.setMaxLength(256);

        customTextField.setPlaceholder(
                Text.translatable("yahoostee.ui.custom_text")
        );

        customTextField.setText(
                currentCustomText
        );

        widgetAdder.accept(
                customTextField
        );

        panelWidgets.add(
                customTextField
        );

        currentY +=
                ELEMENT_HEIGHT + SPACING;

        // =====================================================
        // КООРДИНАТЫ
        // =====================================================

        TextFieldWidget coordsTextField =
                new TextFieldWidget(
                        MinecraftClient.getInstance()
                                .textRenderer,
                        x + SPACING,
                        currentY,
                        elemWidth,
                        ELEMENT_HEIGHT,
                        Text.empty()
                );

        coordsTextField.setMaxLength(100);

        coordsTextField.setPlaceholder(
                Text.translatable("yahoostee.ui.coords_to_send")
        );

        coordsTextField.setText(
                savedCoords
        );

        widgetAdder.accept(
                coordsTextField
        );

        panelWidgets.add(
                coordsTextField
        );

        currentY +=
                ELEMENT_HEIGHT + SPACING;

        // =====================================================
        // ЗАПИСАТЬ ПОЗИЦИЮ
        // =====================================================

        widgetAdder.accept(
                createButton(
                        Text.translatable("yahoostee.ui.save_position"),
                        x + SPACING,
                        currentY,
                        elemWidth,
                        () -> {

                            String coords =
                                    getCoords(true);

                            coordsTextField
                                    .setText(coords);

                            saveCoords(coords);
                        }
                )
        );

        currentY +=
                ELEMENT_HEIGHT + SPACING;

        // =====================================================
        // ВСТАВИТЬ КООРДИНАТЫ
        // =====================================================

        widgetAdder.accept(
                createButton(
                        Text.translatable("yahoostee.ui.paste_saved_coords"),
                        x + SPACING,
                        currentY,
                        buttonWidth,
                        () -> {

                            if (!coordsTextField
                                    .getText()
                                    .isEmpty()) {

                                chatField.write(
                                        coordsTextField
                                                .getText()
                                );
                            }
                        }
                )
        );

        // =====================================================
        // ВСТАВИТЬ ПОЗИЦИЮ
        // =====================================================

        widgetAdder.accept(
                createButton(
                        Text.translatable("yahoostee.ui.paste_position"),
                        x + SPACING
                                + buttonWidth
                                + SPACING,
                        currentY,
                        buttonWidth,
                        () -> {

                            chatField.write(
                                    getCoords(false)
                            );
                        }
                )
        );

        currentY +=
                ELEMENT_HEIGHT + SPACING;

        // =====================================================
        // ВСТАВИТЬ ТЕКСТ
        // =====================================================

        widgetAdder.accept(
                createButton(
                        Text.translatable("yahoostee.ui.paste_text_from_field"),
                        x + SPACING,
                        currentY,
                        elemWidth,
                        () -> {

                            if (!customTextField
                                    .getText()
                                    .isEmpty()) {

                                chatField.write(
                                        customTextField
                                                .getText()
                                );
                            }
                        }
                )
        );

        currentY +=
                ELEMENT_HEIGHT + SPACING;

        // =====================================================
        // РАЗДЕЛИТЕЛЬ
        // =====================================================

        widgetAdder.accept(
                createButton(
                        Text.translatable("yahoostee.ui.macros"),
                        x + SPACING,
                        currentY,
                        elemWidth,
                        () -> {}
                )
        );

        currentY +=
                ELEMENT_HEIGHT + SPACING;

        // =====================================================
        // СОЗДАНИЕ МАКРОСОВ
        // =====================================================

        int macroBtnWidth =
                (elemWidth - SPACING * 2) / 3;

        // ТЕКСТ

        widgetAdder.accept(
                createButton(
                        Text.translatable("yahoostee.ui.macro_text"),
                        x + SPACING,
                        currentY,
                        macroBtnWidth,
                        () -> {

                            if (customButtons.size()
                                    >= MAX_MACROS) {
                                return;
                            }

                            String payload =
                                    customTextField
                                            .getText();

                            if (payload.isEmpty()) {
                                payload = Text.translatable("yahoostee.ui.empty").getString();
                            }

                            customButtons.add(
                                    new CustomBtn(
                                            Action.PASTE_TEXT,
                                            payload
                                    )
                            );

                            saveMacros();

                            reloadScreen(
                                    chatField
                            );
                        }
                )
        );

        // КООРДИНАТЫ

        widgetAdder.accept(
                createButton(
                        Text.translatable("yahoostee.ui.macro_coords"),
                        x + SPACING
                                + macroBtnWidth
                                + SPACING,
                        currentY,
                        macroBtnWidth,
                        () -> {

                            if (customButtons.size()
                                    >= MAX_MACROS) {
                                return;
                            }

                            customButtons.add(
                                    new CustomBtn(
                                            Action.PASTE_COORDS,
                                            ""
                                    )
                            );

                            saveMacros();

                            reloadScreen(
                                    chatField
                            );
                        }
                )
        );

        // ПОЗИЦИЯ

        widgetAdder.accept(
                createButton(
                        Text.translatable("yahoostee.ui.macro_position"),
                        x + SPACING
                                + (macroBtnWidth
                                + SPACING) * 2,
                        currentY,
                        macroBtnWidth,
                        () -> {

                            if (customButtons.size()
                                    >= MAX_MACROS) {
                                return;
                            }

                            customButtons.add(
                                    new CustomBtn(
                                            Action.PASTE_POS,
                                            ""
                                    )
                            );

                            saveMacros();

                            reloadScreen(
                                    chatField
                            );
                        }
                )
        );

        currentY +=
                ELEMENT_HEIGHT + SPACING;

        // =====================================================
        // КАСТОМНЫЕ МАКРОСЫ
        // =====================================================

        for (int i = 0;
             i < customButtons.size();
             i++) {

            CustomBtn cb =
                    customButtons.get(i);

            int finalI = i;

            widgetAdder.accept(
                    createButton(
                            Text.literal(cb.getLabel()),
                            x + SPACING,
                            currentY,
                            elemWidth - 24,
                            () -> cb.execute(
                                    chatField
                            )
                    )
            );

            widgetAdder.accept(
                    createButton(
                            Text.literal("✕"),
                            x + SPACING
                                    + elemWidth
                                    - 24,
                            currentY,
                            20,
                            () -> {

                                customButtons
                                        .remove(finalI);

                                saveMacros();

                                reloadScreen(
                                        chatField
                                );
                            }
                    )
            );

            currentY +=
                    ELEMENT_HEIGHT + SPACING;
        }

        // =====================================================
        // ФОКУС ТОЛЬКО НА ЧАТ
        // =====================================================

        screen.setFocused(chatField);
    }

    // =========================================================
    // ФОН
    // =========================================================

    public static void drawBackground(
            DrawContext context,
            int screenWidth,
            int screenHeight
    ) {

        int panelHeight =
                getPanelHeight();

        int x = clampX(screenWidth,
                screenWidth - PANEL_WIDTH - MARGIN_RIGHT + panelOffsetX);

        int y = clampY(screenHeight, panelHeight,
                screenHeight - MARGIN_BOTTOM - panelHeight + panelOffsetY);

        context.fill(
                x,
                y,
                x + PANEL_WIDTH,
                y + panelHeight,
                0xCC0A0A0A
        );

        int borderColor =
                0xFF555555;

        context.fill(
                x,
                y,
                x + PANEL_WIDTH,
                y + 1,
                borderColor
        );

        context.fill(
                x,
                y + panelHeight - 1,
                x + PANEL_WIDTH,
                y + panelHeight,
                borderColor
        );

        context.fill(
                x,
                y,
                x + 1,
                y + panelHeight,
                borderColor
        );

        context.fill(
                x + PANEL_WIDTH - 1,
                y,
                x + PANEL_WIDTH,
                y + panelHeight,
                borderColor
        );

        context.fill(
                x + 1,
                y + 1,
                x + PANEL_WIDTH - 1,
                y + HEADER_HEIGHT,
                0xFF202820
        );

        context.drawText(MinecraftClient.getInstance().textRenderer,
                Text.literal("YAHOOSTEE  •  DRAG"),
                x + 8, y + 5, 0xFF8FE39A, false);
    }

    private static int clampX(int screenWidth, int value) {
        return Math.max(0, Math.min(value, Math.max(0, screenWidth - PANEL_WIDTH)));
    }

    private static int clampY(int screenHeight, int panelHeight, int value) {
        return Math.max(0, Math.min(value, Math.max(0, screenHeight - panelHeight)));
    }

    public static boolean mouseClicked(double mouseX, double mouseY, int button,
                                       int screenWidth, int screenHeight) {
        if (button != 0) return false;
        int panelHeight = getPanelHeight();
        int x = clampX(screenWidth,
                screenWidth - PANEL_WIDTH - MARGIN_RIGHT + panelOffsetX);
        int y = clampY(screenHeight, panelHeight,
                screenHeight - MARGIN_BOTTOM - panelHeight + panelOffsetY);
        if (mouseX < x || mouseX > x + PANEL_WIDTH
                || mouseY < y || mouseY > y + HEADER_HEIGHT) return false;
        dragging = true;
        dragLastX = mouseX;
        dragLastY = mouseY;
        return true;
    }

    public static boolean mouseDragged(double mouseX, double mouseY,
                                       int screenWidth, int screenHeight) {
        if (!dragging) return false;
        int dx = (int) Math.round(mouseX - dragLastX);
        int dy = (int) Math.round(mouseY - dragLastY);
        dragLastX = mouseX;
        dragLastY = mouseY;
        if (dx == 0 && dy == 0) return true;

        int panelHeight = getPanelHeight();
        int oldX = clampX(screenWidth,
                screenWidth - PANEL_WIDTH - MARGIN_RIGHT + panelOffsetX);
        int oldY = clampY(screenHeight, panelHeight,
                screenHeight - MARGIN_BOTTOM - panelHeight + panelOffsetY);
        int newX = clampX(screenWidth, oldX + dx);
        int newY = clampY(screenHeight, panelHeight, oldY + dy);
        dx = newX - oldX;
        dy = newY - oldY;
        panelOffsetX += dx;
        panelOffsetY += dy;

        for (ClickableWidget widget : panelWidgets) {
            widget.setPosition(widget.getX() + dx, widget.getY() + dy);
        }
        for (ClickableWidget widget : panelButtons) {
            widget.setPosition(widget.getX() + dx, widget.getY() + dy);
        }
        return true;
    }

    public static void mouseReleased() {
        if (!dragging) return;
        dragging = false;
        try {
            Files.writeString(getPanelPositionPath(), panelOffsetX + "," + panelOffsetY);
        } catch (Exception e) {
            LOGGER.warning("YahoosteePanel: ошибка сохранения позиции панели: " + e.getMessage());
        }
    }

    // =========================================================
    // КООРДИНАТЫ
    // =========================================================

    private static String getCoords(
            boolean divideIfOverworld
    ) {

        MinecraftClient client =
                MinecraftClient.getInstance();

        if (client.player == null
                || client.world == null) {

            return "0 0 0";
        }

        int x =
                client.player.getBlockX();

        int y =
                client.player.getBlockY();

        int z =
                client.player.getBlockZ();

        boolean isNether =
                client.world.getRegistryKey()
                        == World.NETHER;

        if (divideIfOverworld
                && !isNether) {

            x /= 8;
            z /= 8;
        }

        return x + " " + y + " " + z;
    }

    // =========================================================
    // МАКРОСЫ
    // =========================================================

    private enum Action {

        PASTE_TEXT(
                "Вставить текст"
        ),

        PASTE_COORDS(
                Text.translatable("yahoostee.ui.paste_saved_coords").getString()
        ),

        PASTE_POS(
                Text.translatable("yahoostee.ui.paste_position").getString()
        );

        final String displayName;

        Action(String displayName) {
            this.displayName =
                    displayName;
        }
    }

    private static class CustomBtn {

        Action action;
        String payload;

        CustomBtn(
                Action action,
                String payload
        ) {
            this.action = action;
            this.payload = payload;
        }

        String getLabel() {

            if (action ==
                    Action.PASTE_TEXT) {

                String t = payload;

                if (t.length() > 14) {
                    t = t.substring(0, 14)
                            + "...";
                }

                return Text.translatable("yahoostee.ui.macro_text_label", t).getString();
            }

            if (action ==
                    Action.PASTE_COORDS) {

                return Text.translatable("yahoostee.ui.macro_coords_label").getString();
            }

            return Text.translatable("yahoostee.ui.macro_position").getString();
        }

        void execute(
                TextFieldWidget chatField
        ) {

            switch (action) {

                case PASTE_TEXT:

                    chatField.write(
                            payload
                    );

                    break;

                case PASTE_COORDS:

                    if (!savedCoords.isEmpty()) {

                        chatField.write(
                                savedCoords
                        );
                    }

                    break;

                case PASTE_POS:

                    chatField.write(
                            getCoords(false)
                    );

                    break;
            }
        }
    }
}