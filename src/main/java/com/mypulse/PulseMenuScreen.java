package com.mypulse;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

public class PulseMenuScreen extends Screen {
    private final Screen parent;

    public PulseMenuScreen(Screen parent) {
        super(Text.literal("MyPulse Visuals"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        PulseConfig cfg = PulseConfig.INSTANCE;
        int leftX = this.width / 2 - 155;
        int rightX = this.width / 2 + 5;
        int y = 36;
        int step = 24;

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Кастомное небо: " + (cfg.customSky ? "ВКЛ" : "ВЫКЛ")),
                btn -> {
                    cfg.customSky = !cfg.customSky;
                    btn.setMessage(Text.literal("Кастомное небо: " + (cfg.customSky ? "ВКЛ" : "ВЫКЛ")));
                }).dimensions(leftX, y, 150, 20).build());

        this.addDrawableChild(new IntSlider(leftX, y + step, 150, 20, "Небо R", cfg.skyRed, 0, 255, v -> cfg.skyRed = v));
        this.addDrawableChild(new IntSlider(leftX, y + step * 2, 150, 20, "Небо G", cfg.skyGreen, 0, 255, v -> cfg.skyGreen = v));
        this.addDrawableChild(new IntSlider(leftX, y + step * 3, 150, 20, "Небо B", cfg.skyBlue, 0, 255, v -> cfg.skyBlue = v));

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Тёмный HUD: " + (cfg.customHud ? "ВКЛ" : "ВЫКЛ")),
                btn -> {
                    cfg.customHud = !cfg.customHud;
                    btn.setMessage(Text.literal("Тёмный HUD: " + (cfg.customHud ? "ВКЛ" : "ВЫКЛ")));
                }).dimensions(leftX, y + step * 4, 150, 20).build());

        this.addDrawableChild(new IntSlider(leftX, y + step * 5, 150, 20, "Прозрачность HUD", cfg.hudOpacity, 0, 240, v -> cfg.hudOpacity = v));

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Fullbright: " + (cfg.fullbright ? "ВКЛ" : "ВЫКЛ")),
                btn -> {
                    cfg.fullbright = !cfg.fullbright;
                    btn.setMessage(Text.literal("Fullbright: " + (cfg.fullbright ? "ВКЛ" : "ВЫКЛ")));
                }).dimensions(leftX, y + step * 6, 150, 20).build());

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Прокрутка руки: " + (cfg.spinEnabled ? "ВКЛ" : "ВЫКЛ")),
                btn -> {
                    cfg.spinEnabled = !cfg.spinEnabled;
                    btn.setMessage(Text.literal("Прокрутка руки: " + (cfg.spinEnabled ? "ВКЛ" : "ВЫКЛ")));
                }).dimensions(rightX, y, 150, 20).build());

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Крутить всё: " + (cfg.spinAllItems ? "ДА" : "МЕЧИ")),
                btn -> {
                    cfg.spinAllItems = !cfg.spinAllItems;
                    btn.setMessage(Text.literal("Крутить всё: " + (cfg.spinAllItems ? "ДА" : "МЕЧИ")));
                }).dimensions(rightX, y + step, 150, 20).build());

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Убрать взмах: " + (cfg.cancelSwing ? "ВКЛ" : "ВЫКЛ")),
                btn -> {
                    cfg.cancelSwing = !cfg.cancelSwing;
                    btn.setMessage(Text.literal("Убрать взмах: " + (cfg.cancelSwing ? "ВКЛ" : "ВЫКЛ")));
                }).dimensions(rightX, y + step * 2, 150, 20).build());

        this.addDrawableChild(new FloatSlider(rightX, y + step * 3, 150, 20, "Скорость", cfg.spinSpeed, 1.0f, 25.0f, v -> cfg.spinSpeed = v));
        this.addDrawableChild(new FloatSlider(rightX, y + step * 4, 150, 20, "Размер в руке", cfg.itemScale, 0.30f, 1.10f, v -> cfg.itemScale = v));

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Перчатка КТ (цвет): " + (cfg.ctGloveTint ? "ВКЛ" : "ВЫКЛ")),
                btn -> {
                    cfg.ctGloveTint = !cfg.ctGloveTint;
                    btn.setMessage(Text.literal("Перчатка КТ (цвет): " + (cfg.ctGloveTint ? "ВКЛ" : "ВЫКЛ")));
                }).dimensions(rightX, y + step * 5, 150, 20).build());

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Эффект убийств: " + getEffectName(cfg.killEffectType)),
                btn -> {
                    if (!cfg.killEffects) {
                        cfg.killEffects = true;
                        cfg.killEffectType = 0;
                    } else if (cfg.killEffectType < 2) {
                        cfg.killEffectType++;
                    } else {
                        cfg.killEffects = false;
                    }
                    btn.setMessage(Text.literal("Эффект убийств: " + getEffectName(cfg.killEffectType)));
                }).dimensions(rightX, y + step * 6, 150, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Сбросить"), btn -> {
            PulseConfig.INSTANCE = new PulseConfig();
            PulseConfig.save();
            this.clearAndInit();
        }).dimensions(leftX, y + step * 7 + 6, 150, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Сохранить и закрыть"), btn -> close())
                .dimensions(rightX, y + step * 7 + 6, 150, 20).build());
    }

    private String getEffectName(int type) {
        if (!PulseConfig.INSTANCE.killEffects) return "ВЫКЛ";
        return switch (type) {
            case 1 -> "Сердца";
            case 2 -> "Вспышка";
            default -> "Искры";
        };
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, 0x990B0B12);
        context.drawCenteredTextWithShadow(this.textRenderer, "§d§lMyPulse Visuals §7- Настройки", this.width / 2, 14, 0xFFFFFF);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public void close() {
        PulseConfig.save();
        if (this.client != null) {
            this.client.setScreen(this.parent);
        }
    }

    private static class IntSlider extends SliderWidget {
        private final String label;
        private final int min, max;
        private final java.util.function.IntConsumer setter;

        public IntSlider(int x, int y, int w, int h, String label, int val, int min, int max, java.util.function.IntConsumer setter) {
            super(x, y, w, h, Text.empty(), (double) (val - min) / (max - min));
            this.label = label;
            this.min = min;
            this.max = max;
            this.setter = setter;
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            int current = (int) Math.round(min + this.value * (max - min));
            setMessage(Text.literal(label + ": " + current));
        }

        @Override
        protected void applyValue() {
            int current = (int) Math.round(min + this.value * (max - min));
            setter.accept(current);
        }
    }

    private static class FloatSlider extends SliderWidget {
        private final String label;
        private final float min, max;
        private final java.util.function.Consumer<Float> setter;

        public FloatSlider(int x, int y, int w, int h, String label, float val, float min, float max, java.util.function.Consumer<Float> setter) {
            super(x, y, w, h, Text.empty(), (double) (val - min) / (max - min));
            this.label = label;
            this.min = min;
            this.max = max;
            this.setter = setter;
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            float current = (float) (min + this.value * (max - min));
            setMessage(Text.literal(String.format("%s: %.2f", label, current)));
        }

        @Override
        protected void applyValue() {
            float current = (float) (min + this.value * (max - min));
            setter.accept(current);
        }
    }
}
