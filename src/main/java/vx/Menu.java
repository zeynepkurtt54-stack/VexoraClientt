package vx;
import java.util.*;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.item.*;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class Menu extends Screen {
  static final String[] TABS = {"Esyalar", "Bloklar", "Visuals"};
  static final String[][] OPTS = {{"sparkle","Fare pariltisi"},{"fps","FPS"},{"xyz","Koordinat"},{"keys","Tus gostergesi"},{"clock","Saat"},{"mark","Vexora yazisi"}};
  int tab, scroll; Identifier sel; final Screen parent;
  public Menu(Screen parent) { super(Text.literal("VexoraClient")); this.parent = parent; }

  List<Identifier> list(int t) {
    List<Identifier> l = new ArrayList<>();
    for (Item i : Registries.ITEM) if (i != Items.AIR && (i instanceof BlockItem) == (t == 1)) l.add(Registries.ITEM.getId(i));
    return l;
  }
  int cols() { return (width - 20) / 20; }
  int rows() { return Math.max(1, (height - 130) / 20); }
  ItemStack icon(Identifier id) { return new ItemStack(Registries.ITEM.get(id)); }

  @Override public void renderBackground(DrawContext c, int mx, int my, float d) {
    c.fillGradient(0, 0, width, height, 0xE0240046, 0xE010002B);
  }
  @Override public void render(DrawContext c, int mx, int my, float d) {
    for (int i = 0; i < 3; i++) {
      c.fill(10 + i*80, 20, 86 + i*80, 36, i == tab ? 0xFF9D4EDD : 0xFF3C096C);
      c.drawCenteredTextWithShadow(textRenderer, TABS[i], 48 + i*80, 24, 0xFFFFFFFF);
    }
    c.drawTextWithShadow(textRenderer, "VexoraClient", 10, 6, 0xFFC77DFF);
    if (tab == 2) {
      for (int i = 0; i < OPTS.length; i++)
        c.drawTextWithShadow(textRenderer, OPTS[i][1] + (Vx.on(OPTS[i][0]) ? ": ACIK" : ": KAPALI"), 20, 50 + i*18, Vx.on(OPTS[i][0]) ? 0xFFC77DFF : 0xFF888888);
    } else {
      var l = list(tab);
      for (int n = 0; n < rows() * cols() && n + scroll * cols() < l.size(); n++) {
        Identifier id = l.get(n + scroll * cols());
        int x = 10 + n % cols() * 20, y = 44 + n / cols() * 20;
        c.fill(x, y, x + 18, y + 18, id.equals(sel) ? 0xFF9D4EDD : 0x603C096C);
        c.drawItem(icon(id), x + 1, y + 1);
      }
      if (sel != null) {
        c.drawTextWithShadow(textRenderer, sel.getPath() + " -> gorunum sec (ilk kutu: sifirla)", 10, height - 78, 0xFFE0AAFF);
        c.drawText(textRenderer, "X", 16, height - 60, 0xFFFF6666, true);
        var f = Vx.family(sel);
        for (int n = 0; n < f.size(); n++) c.drawItem(icon(f.get(n)), 31 + n % (cols()-1) * 20, height - 64 + n / (cols()-1) * 20);
      }
    }
    c.drawCenteredTextWithShadow(textRenderer, "By:sukabi32", width / 2, height - 10, 0xFFE0AAFF);
    super.render(c, mx, my, d);
  }
  @Override public boolean mouseClicked(Click click, boolean doubled) {
    int x = (int) click.x(), y = (int) click.y();
    if (y >= 20 && y < 36 && x >= 10 && x < 250) { tab = (x - 10) / 80; scroll = 0; sel = null; return true; }
    if (tab == 2) {
      int i = (y - 48) / 18;
      if (y >= 48 && i < OPTS.length) { Vx.P.setProperty(OPTS[i][0], "" + !Vx.on(OPTS[i][0])); Vx.save(); }
      return true;
    }
    if (x >= 10 && y >= 44 && y < 44 + rows()*20 && (x - 10) / 20 < cols()) {
      int n = (y - 44) / 20 * cols() + (x - 10) / 20 + scroll * cols();
      var l = list(tab);
      if (n < l.size()) sel = l.get(n);
    } else if (sel != null && y >= height - 64) {
      if (x < 30) pick(null);
      else {
        var f = Vx.family(sel);
        int n = (y - (height - 64)) / 20 * (cols()-1) + (x - 31) / 20;
        if ((x - 31) / 20 < cols()-1 && n < f.size()) pick(f.get(n));
      }
    }
    return true;
  }
  void pick(Identifier v) {
    if (v == null) Vx.P.remove("v." + sel); else Vx.P.setProperty("v." + sel, v.toString());
    Vx.save();
    if (tab == 1 && client.world != null) client.worldRenderer.reload();
  }
  @Override public boolean mouseScrolled(double x, double y, double h, double v) {
    int max = Math.max(0, (list(tab == 1 ? 1 : 0).size() + cols() - 1) / cols() - rows());
    scroll = Math.max(0, Math.min(max, scroll - (int) Math.signum(v)));
    return true;
  }
  @Override public void close() { client.setScreen(parent); }
}
