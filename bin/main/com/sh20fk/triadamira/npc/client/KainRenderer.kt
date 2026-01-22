package com.sh20fk.triadamira.npc.client

import com.sh20fk.triadamira.npc.KainNPC
import net.minecraft.client.render.entity.EntityRendererFactory
import software.bernie.geckolib.renderer.GeoEntityRenderer

class KainRenderer(ctx: EntityRendererFactory.Context) : GeoEntityRenderer<KainNPC>(ctx, KainModel()) {
    init {
        shadowRadius = 0.5f
    }
}
