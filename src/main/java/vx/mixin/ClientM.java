package vx.mixin;
import vx.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.InputUtil;
@Mixin(MinecraftClient.class)
public class ClientM {
  @Unique private boolean vxDown;
  @Inject(method="tick", at=@At("TAIL"))
  private void vxTick(CallbackInfo ci) {
    MinecraftClient mc = (MinecraftClient)(Object)this;
    boolean d = InputUtil.isKeyPressed(mc.getWindow(), 344); // sag shift
    if (d && !vxDown && !(mc.currentScreen instanceof Menu)) {
      if (mc.currentScreen == null || mc.currentScreen instanceof net.minecraft.client.gui.screen.TitleScreen)
        mc.setScreen(new Menu(mc.currentScreen));
    }
    vxDown = d;
  }
}
