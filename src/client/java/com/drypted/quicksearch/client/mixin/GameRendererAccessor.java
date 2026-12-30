package com.drypted.quicksearch.client.mixin;

//? if >=1.21.6 {
import com.mojang.blaze3d.resource.CrossFrameResourcePool;
//?}
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
//? if >=1.21.6 {
import org.spongepowered.asm.mixin.gen.Accessor;
//?}

@Mixin(GameRenderer.class)
public interface GameRendererAccessor
{
    //? if >=1.21.6 {
    @Accessor("resourcePool")
    CrossFrameResourcePool quicksearch$getResourcePool();
    //?}
}
