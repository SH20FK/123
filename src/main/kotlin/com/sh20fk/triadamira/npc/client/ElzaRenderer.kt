package com.sh20fk.triadamira.npc.client

import com.sh20fk.triadamira.npc.ElzaNPC
import net.minecraft.client.render.entity.EntityRendererFactory
import software.bernie.geckolib.renderer.GeoEntityRenderer

class ElzaRenderer(ctx: EntityRendererFactory.Context) : GeoEntityRenderer<ElzaNPC>(ctx, ElzaModel()) {
    init {
        shadowRadius = 0.5f
    }
}
