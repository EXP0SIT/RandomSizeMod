package me.randomsize;

import java.io.*;
import java.util.Properties;

public class ModConfig {
    public static double minSize = 0.65;
    public static double maxSize = 1.13;

    private static final File FILE = new File("config/randomsize.properties");

    // Load configuration values from the local file properties
    public static void load() {
        if (!FILE.exists()) {
            FILE.getParentFile().mkdirs();
            save();
            return;
        }
        try (InputStream in = new FileInputStream(FILE)) {
            Properties prop = new Properties();
            prop.load(in);
            minSize = Double.parseDouble(prop.getProperty("minSize", "0.65"));
            maxSize = Double.parseDouble(prop.getProperty("maxSize", "1.13"));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Save current configuration values to the local file properties
    public static void save() {
        try (OutputStream out = new FileOutputStream(FILE)) {
            Properties prop = new Properties();
            prop.setProperty("minSize", String.valueOf(minSize));
            prop.setProperty("maxSize", String.valueOf(maxSize));
            prop.store(out, "RandomSize Configuration");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}