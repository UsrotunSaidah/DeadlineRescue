package rescue.util;
import java.awt.*;
import java.io.*;
import java.util.*;
import java.util.logging.Logger;
public final class FontManager {
    private FontManager() {}
    public enum Face {
        TITLE("PlusJakartaSans-Bold", "Plus Jakarta Sans", true),
            SECTION("PlusJakartaSans-SemiBold", "Plus Jakarta Sans SemiBold", true),
            BODY("Inter-Regular", "Inter", false), LABEL("Inter-Medium", "Inter Medium", false),
            NUMBER("SpaceGrotesk-SemiBold", "Space Grotesk SemiBold", true);
        final String file, family;
        final boolean bold;
        Face(String file, String family, boolean bold) { this.file = file;
            this.family = family;
            this.bold = bold;
        }
    }
    private static final Set<String> INSTALLED = new HashSet<>(Arrays.asList(
    GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
    private static final Map<Face, Font> CACHE = new EnumMap<>(Face.class);
    public static Font font(Face face, int size) {
        return CACHE.computeIfAbsent(face, FontManager::load).deriveFont((float)size);
    }
    private static Font load(Face face) {
        try (InputStream in = FontManager.class.getResourceAsStream("/fonts/" + face.file + ".ttf")) {
            if (in != null) return Font.createFont(Font.TRUETYPE_FONT, in);
        } catch (IOException | FontFormatException e) {
            Logger.getLogger("rescue.fonts").warning(e.toString());
        }
        String family = INSTALLED.contains(face.family) ? face.family :
            INSTALLED.contains("Segoe UI") ? "Segoe UI" : Font.SANS_SERIF;
        return new Font(family, face.bold ? Font.BOLD : Font.PLAIN, 14);
    }
}
