package vx.mixin;
import vx.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.LogoDrawer;
import net.minecraft.client.gui.screen.*;
@Mixin(TitleScreen.class)
public class TitleM {
  @Shadow private SplashTextRenderer splashText;
  @Redirect(method="render", at=@At(value="INVOKE", target="Lnet/minecraft/client/gui/LogoDrawer;draw(Lnet/minecraft/client/gui/DrawContext;IF)V"))
  private void vxNoLogo(LogoDrawer l, DrawContext c, int w, float a) {}
  @Inject(method="render", at=@At("TAIL"))
  private void vxBrand(DrawContext c, int mx, int my, float d, CallbackInfo ci) {
    splashText = null;
    Vx.brand(c, c.getScaledWindowWidth(), c.getScaledWindowHeight());
  }
}
