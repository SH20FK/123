package com.sh20fk.triadamira.npc.client

import com.sh20fk.triadamira.npc.KainNPC
import net.minecraft.util.Identifier
import software.bernie.geckolib.model.GeoModel

class KainModel : GeoModel<KainNPC>() {
    override fun getModelResource(animatable: KainNPC): Identifier {
        return Identifier("triadamira", "geo/npc_model.geo.json")
    }

    override fun getTextureResource(animatable: KainNPC): Identifier {
        return Identifier("triadamira", "textures/entity/kain.png")
    }

    override fun getAnimationResource(animatable: KainNPC): Identifier {
        return Identifier("triadamira", "animations/npc_animations_empty.json")
    }
}
