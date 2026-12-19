package com.mypulse;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class PulseConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final File FILE = new File(FabricLoader.getInstance().getConfigDir().toFile(), "mypulsevisuals.json");

    public static PulseConfig INSTANCE = new PulseConfig();

    // Небо и мир
    public boolean customSky = true;
    public int skyRed = 110;
    public int skyGreen = 40;
    public int skyBlue = 220;
    public boolean fullbright = true;

    // Интерфейс (HUD)
    public boolean customHud = true;
    public int hudOpacity = 140; // 0 - 255
    public int accentRed = 140;
    public int accentGreen = 70;
    public int accentBlue = 255;

    // Рука и бесконечная прокрутка
    public boolean spinEnabled = true;
    public boolean spinAllItems = true;
    public boolean cancelSwing = true;
    public float spinSpeed = 8.0f;
    public float itemScale = 0.65f; // Уменьшенный размер, чтобы не мешало обзору
    public float handX = 0.05f;
    public float handY = -0.05f;
    public float handZ = -0.10f;
    public boolean ctGloveTint = true;

    // Эффекты убийства
    public boolean killEffects = true;
    public int killEffectType = 0; // 0 = Искры + криты, 1 = Сердечки, 2 = Портал/Вспышка

    public static void load() {
        if (FILE.exists()) {
            try (FileReader reader = new FileReader(FILE)) {
                PulseConfig loaded = GSON.fromJson(reader, PulseConfig.class);
                if (loaded != null) {
                    INSTANCE = loaded;
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            save();
        }
    }

    public static void save() {
        try (FileWriter writer = new FileWriter(FILE)) {
            GSON.toJson(INSTANCE, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
