package de.onebacon.dropsintoshulker;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.TreeSet;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.DyeColor;

public final class DropsIntoShulkerConfig {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final DecimalFormat DECIMAL_FORMAT = new DecimalFormat("0.##", DecimalFormatSymbols.getInstance(Locale.ROOT));
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("drops-into-shulker.json");
    private static final List<Double> DEFAULT_THRESHOLDS = List.of(25.0D, 50.0D, 75.0D, 100.0D);

    private static DropsIntoShulkerConfig instance = new DropsIntoShulkerConfig();
    private static boolean autoInsertEnabled = true;

    private List<Double> notificationThresholds = new ArrayList<>(DEFAULT_THRESHOLDS);
    private NotificationDisplayMode notificationDisplayMode = NotificationDisplayMode.CHAT;
    private boolean soundEnabled = true;
    private PickupHintMode pickupHintMode = PickupHintMode.OFF;
    private boolean blockedHintEnabled = true;
    private ItemFilterMode filterMode = ItemFilterMode.OFF;
    private List<String> filterEntries = new ArrayList<>();
    private boolean onlyWhenInventoryFull = false;
    private boolean onlyNamedShulkers = false;
    private List<String> allowedShulkerColors = new ArrayList<>();
    private boolean pickupHintEnabled = false;

