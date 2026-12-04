package dev.nova.mixin;

import dev.nova.Nova;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public class MinecraftMixin {
    @Inject(method = "shouldEntityAppearGlowing", at = @At("HEAD"), cancellable = true)
    private void nova$esp(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (Nova.ESP.enabled && entity instanceof LivingEntity) cir.setReturnValue(true);
    }
}
