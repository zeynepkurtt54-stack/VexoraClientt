package vx.mixin;
import vx.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
@Mixin(InGameHud.class)
public class HudM {
  @Inject(method="render", at=@At("TAIL"))
  private void vxHud(DrawContext c, RenderTickCounter t, CallbackInfo ci) {
    var mc = MinecraftClient.getInstance();
    if (mc.player == null || mc.options.hudHidden) return;
    var lines = new java.util.ArrayList<String>();
    if (Vx.on("mark")) lines.add("VexoraClient");
    if (Vx.on("fps")) lines.add("FPS: " + mc.getCurrentFps());
    if (Vx.on("xyz")) lines.add("XYZ: " + mc.player.getBlockX() + " " + mc.player.getBlockY() + " " + mc.player.getBlockZ());
    if (Vx.on("clock")) lines.add(java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm")));
    if (Vx.on("keys")) { var o = mc.options;
      lines.add((o.forwardKey.isPressed()?"[W]":" W ") + (o.leftKey.isPressed()?"[A]":" A ") + (o.backKey.isPressed()?"[S]":" S ") + (o.rightKey.isPressed()?"[D]":" D ")); }
    for (int i = 0; i < lines.size(); i++) c.drawTextWithShadow(mc.textRenderer, lines.get(i), 4, 4 + i * 11, 0xFFC77DFF);
  }
}
