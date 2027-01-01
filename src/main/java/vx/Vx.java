package vx;
import java.io.*; import java.nio.file.*; import java.util.*;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

public class Vx {
  static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("vexora.properties");
  public static final Properties P = new Properties();
  static { try (var in = Files.newInputStream(FILE)) { P.load(in); } catch (IOException ignored) {} }
  public static void save() { try (var o = Files.newOutputStream(FILE)) { P.store(o, "VexoraClient"); } catch (IOException ignored) {} }
  public static boolean on(String k) { return !"false".equals(P.getProperty(k)); }

  /** Secilen gorunum, yoksa null */
  public static Identifier swap(Identifier id) {
    String v = P.getProperty("v." + id);
    return v == null ? null : Identifier.tryParse(v);
  }

  static final String PREFIX = "^(light_blue|light_gray|white|orange|magenta|yellow|lime|pink|gray|cyan|purple|blue|brown|green|red|black"
    + "|dark_oak|pale_oak|oak|spruce|birch|jungle|acacia|mangrove|cherry|bamboo|crimson|warped"
    + "|wooden|stone|copper|iron|golden|diamond|netherite|leather|chainmail)_";
  public static List<Identifier> family(Identifier id) {
    String key = id.getPath().replaceFirst(PREFIX, "");
    List<Identifier> out = new ArrayList<>();
    for (Identifier o : Registries.ITEM.getIds())
      if (o.getPath().equals(key) || o.getPath().replaceFirst(PREFIX, "").equals(key)) out.add(o);
    return out;
  }

  // fare pariltilari: 2 sn durur, 1.5 sn'de solar
  record Spark(int x, int y, long t) {}
  static final List<Spark> SPARKS = new ArrayList<>();
  static int lx, ly;
  public static void sparkles(DrawContext c, int mx, int my) {
    if (!on("sparkle")) return;
    long now = System.currentTimeMillis();
    if (Math.abs(mx - lx) + Math.abs(my - ly) > 5) {
      SPARKS.add(new Spark(mx + (int)(Math.random()*7) - 3, my + (int)(Math.random()*7) - 3, now));
      lx = mx; ly = my;
    }
    SPARKS.removeIf(s -> now - s.t > 3500);
    for (Spark s : SPARKS) {
      long age = now - s.t;
      int a = age < 2000 ? 255 : (int)(255 * (3500 - age) / 1500);
      int col = (a << 24) | 0xC77DFF;
      c.fill(s.x - 2, s.y, s.x + 3, s.y + 1, col);
      c.fill(s.x, s.y - 2, s.x + 1, s.y + 3, col);
    }
  }

  static final String[] OCTO = {"....XXXXXXXX....","..XXXXXXXXXXXX..",".XXXXXXXXXXXXXX.",".XXXXXXXXXXXXXX.",
    ".XX..XXXXXX..XX.",".XX.OXXXXXX.OXX.",".XXXXXXXXXXXXXX.","..XXXXXXXXXXXX..","..XXXXXXXXXXXX..",
    ".XX.XX.XX.XX.XX.","XX.XX..XX..XX.XX","XX.XX..XX..XX.XX",".X..X..XX..X..X.","XX.XX..XX..XX.XX"};
  public static void brand(DrawContext c, int w, int h) {
    var tr = MinecraftClient.getInstance().textRenderer;
    int top = Math.max(4, h / 4 - 40);
    c.fill(0, 0, w, h, 0x305A189A);
    var m = c.getMatrices();
    m.pushMatrix(); m.translate(w / 2f, top); m.scale(3, 3);
    c.drawCenteredTextWithShadow(tr, "VexoraClient", 0, 0, 0xFFC77DFF);
    m.popMatrix();
    for (int y = 0; y < OCTO.length; y++)
      for (int x = 0; x < 16; x++) {
        char p = OCTO[y].charAt(x);
        if (p != '.') c.fill(w/2 - 16 + x*2, top + 30 + y*2, w/2 - 14 + x*2, top + 32 + y*2, p == 'O' ? 0xFF240046 : 0xFF9D4EDD);
      }
    c.drawCenteredTextWithShadow(tr, "By:sukabi32", w / 2, h - 22, 0xFFE0AAFF);
  }
}
