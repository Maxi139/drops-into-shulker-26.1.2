package de.onebacon.dropsintoshulker.client;

import de.onebacon.dropsintoshulker.DropsIntoShulkerConfig;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public final class DropsIntoShulkerConfigScreen extends Screen {

    private final Screen parent;

    private EditBox thresholdField;
    private EditBox filterField;
    private EditBox colorField;
    private Button displayModeButton;
    private Button soundButton;
    private Button pickupHintButton;
    private Button blockedHintButton;
    private Button filterModeButton;
    private Button onlyWhenFullButton;
    private Button onlyNamedButton;
    private Button autoInsertButton;
    private Button saveButton;

    private DropsIntoShulkerConfig.NotificationDisplayMode notificationDisplayMode;
    private DropsIntoShulkerConfig.ItemFilterMode filterMode;
    private DropsIntoShulkerConfig.PickupHintMode pickupHintMode;
    private boolean soundEnabled;
    private boolean blockedHintEnabled;
    private boolean onlyWhenInventoryFull;
    private boolean onlyNamedShulkers;
    private boolean autoInsertEnabled;
    private Component validationMessage = CommonComponents.EMPTY;
    private boolean inputValid;

    public DropsIntoShulkerConfigScreen(Screen parent) {
        super(Component.translatable("screen.drops-into-shulker.config.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        this.notificationDisplayMode = DropsIntoShulkerConfig.getNotificationDisplayMode();
        this.filterMode = DropsIntoShulkerConfig.getFilterMode();
        this.pickupHintMode = DropsIntoShulkerConfig.getPickupHintMode();
        this.soundEnabled = DropsIntoShulkerConfig.isSoundEnabled();
        this.blockedHintEnabled = DropsIntoShulkerConfig.isBlockedHintEnabled();
        this.onlyWhenInventoryFull = DropsIntoShulkerConfig.isOnlyWhenInventoryFull();
        this.onlyNamedShulkers = DropsIntoShulkerConfig.isOnlyNamedShulkers();
        this.autoInsertEnabled = DropsIntoShulkerConfig.isAutoInsertEnabled();

        int centerX = this.width / 2;
        int leftColumnX = centerX - 155;
        int rightColumnX = centerX + 5;
        int halfWidth = 150;

        this.thresholdField = this.addRenderableWidget(new EditBox(
            this.font,
            centerX - 110,
            72,
            220,
            20,
            Component.translatable("screen.drops-into-shulker.config.thresholds")
        ));
        this.thresholdField.setMaxLength(256);
        this.thresholdField.setHint(Component.translatable("screen.drops-into-shulker.config.thresholds_hint"));
        this.thresholdField.setValue(DropsIntoShulkerConfig.formatThresholds(DropsIntoShulkerConfig.getNotificationThresholds()));
        this.thresholdField.setResponder(value -> this.validateInputs());

        this.addRenderableWidget(Button.builder(Component.translatable("screen.drops-into-shulker.config.preset_quarters"), button -> {
            this.thresholdField.setValue("25, 50, 75, 100");
            this.validateInputs();
        }).bounds(centerX - 154, 98, 74, 20).build());
        this.addRenderableWidget(Button.builder(Component.translatable("screen.drops-into-shulker.config.preset_tens"), button -> {
            this.thresholdField.setValue("10, 20, 30, 40, 50, 60, 70, 80, 90, 100");
            this.validateInputs();
        }).bounds(centerX - 78, 98, 74, 20).build());
        this.addRenderableWidget(Button.builder(Component.translatable("screen.drops-into-shulker.config.preset_full"), button -> {
            this.thresholdField.setValue("100");
            this.validateInputs();
        }).bounds(centerX - 2, 98, 74, 20).build());
        this.addRenderableWidget(Button.builder(Component.translatable("screen.drops-into-shulker.config.preset_off"), button -> {
            this.thresholdField.setValue("");
            this.validateInputs();
        }).bounds(centerX + 74, 98, 74, 20).build());

        this.displayModeButton = this.addRenderableWidget(Button.builder(CommonComponents.EMPTY, button -> {
            this.notificationDisplayMode = this.notificationDisplayMode.next();
            this.refreshButtonMessages();
        }).bounds(leftColumnX, 126, halfWidth, 20).build());
        this.soundButton = this.addRenderableWidget(Button.builder(CommonComponents.EMPTY, button -> {
            this.soundEnabled = !this.soundEnabled;
            this.refreshButtonMessages();
        }).bounds(rightColumnX, 126, halfWidth, 20).build());
        this.pickupHintButton = this.addRenderableWidget(Button.builder(CommonComponents.EMPTY, button -> {
            this.pickupHintMode = this.pickupHintMode.next();
            this.refreshButtonMessages();
        }).bounds(leftColumnX, 150, halfWidth, 20).build());
        this.blockedHintButton = this.addRenderableWidget(Button.builder(CommonComponents.EMPTY, button -> {
            this.blockedHintEnabled = !this.blockedHintEnabled;
            this.refreshButtonMessages();
        }).bounds(rightColumnX, 150, halfWidth, 20).build());
        this.filterModeButton = this.addRenderableWidget(Button.builder(CommonComponents.EMPTY, button -> {
            this.filterMode = this.filterMode.next();
            this.refreshButtonMessages();
        }).bounds(leftColumnX, 174, halfWidth, 20).build());
        this.onlyWhenFullButton = this.addRenderableWidget(Button.builder(CommonComponents.EMPTY, button -> {
            this.onlyWhenInventoryFull = !this.onlyWhenInventoryFull;
            this.refreshButtonMessages();
        }).bounds(rightColumnX, 174, halfWidth, 20).build());
        this.onlyNamedButton = this.addRenderableWidget(Button.builder(CommonComponents.EMPTY, button -> {
            this.onlyNamedShulkers = !this.onlyNamedShulkers;
            this.refreshButtonMessages();
        }).bounds(leftColumnX, 198, halfWidth, 20).build());
        this.autoInsertButton = this.addRenderableWidget(Button.builder(CommonComponents.EMPTY, button -> {
            this.autoInsertEnabled = !this.autoInsertEnabled;
            this.refreshButtonMessages();
        }).bounds(rightColumnX, 198, halfWidth, 20).build());

        this.filterField = this.addRenderableWidget(new EditBox(
            this.font,
            leftColumnX,
            238,
            halfWidth,
            20,
            Component.translatable("screen.drops-into-shulker.config.filter_entries")
        ));
        this.filterField.setMaxLength(256);
        this.filterField.setHint(Component.translatable("screen.drops-into-shulker.config.filter_entries_hint"));
        this.filterField.setValue(DropsIntoShulkerConfig.formatFilterEntries(DropsIntoShulkerConfig.getFilterEntries()));
        this.filterField.setResponder(value -> this.validateInputs());

        this.colorField = this.addRenderableWidget(new EditBox(
            this.font,
            rightColumnX,
            238,
            halfWidth,
            20,
            Component.translatable("screen.drops-into-shulker.config.allowed_colors")
        ));
        this.colorField.setMaxLength(256);
        this.colorField.setHint(Component.translatable("screen.drops-into-shulker.config.allowed_colors_hint"));
        this.colorField.setValue(DropsIntoShulkerConfig.formatAllowedShulkerColors(DropsIntoShulkerConfig.getAllowedShulkerColors()));
        this.colorField.setResponder(value -> this.validateInputs());

        this.addRenderableWidget(Button.builder(Component.translatable("screen.drops-into-shulker.config.test_notification"), button -> {
            DropsIntoShulkerClient.showLocalMessage(
                this.minecraft,
                Component.translatable("message.drops-into-shulker.threshold_reached", "75"),
                true,
                this.notificationDisplayMode,
                this.soundEnabled
            );
        }).bounds(centerX - 154, this.height - 28, 100, 20).build());
        this.saveButton = this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> this.saveAndClose())
            .bounds(centerX - 50, this.height - 28, 100, 20)
            .build());
        this.addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, button -> this.onClose())
            .bounds(centerX + 54, this.height - 28, 100, 20)
            .build());

        this.setInitialFocus(this.thresholdField);
        this.refreshButtonMessages();
        this.validateInputs();
    }

    @Override
    public void onClose() {
        if (this.minecraft != null) {
            this.minecraft.setScreen(this.parent);
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.extractTransparentBackground(guiGraphics);
        guiGraphics.centeredText(this.font, this.title, this.width / 2, 20, 0xFFFFFF);
        guiGraphics.textWithWordWrap(
            this.font,
            Component.translatable("screen.drops-into-shulker.config.description"),
            this.width / 2 - 155,
            36,
            310,
            0xA0A0A0
        );
        guiGraphics.text(this.font, Component.translatable("screen.drops-into-shulker.config.thresholds"), this.width / 2 - 110, 58, 0xFFFFFF);
        guiGraphics.textWithWordWrap(
            this.font,
            Component.translatable("screen.drops-into-shulker.config.thresholds_help"),
            this.width / 2 - 155,
            264,
            310,
            0xA0A0A0
        );
        guiGraphics.textWithWordWrap(
            this.font,
            Component.translatable("screen.drops-into-shulker.config.pickup_hint_help"),
            this.width / 2 - 155,
            288,
            310,
            0xA0A0A0
        );
        guiGraphics.textWithWordWrap(
            this.font,
            Component.translatable("screen.drops-into-shulker.config.filter_help"),
            this.width / 2 - 155,
            312,
            310,
            0xA0A0A0
        );
        guiGraphics.textWithWordWrap(
            this.font,
            Component.translatable("screen.drops-into-shulker.config.target_help"),
            this.width / 2 - 155,
            336,
            310,
            0xA0A0A0
        );
        guiGraphics.text(this.font, Component.translatable("screen.drops-into-shulker.config.filter_entries"), this.width / 2 - 155, 224, 0xFFFFFF);
        guiGraphics.text(this.font, Component.translatable("screen.drops-into-shulker.config.allowed_colors"), this.width / 2 + 5, 224, 0xFFFFFF);
        guiGraphics.text(
            this.font,
            Component.translatable("screen.drops-into-shulker.config.hotkey", DropsIntoShulkerClient.getToggleAutoInsertKey().getTranslatedKeyMessage()),
            this.width / 2 - 155,
            this.height - 74,
            0xA0A0A0
        );
        guiGraphics.text(this.font, this.validationMessage, this.width / 2 - 155, this.height - 58, this.inputValid ? 0x55FF55 : 0xFF5555);

        super.extractRenderState(guiGraphics, mouseX, mouseY, partialTick);
    }

    private void saveAndClose() {
        if (!this.inputValid) {
            return;
        }

        List<Double> thresholds = DropsIntoShulkerConfig.parseThresholds(this.thresholdField.getValue());
        List<String> filterEntries = DropsIntoShulkerConfig.parseFilterEntries(this.filterField.getValue());
        List<String> allowedColors = DropsIntoShulkerConfig.parseAllowedShulkerColors(this.colorField.getValue());

        DropsIntoShulkerConfig.setNotificationThresholds(thresholds);
        DropsIntoShulkerConfig.setNotificationDisplayMode(this.notificationDisplayMode);
        DropsIntoShulkerConfig.setSoundEnabled(this.soundEnabled);
        DropsIntoShulkerConfig.setPickupHintMode(this.pickupHintMode);
        DropsIntoShulkerConfig.setBlockedHintEnabled(this.blockedHintEnabled);
        DropsIntoShulkerConfig.setFilterMode(this.filterMode);
        DropsIntoShulkerConfig.setFilterEntries(filterEntries);
        DropsIntoShulkerConfig.setOnlyWhenInventoryFull(this.onlyWhenInventoryFull);
        DropsIntoShulkerConfig.setOnlyNamedShulkers(this.onlyNamedShulkers);
        DropsIntoShulkerConfig.setAllowedShulkerColors(allowedColors);
        DropsIntoShulkerConfig.setAutoInsertEnabled(this.autoInsertEnabled);
        this.onClose();
    }

    private void validateInputs() {
        try {
            List<Double> thresholds = DropsIntoShulkerConfig.parseThresholds(this.thresholdField.getValue());
            DropsIntoShulkerConfig.parseFilterEntries(this.filterField.getValue());
            DropsIntoShulkerConfig.parseAllowedShulkerColors(this.colorField.getValue());
            this.inputValid = true;
            this.validationMessage = thresholds.isEmpty()
                ? Component.translatable("screen.drops-into-shulker.config.thresholds_off")
                : Component.translatable("screen.drops-into-shulker.config.thresholds_preview", DropsIntoShulkerConfig.formatThresholds(thresholds));
        } catch (IllegalArgumentException exception) {
            this.inputValid = false;
            this.validationMessage = switch (exception.getMessage()) {
                case "Invalid tag identifier.", "Invalid item identifier." ->
                    Component.translatable("screen.drops-into-shulker.config.filter_entries_invalid");
                case "Invalid shulker color." ->
                    Component.translatable("screen.drops-into-shulker.config.allowed_colors_invalid");
                default ->
                    Component.translatable("screen.drops-into-shulker.config.thresholds_invalid");
            };
        }

        if (this.saveButton != null) {
            this.saveButton.active = this.inputValid;
        }
    }

    private void refreshButtonMessages() {
        this.displayModeButton.setMessage(this.optionLabel(
            "screen.drops-into-shulker.config.display_mode",
            Component.translatable("screen.drops-into-shulker.config.display_mode." + this.notificationDisplayMode.name().toLowerCase())
        ));
        this.soundButton.setMessage(this.optionLabel("screen.drops-into-shulker.config.sound", this.booleanValue(this.soundEnabled)));
        this.pickupHintButton.setMessage(this.optionLabel(
            "screen.drops-into-shulker.config.pickup_hint",
            Component.translatable("screen.drops-into-shulker.config.pickup_hint." + this.pickupHintMode.name().toLowerCase())
        ));
        this.blockedHintButton.setMessage(this.optionLabel("screen.drops-into-shulker.config.blocked_hint", this.booleanValue(this.blockedHintEnabled)));
        this.filterModeButton.setMessage(this.optionLabel(
            "screen.drops-into-shulker.config.filter_mode",
            Component.translatable("screen.drops-into-shulker.config.filter_mode." + this.filterMode.name().toLowerCase())
        ));
        this.onlyWhenFullButton.setMessage(this.optionLabel("screen.drops-into-shulker.config.only_when_full", this.booleanValue(this.onlyWhenInventoryFull)));
        this.onlyNamedButton.setMessage(this.optionLabel("screen.drops-into-shulker.config.only_named", this.booleanValue(this.onlyNamedShulkers)));
        this.autoInsertButton.setMessage(this.optionLabel("screen.drops-into-shulker.config.auto_insert", this.booleanValue(this.autoInsertEnabled)));
    }

    private Component optionLabel(String key, Component value) {
        return CommonComponents.optionNameValue(Component.translatable(key), value);
    }

    private Component booleanValue(boolean value) {
        return value ? CommonComponents.OPTION_ON : CommonComponents.OPTION_OFF;
    }
}
