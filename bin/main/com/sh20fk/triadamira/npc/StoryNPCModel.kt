package com.sh20fk.triadamira.npc

import net.minecraft.util.Identifier
import software.bernie.geckolib.model.GeoModel

class StoryNPCModel : GeoModel<StoryNPC>() {
    override fun getModelResource(animatable: StoryNPC): Identifier {
        return Identifier("triadamira", "geo/npc_model.geo.json")
    }

    override fun getTextureResource(animatable: StoryNPC): Identifier {
        val skinName = animatable.skinName.ifBlank { "elza" }
        return Identifier("triadamira", "textures/entity/$skinName.png")
    }

    override fun getAnimationResource(animatable: StoryNPC): Identifier {
        return Identifier("triadamira", "animations/npc_animations_empty.json")
    }
}
