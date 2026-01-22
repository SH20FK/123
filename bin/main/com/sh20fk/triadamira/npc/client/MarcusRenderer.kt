package com.sh20fk.triadamira.npc.client

import com.sh20fk.triadamira.npc.MarcusNPC
import net.minecraft.client.render.entity.EntityRendererFactory
import software.bernie.geckolib.renderer.GeoEntityRenderer

class MarcusRenderer(ctx: EntityRendererFactory.Context) : GeoEntityRenderer<MarcusNPC>(ctx, MarcusModel()) {
    init {
        shadowRadius = 0.5f
    }
}
