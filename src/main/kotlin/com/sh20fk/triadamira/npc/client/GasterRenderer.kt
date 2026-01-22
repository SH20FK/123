package com.sh20fk.triadamira.npc.client

import com.sh20fk.triadamira.npc.GasterNPC
import net.minecraft.client.render.entity.EntityRendererFactory
import software.bernie.geckolib.renderer.GeoEntityRenderer

class GasterRenderer(ctx: EntityRendererFactory.Context) : GeoEntityRenderer<GasterNPC>(ctx, GasterModel()) {
    init {
        shadowRadius = 0.5f
    }
}
