package com.sh20fk.triadamira.mixin;

import java.util.List;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.item.TooltipContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public class ItemStackMixin {

    @Inject(method = "getTooltip", at = @At("RETURN"))
    private void replaceAdvancedIdLine(PlayerEntity player, TooltipContext context, CallbackInfoReturnable<List<Text>> cir) {
        if (!context.isAdvanced()) {
            return;
        }

        ItemStack stack = (ItemStack) (Object) this;
        Identifier itemId = Registries.ITEM.getId(stack.getItem());
        if (!"triadamira".equals(itemId.getNamespace())) {
            return;
        }

        List<Text> tooltip = cir.getReturnValue();
        String idText = itemId.toString();
        tooltip.removeIf(text -> idText.equals(text.getString()));
        tooltip.add(Text.literal("StoryMod").formatted(Formatting.DARK_GRAY));
    }
}
