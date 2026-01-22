package com.sh20fk.triadamira.npc.client

import com.sh20fk.triadamira.npc.GasterNPC
import net.minecraft.util.Identifier
import software.bernie.geckolib.model.GeoModel

class GasterModel : GeoModel<GasterNPC>() {
    override fun getModelResource(animatable: GasterNPC): Identifier {
        return Identifier("triadamira", "geo/npc_model.geo.json")
    }

    override fun getTextureResource(animatable: GasterNPC): Identifier {
        return Identifier("triadamira", "textures/entity/gaster.png")
    }

    override fun getAnimationResource(animatable: GasterNPC): Identifier {
        return Identifier("triadamira", "animations/npc_animations_empty.json")
    }
}
