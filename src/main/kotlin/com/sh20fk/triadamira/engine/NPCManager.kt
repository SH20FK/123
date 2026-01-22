package com.sh20fk.triadamira.engine

import com.sh20fk.triadamira.npc.ElzaNPC
import com.sh20fk.triadamira.npc.GasterNPC
import com.sh20fk.triadamira.npc.KainNPC
import com.sh20fk.triadamira.npc.MarcusNPC
import net.fabricmc.fabric.api.`object`.builder.v1.entity.FabricDefaultAttributeRegistry
import net.minecraft.entity.EntityType
import net.minecraft.entity.passive.PassiveEntity
import net.minecraft.registry.Registries
import net.minecraft.registry.Registry
import net.minecraft.util.Identifier

object NPCManager {
    private val npcTypes: MutableMap<String, EntityType<out PassiveEntity>> = mutableMapOf()

    fun register() {
        registerNPC("elza", ElzaNPC.ENTITY_TYPE)
        registerNPC("marcus", MarcusNPC.ENTITY_TYPE)
        registerNPC("kain", KainNPC.ENTITY_TYPE)
        registerNPC("gaster", GasterNPC.ENTITY_TYPE)
        registerAttributes()
    }

    fun <T : PassiveEntity> registerNPC(name: String, entityType: EntityType<T>): EntityType<T> {
        npcTypes[name] = entityType
        return Registry.register(Registries.ENTITY_TYPE, Identifier("triadamira", name), entityType)
    }

    private fun registerAttributes() {
        FabricDefaultAttributeRegistry.register(ElzaNPC.ENTITY_TYPE, ElzaNPC.createMobAttributes())
        FabricDefaultAttributeRegistry.register(MarcusNPC.ENTITY_TYPE, MarcusNPC.createMobAttributes())
        FabricDefaultAttributeRegistry.register(KainNPC.ENTITY_TYPE, KainNPC.createMobAttributes())
        FabricDefaultAttributeRegistry.register(GasterNPC.ENTITY_TYPE, GasterNPC.createMobAttributes())
    }

    fun getNpcType(name: String): EntityType<out PassiveEntity>? {
        return npcTypes[name]
    }

    fun getNpcNames(): Set<String> {
        return npcTypes.keys
    }
}
