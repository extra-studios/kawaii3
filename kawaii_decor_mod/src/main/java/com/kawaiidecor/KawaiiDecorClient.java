package com.kawaiidecor;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

/** Client-only setup: lets the showcase PC's glass panels be see-through. */
public class KawaiiDecorClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        BlockRenderLayerMap.INSTANCE.putBlock(
                Registries.BLOCK.get(new Identifier(KawaiiDecor.MOD_ID, "showcase_pc")),
                RenderLayer.getTranslucent());
    }
}
