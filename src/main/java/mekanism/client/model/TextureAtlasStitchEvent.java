package mekanism.client.model;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.client.renderer.texture.TextureAtlas;

public interface TextureAtlasStitchEvent {
    Event<TextureAtlasStitchEvent> EVENT = EventFactory.createArrayBacked(TextureAtlasStitchEvent.class, events -> (atlas) -> {
        for(TextureAtlasStitchEvent event : events) {
            event.onTextureAtlasStitch(atlas);
        }
    });

    void onTextureAtlasStitch(TextureAtlas atlas);
}
