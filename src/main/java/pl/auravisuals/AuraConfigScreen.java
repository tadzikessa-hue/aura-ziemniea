package pl.auravisuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

public class AuraConfigScreen extends Screen {

    public AuraConfigScreen() {
        super(Text.literal("Aura Visuals"));
    }

    private AuraConfig c() {
        return AuraConfig.get();
    }

    private int colX(int i) {
        return i % 2 == 0 ? width / 2 - 155 : width / 2 + 5;
    }

    private int rowY(int i) {
        return 40 + (i / 2) * 24;
    }

    private Text onOff(String label, boolean on) {
        return Text.literal(label + ": " + (on ? "WŁ." : "WYŁ."));
    }

    private ButtonWidget toggle(int i, String label, BooleanSupplier get, Consumer<Boolean> set) {
        return ButtonWidget.builder(onOff(label, get.getAsBoolean()), btn -> {
            set.accept(!get.getAsBoolean());
            btn.setMessage(onOff(label, get.getAsBoolean()));
        }).dimensions(colX(i), rowY(i), 150, 20).build();
    }

    private ButtonWidget cycle(int i, String label, String[] names, IntSupplier get, IntConsumer set) {
        return ButtonWidget.builder(Text.literal(label + ": " + names[get.getAsInt()]), btn -> {
            set.accept((get.getAsInt() + 1) % names.length);
            btn.setMessage(Text.literal(label + ": " + names[get.getAsInt()]));
        }).dimensions(colX(i), rowY(i), 150, 20).build();
    }

    private ConfigSlider slider(int i, String label, double min, double max, double cur,
                                boolean integer, DoubleConsumer set) {
        return new ConfigSlider(colX(i), rowY(i), 150, 20, label, min, max, cur, integer, set);
    }

    @Override
    protected void init() {
        AuraConfig c = c();
        int hudMaxX = Math.max(100, width - 120);
        int hudMaxY = Math.max(100, height - 50);

        addDrawableChild(toggle(0, "Aura", () -> c().enabled, v -> c().enabled = v));
        addDrawableChild(cycle(1, "Cząsteczki", AuraConfig.PARTICLES, () -> c().particle, v -> c().particle = v));
        addDrawableChild(cycle(2, "Kształt", AuraConfig.SHAPES, () -> c().shape, v -> c().shape = v));
        addDrawableChild(toggle(3, "Tęcza (RGB)", () -> c().rainbow, v -> c().rainbow = v));
        addDrawableChild(toggle(4, "1. osoba", () -> c().firstPerson, v -> c().firstPerson = v));
        addDrawableChild(slider(5, "Promień", 0.3, 2.0, c.radius, false, v -> c().radius = v));
        addDrawableChild(slider(6, "Ilość", 1, 10, c.count, true, v -> c().count = (int) v));
        addDrawableChild(slider(7, "Szybkość", 0.05, 0.5, c.speed, false, v -> c().speed = v));
        addDrawableChild(slider(8, "Wysokość", 0.0, 2.0, c.height, false, v -> c().height = v));
        addDrawableChild(slider(9, "Czerwony", 0, 255, c.red, true, v -> c().red = (int) v));
        addDrawableChild(slider(10, "Zielony", 0, 255, c.green, true, v -> c().green = (int) v));
        addDrawableChild(slider(11, "Niebieski", 0, 255, c.blue, true, v -> c().blue = (int) v));
        addDrawableChild(toggle(12, "Okienko HP", () -> c().hud, v -> c().hud = v));
        addDrawableChild(slider(13, "Okienko X", 0, hudMaxX, Math.min(c.hudX, hudMaxX), true, v -> c().hudX = (int) v));
        addDrawableChild(slider(14, "Okienko Y", 0, hudMaxY, Math.min(c.hudY, hudMaxY), true, v -> c().hudY = (int) v));
        addDrawableChild(ButtonWidget.builder(Text.literal("Reset"), btn -> {
            c().copyFrom(new AuraConfig());
            c().save();
            MinecraftClient.getInstance().setScreen(new AuraConfigScreen());
        }).dimensions(colX(15), rowY(15), 150, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Gotowe"), btn ->
                MinecraftClient.getInstance().setScreen(null))
                .dimensions(width / 2 - 75, rowY(16) + 6, 150, 20).build());
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(width / 2 - 165, 6, width / 2 + 165, rowY(16) + 34, 0xCC000000);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, title, width / 2, 16, 0xFFFFFFFF);
        AuraConfig c = c();
        int rgb = (c.red << 16) | (c.green << 8) | c.blue;
        ctx.fill(width / 2 + 135, 12, width / 2 + 155, 30, 0xFF000000 | rgb);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void removed() {
        c().save();
    }

    private static class ConfigSlider extends SliderWidget {
        private final String label;
        private final double min;
        private final double max;
        private final boolean integer;
        private final DoubleConsumer setter;

        ConfigSlider(int x, int y, int w, int h, String label, double min, double max,
                     double current, boolean integer, DoubleConsumer setter) {
            super(x, y, w, h, Text.empty(), (current - min) / (max - min));
            this.label = label;
            this.min = min;
            this.max = max;
            this.integer = integer;
            this.setter = setter;
            updateMessage();
        }

        private double real() {
            double v = min + this.value * (max - min);
            return integer ? Math.round(v) : v;
        }

        @Override
        protected void updateMessage() {
            double v = real();
            setMessage(Text.literal(label + ": " + (integer ? String.valueOf((int) v) : String.format("%.2f", v))));
        }

        @Override
        protected void applyValue() {
            setter.accept(real());
        }
    }
}
