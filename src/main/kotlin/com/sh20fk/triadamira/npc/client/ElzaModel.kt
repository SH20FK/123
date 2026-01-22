package com.sh20fk.triadamira.npc.client

import com.sh20fk.triadamira.npc.ElzaNPC
import net.minecraft.util.Identifier
import software.bernie.geckolib.model.GeoModel

class ElzaModel : GeoModel<ElzaNPC>() {
    override fun getModelResource(animatable: ElzaNPC): Identifier {
        return Identifier("triadamira", "geo/npc_model.geo.json")
    }

    override fun getTextureResource(animatable: ElzaNPC): Identifier {
        return Identifier("triadamira", "textures/entity/elza.png")
    }

    override fun getAnimationResource(animatable: ElzaNPC): Identifier {
        return Identifier("triadamira", "animations/npc_animations.json")
    }
}
