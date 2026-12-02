package pl.auravisuals;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public class AuraConfig {
    public static final String[] PARTICLES = {
            "Biała", "Niebieski ogień", "Ogień", "Fioletowa", "Magiczna",
            "Iskry", "Zielone", "Serca", "Kolor RGB"
    };
    public static final String[] SHAPES = {"Orbita", "Spirala", "Pierścienie", "Kula"};

    public boolean enabled = true;
    public int particle = 0;
    public int shape = 0;
    public double radius = 0.9;
    public int count = 4;
    public double speed = 0.15;
    public double height = 0.9;
    public boolean rainbow = false;
    public int red = 120;
    public int green = 80;
    public int blue = 255;
    public boolean firstPerson = true;
    public boolean hud = true;
    public int hudX = 6;
    public int hudY = 6;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static AuraConfig instance = new AuraConfig();

    public static AuraConfig get() {
        return instance;
    }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("auravisuals.json");
    }

    public static void load() {
        try {
            Path f = file();
            if (Files.exists(f)) {
                try (Reader r = Files.newBufferedReader(f)) {
                    AuraConfig loaded = GSON.fromJson(r, AuraConfig.class);
                    if (loaded != null) instance = loaded;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        instance.clamp();
    }

    public void save() {
        try (Writer w = Files.newBufferedWriter(file())) {
            GSON.toJson(this, w);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void copyFrom(AuraConfig o) {
        enabled = o.enabled;
        particle = o.particle;
        shape = o.shape;
        radius = o.radius;
        count = o.count;
        speed = o.speed;
        height = o.height;
        rainbow = o.rainbow;
        red = o.red;
        green = o.green;
        blue = o.blue;
        firstPerson = o.firstPerson;
        hud = o.hud;
        hudX = o.hudX;
        hudY = o.hudY;
    }

    private void clamp() {
        particle = Math.max(0, Math.min(PARTICLES.length - 1, particle));
        shape = Math.max(0, Math.min(SHAPES.length - 1, shape));
        radius = Math.max(0.3, Math.min(2.0, radius));
        count = Math.max(1, Math.min(10, count));
        speed = Math.max(0.05, Math.min(0.5, speed));
        height = Math.max(0.0, Math.min(2.0, height));
        red = Math.max(0, Math.min(255, red));
        green = Math.max(0, Math.min(255, green));
        blue = Math.max(0, Math.min(255, blue));
        hudX = Math.max(0, hudX);
        hudY = Math.max(0, hudY);
    }
}
