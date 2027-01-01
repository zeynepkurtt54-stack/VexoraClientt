package vx.mixin;
import vx.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.client.item.ItemModelManager;
import net.minecraft.component.*;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
@Mixin(ItemModelManager.class)
public class ItemM {
  @Redirect(method="update", at=@At(value="INVOKE", target="Lnet/minecraft/item/ItemStack;get(Lnet/minecraft/component/ComponentType;)Ljava/lang/Object;"))
  private Object vxModel(ItemStack stack, ComponentType<?> type) {
    if (type == DataComponentTypes.ITEM_MODEL) {
      var v = Vx.swap(Registries.ITEM.getId(stack.getItem()));
      if (v != null) return v;
    }
    return stack.get(type);
  }
}
