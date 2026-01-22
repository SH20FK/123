package com.sh20fk.triadamira.npc.client

import com.sh20fk.triadamira.npc.MarcusNPC
import net.minecraft.util.Identifier
import software.bernie.geckolib.model.GeoModel

class MarcusModel : GeoModel<MarcusNPC>() {
    override fun getModelResource(animatable: MarcusNPC): Identifier {
        return Identifier("triadamira", "geo/npc_model.geo.json")
    }

    override fun getTextureResource(animatable: MarcusNPC): Identifier {
        return Identifier("triadamira", "textures/entity/marcus.png")
    }

    override fun getAnimationResource(animatable: MarcusNPC): Identifier {
        return Identifier("triadamira", "animations/npc_animations_empty.json")
    }
}
