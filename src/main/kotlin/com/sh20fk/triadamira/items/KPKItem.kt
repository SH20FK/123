package com.sh20fk.triadamira.items

import net.minecraft.client.item.TooltipContext
import net.minecraft.entity.player.PlayerEntity
import net.minecraft.item.Item
import net.minecraft.item.ItemStack
import net.minecraft.sound.SoundCategory
import net.minecraft.sound.SoundEvents
import net.minecraft.text.Text
import net.minecraft.util.Formatting
import net.minecraft.util.Hand
import net.minecraft.util.Rarity
import net.minecraft.util.TypedActionResult
import net.minecraft.world.World

class KPKItem : Item(
    Settings()
        .maxCount(1)
        .rarity(Rarity.RARE)
) {
    override fun use(world: World, user: PlayerEntity, hand: Hand): TypedActionResult<ItemStack> {
        val stack = user.getStackInHand(hand)
        
        if (!world.isClient) {
            user.sendMessage(
                Text.literal("КПК: Координаты точки: X: -245, Y: 64, Z: 1024")
                    .formatted(Formatting.GREEN),
                false
            )

            world.playSound(
                null,
                user.blockPos,
                SoundEvents.BLOCK_NOTE_BLOCK_PLING.value(), // ← ИСПРАВЛЕНО: добавлен .value()
                SoundCategory.PLAYERS,
                1.0f,
                1.5f
            )
        }

        return TypedActionResult.success(stack, world.isClient)
    }

    override fun appendTooltip(
        stack: ItemStack,
        world: World?,
        tooltip: MutableList<Text>,
        context: TooltipContext
    ) {
        tooltip.add(Text.literal("Зашифрованные координаты...").formatted(Formatting.GRAY))
    }

    override fun hasGlint(stack: ItemStack): Boolean {
        return true
    }
}
