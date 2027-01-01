package vx.mixin;
import vx.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.block.BlockRenderManager;
import net.minecraft.registry.Registries;
@Mixin(BlockRenderManager.class)
public class BlockM {
  @ModifyVariable(method="getModel", at=@At("HEAD"), argsOnly=true)
  private BlockState vxBlock(BlockState s) {
    var v = Vx.swap(Registries.BLOCK.getId(s.getBlock()));
    return v != null && Registries.BLOCK.containsId(v) ? Registries.BLOCK.get(v).getStateWithProperties(s) : s;
  }
}
