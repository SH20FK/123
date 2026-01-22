package com.sh20fk.triadamira.items

import net.minecraft.client.item.TooltipContext
import net.minecraft.item.Item
import net.minecraft.item.ItemStack
import net.minecraft.text.Text
import net.minecraft.util.Formatting
import net.minecraft.util.Rarity
import net.minecraft.world.World

class TriadaKeyItem : Item(
    Settings()
        .maxCount(1)
        .rarity(Rarity.EPIC)
) {
    override fun appendTooltip(
        stack: ItemStack,
        world: World?,
        tooltip: MutableList<Text>,
        context: TooltipContext
    ) {
        tooltip.add(Text.literal("Один из трёх ключей. Излучает странную энергию.")
            .formatted(Formatting.LIGHT_PURPLE))
    }

    override fun hasGlint(stack: ItemStack): Boolean {
        return true
    }
}
