package com.example.pickuptoast.config;

import net.minecraftforge.common.config.Configuration;

import java.io.File;

public class ModConfig {
    private static final String CATEGORY = "general";

    public boolean enabled = true;
    public int cardWidth = 100;
    public int cardHeight = 34;
    public int maxCards = 5;
    public int lifeMs = 3000;
    public int fadeMs = 450;
    public int forceFadeMs = 250;
    public int slideInMs = 180;
    public int offsetX = 28;
    public int offsetY = 6;
    public boolean rarityBar = true;
    public boolean hideInGui = true;

    private final Configuration config;

    public ModConfig(File file) {
        this.config = new Configuration(file);
        load();
    }

    private void load() {
        enabled = config.getBoolean("enabled", CATEGORY, true,
                "Enable the pickup toast cards.");
        cardWidth = config.getInt("cardWidth", CATEGORY, 100, 70, 220,
                "Card width in scaled pixels.");
        cardHeight = config.getInt("cardHeight", CATEGORY, 34, 24, 64,
                "Card height in scaled pixels.");
        maxCards = config.getInt("maxCards", CATEGORY, 5, 1, 20,
                "Maximum number of cards shown at once. 5 cards x 38px = 190px tall.");
        lifeMs = config.getInt("lifeMs", CATEGORY, 3000, 500, 60000,
                "How long a card stays fully visible, in milliseconds.");
        fadeMs = config.getInt("fadeMs", CATEGORY, 450, 50, 5000,
                "Fade-out duration after the visible time, in milliseconds.");
        forceFadeMs = config.getInt("forceFadeMs", CATEGORY, 250, 50, 5000,
                "Fade-out duration when a card is pushed out by the height limit.");
        slideInMs = config.getInt("slideInMs", CATEGORY, 180, 0, 2000,
                "Slide-in duration, in milliseconds.");
        offsetX = config.getInt("offsetX", CATEGORY, 28, 0, 200,
                "Horizontal gap from the right edge of the hotbar, in scaled pixels.");
        offsetY = config.getInt("offsetY", CATEGORY, 6, 0, 100,
                "Vertical gap between the newest card and the hotbar, in scaled pixels.");
        rarityBar = config.getBoolean("rarityBar", CATEGORY, true,
                "Show the 2px rarity-coloured bar on the left of each card.");
        hideInGui = config.getBoolean("hideInGui", CATEGORY, true,
                "Hide the cards while a GUI screen is open.");

        if (config.hasChanged()) {
            config.save();
        }
    }

    public void setEnabled(boolean value) {
        enabled = value;
        config.get(CATEGORY, "enabled", true,
                "Enable the pickup toast cards.").set(value);
    }

    public void setCardWidth(int value) {
        cardWidth = clamp(value, 70, 220);
        config.get(CATEGORY, "cardWidth", 100,
                "Card width in scaled pixels.", 70, 220).set(cardWidth);
    }

    public void setCardHeight(int value) {
        cardHeight = clamp(value, 24, 64);
        config.get(CATEGORY, "cardHeight", 34,
                "Card height in scaled pixels.", 24, 64).set(cardHeight);
    }

    public void setOffsetX(int value) {
        offsetX = clamp(value, 0, 200);
        config.get(CATEGORY, "offsetX", 28,
                "Horizontal gap from the right edge of the hotbar, in scaled pixels.", 0, 200).set(offsetX);
    }

    public void setOffsetY(int value) {
        offsetY = clamp(value, 0, 100);
        config.get(CATEGORY, "offsetY", 6,
                "Vertical gap between the newest card and the hotbar, in scaled pixels.", 0, 100).set(offsetY);
    }

    public void save() {
        if (config.hasChanged()) {
            config.save();
        }
    }

    private static int clamp(int value, int min, int max) {
        return value < min ? min : (value > max ? max : value);
    }
}