    public static void load() {
        if (!Files.exists(CONFIG_PATH)) {
            instance = new DropsIntoShulkerConfig();
            autoInsertEnabled = true;
            save();
            return;
        }

        try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
            DropsIntoShulkerConfig loaded = GSON.fromJson(reader, DropsIntoShulkerConfig.class);
            instance = loaded == null ? new DropsIntoShulkerConfig() : loaded;
            instance.notificationThresholds = normalizeThresholds(instance.notificationThresholds);
            instance.notificationDisplayMode = instance.notificationDisplayMode == null ? NotificationDisplayMode.CHAT : instance.notificationDisplayMode;
            instance.pickupHintMode = instance.pickupHintMode == null
                ? (instance.pickupHintEnabled ? PickupHintMode.EVERY_16 : PickupHintMode.OFF)
                : instance.pickupHintMode;
            instance.filterMode = instance.filterMode == null ? ItemFilterMode.OFF : instance.filterMode;
            instance.filterEntries = normalizeFilterEntries(instance.filterEntries);
            instance.allowedShulkerColors = normalizeColorEntries(instance.allowedShulkerColors);
            autoInsertEnabled = true;
        } catch (IOException | RuntimeException exception) {
            DropsIntoShulker.LOGGER.warn("Failed to load config from {}", CONFIG_PATH, exception);
            instance = new DropsIntoShulkerConfig();
            autoInsertEnabled = true;
        }
    }

    public static void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(CONFIG_PATH)) {
                GSON.toJson(instance, writer);
            }
        } catch (IOException exception) {
            DropsIntoShulker.LOGGER.warn("Failed to save config to {}", CONFIG_PATH, exception);
        }
    }

    public static List<Double> getNotificationThresholds() {
        return List.copyOf(instance.notificationThresholds);
    }

    public static void setNotificationThresholds(List<Double> thresholds) {
        instance.notificationThresholds = normalizeThresholds(thresholds);
        save();
    }

    public static NotificationDisplayMode getNotificationDisplayMode() {
        return instance.notificationDisplayMode;
    }

    public static void setNotificationDisplayMode(NotificationDisplayMode mode) {
        instance.notificationDisplayMode = mode == null ? NotificationDisplayMode.CHAT : mode;
        save();
    }

    public static boolean isSoundEnabled() {
        return instance.soundEnabled;
    }

    public static void setSoundEnabled(boolean enabled) {
        instance.soundEnabled = enabled;
        save();
    }

    public static PickupHintMode getPickupHintMode() {
        return instance.pickupHintMode;
    }

    public static void setPickupHintMode(PickupHintMode mode) {
        instance.pickupHintMode = mode == null ? PickupHintMode.OFF : mode;
        save();
    }

    public static boolean isBlockedHintEnabled() {
        return instance.blockedHintEnabled;
    }

    public static void setBlockedHintEnabled(boolean enabled) {
        instance.blockedHintEnabled = enabled;
        save();
    }

    public static ItemFilterMode getFilterMode() {
        return instance.filterMode;
    }

    public static void setFilterMode(ItemFilterMode mode) {
        instance.filterMode = mode == null ? ItemFilterMode.OFF : mode;
        save();
    }

    public static List<String> getFilterEntries() {
        return List.copyOf(instance.filterEntries);
    }

    public static void setFilterEntries(List<String> entries) {
        instance.filterEntries = normalizeFilterEntries(entries);
        save();
    }

    public static boolean isOnlyWhenInventoryFull() {
        return instance.onlyWhenInventoryFull;
    }

    public static void setOnlyWhenInventoryFull(boolean enabled) {
        instance.onlyWhenInventoryFull = enabled;
        save();
    }

    public static boolean isOnlyNamedShulkers() {
        return instance.onlyNamedShulkers;
    }

    public static void setOnlyNamedShulkers(boolean enabled) {
        instance.onlyNamedShulkers = enabled;
        save();
    }

    public static List<String> getAllowedShulkerColors() {
        return List.copyOf(instance.allowedShulkerColors);
    }

    public static void setAllowedShulkerColors(List<String> colors) {
        instance.allowedShulkerColors = normalizeColorEntries(colors);
        save();
    }

    public static boolean isAutoInsertEnabled() {
        return autoInsertEnabled;
    }

    public static boolean toggleAutoInsertEnabled() {
        autoInsertEnabled = !autoInsertEnabled;
        return autoInsertEnabled;
    }

    public static void setAutoInsertEnabled(boolean enabled) {
        autoInsertEnabled = enabled;
    }

    public static List<Double> parseThresholds(String rawValue) {
        if (rawValue == null || rawValue.isBlank()) {
            return List.of();
        }

        String[] parts = rawValue.split("[,;\\s]+");
        TreeSet<Double> thresholds = new TreeSet<>();
        for (String part : parts) {
            if (part.isBlank()) {
                continue;
            }

            double threshold;
            try {
                threshold = Double.parseDouble(part);
            } catch (NumberFormatException exception) {
                throw new IllegalArgumentException("Thresholds must be numbers.", exception);
            }

            if (!Double.isFinite(threshold) || threshold <= 0.0D || threshold > 100.0D) {
                throw new IllegalArgumentException("Thresholds must be between 0 and 100.");
            }

            thresholds.add(threshold);
        }

        return List.copyOf(thresholds);
    }

    public static String formatThresholds(List<Double> thresholds) {
        return thresholds.stream()
            .map(DropsIntoShulkerConfig::formatThreshold)
            .reduce((left, right) -> left + ", " + right)
            .orElse("");
    }

    public static String formatThreshold(double threshold) {
        return DECIMAL_FORMAT.format(threshold);
    }

    public static List<String> parseFilterEntries(String rawValue) {
        if (rawValue == null || rawValue.isBlank()) {
            return List.of();
        }

        LinkedHashSet<String> normalized = new LinkedHashSet<>();
        for (String token : rawValue.split("[,;\\s]+")) {
            if (token.isBlank()) {
                continue;
            }

            String lower = token.toLowerCase(Locale.ROOT);
            if (lower.startsWith("#")) {
                Identifier identifier = Identifier.tryParse(lower.substring(1));
                if (identifier == null) {
                    throw new IllegalArgumentException("Invalid tag identifier.");
                }
                normalized.add("#" + identifier);
                continue;
            }

            Identifier identifier = Identifier.tryParse(lower);
            if (identifier == null) {
                throw new IllegalArgumentException("Invalid item identifier.");
            }
            normalized.add(identifier.toString());
        }

        return List.copyOf(normalized);
    }

    public static String formatFilterEntries(List<String> entries) {
        return formatStringList(entries);
    }

    public static List<String> parseAllowedShulkerColors(String rawValue) {
        if (rawValue == null || rawValue.isBlank()) {
            return List.of();
        }

        LinkedHashSet<String> normalized = new LinkedHashSet<>();
        for (String token : rawValue.split("[,;\\s]+")) {
            if (token.isBlank()) {
                continue;
            }

            String normalizedColor = normalizeColorToken(token);
            if ("uncolored".equals(normalizedColor)) {
                normalized.add(normalizedColor);
                continue;
            }

            if (DyeColor.byName(normalizedColor, null) == null) {
                throw new IllegalArgumentException("Invalid shulker color.");
            }
            normalized.add(normalizedColor);
        }

        return List.copyOf(normalized);
    }

    public static String formatAllowedShulkerColors(List<String> colors) {
        return formatStringList(colors);
    }

    private static List<Double> normalizeThresholds(List<Double> thresholds) {
        if (thresholds == null) {
            return new ArrayList<>(DEFAULT_THRESHOLDS);
        }

        TreeSet<Double> normalized = new TreeSet<>();
        for (Double threshold : thresholds) {
            if (threshold == null || !Double.isFinite(threshold) || threshold <= 0.0D || threshold > 100.0D) {
                continue;
            }
            normalized.add(threshold);
        }

        return new ArrayList<>(normalized);
    }

    private static List<String> normalizeFilterEntries(List<String> entries) {
        if (entries == null) {
            return new ArrayList<>();
        }

        try {
            return new ArrayList<>(parseFilterEntries(formatStringList(entries)));
        } catch (IllegalArgumentException exception) {
            return new ArrayList<>();
        }
    }

    private static List<String> normalizeColorEntries(List<String> colors) {
        if (colors == null) {
            return new ArrayList<>();
        }

        try {
            return new ArrayList<>(parseAllowedShulkerColors(formatStringList(colors)));
        } catch (IllegalArgumentException exception) {
            return new ArrayList<>();
        }
    }

    private static String formatStringList(List<String> entries) {
        return entries.stream().reduce((left, right) -> left + ", " + right).orElse("");
    }

    private static String normalizeColorToken(String token) {
        return token.trim().toLowerCase(Locale.ROOT).replace('-', '_');
    }

    public enum NotificationDisplayMode {
        CHAT,
        ACTIONBAR,
        BOTH,
        OFF;

        public NotificationDisplayMode next() {
            NotificationDisplayMode[] values = values();
            return values[(this.ordinal() + 1) % values.length];
        }
    }

    public enum ItemFilterMode {
        OFF,
        WHITELIST,
        BLACKLIST;

        public ItemFilterMode next() {
            ItemFilterMode[] values = values();
            return values[(this.ordinal() + 1) % values.length];
        }
    }

    public enum PickupHintMode {
        OFF(0),
        EVERY_16(16),
        EVERY_32(32),
        EVERY_64(64);

        private final int step;

        PickupHintMode(int step) {
            this.step = step;
        }

        public int step() {
            return this.step;
        }

        public PickupHintMode next() {
            PickupHintMode[] values = values();
            return values[(this.ordinal() + 1) % values.length];
        }
    }
}
