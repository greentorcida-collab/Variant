package com.example.blockvariation.mixin;

import com.example.blockvariation.VariationHandler;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.util.ActionResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockItem.class)
public abstract class BlockItemMixin {
    @Inject(method = "place(Lnet/minecraft/item/ItemPlacementContext;)Lnet/minecraft/util/ActionResult;",
            at = @At("HEAD"), cancellable = true)
    private void blockvariation$place(ItemPlacementContext context, CallbackInfoReturnable<ActionResult> cir) {
        ActionResult result = VariationHandler.tryVariant((BlockItem) (Object) this, context);
        if (result != null) {
            cir.setReturnValue(result);
        }
    }
}
