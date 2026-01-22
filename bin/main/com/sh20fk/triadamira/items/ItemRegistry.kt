package com.sh20fk.triadamira.items

import net.minecraft.item.Item
import net.minecraft.registry.Registries
import net.minecraft.registry.Registry
import net.minecraft.util.Identifier

object ItemRegistry {
    fun register() {
        registerItem("kpk_device", KPKItem())
        registerItem("triada_key", TriadaKeyItem())
    }

    fun registerItem(name: String, item: Item): Item {
        return Registry.register(Registries.ITEM, Identifier("triadamira", name), item)
    }
}
