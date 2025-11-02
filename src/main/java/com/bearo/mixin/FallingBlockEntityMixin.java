package com.bearo.mixin;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.FallingBlockEntity;
import net.minecraft.fluid.FluidState;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.dimension.DimensionTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FallingBlockEntity.class)
public abstract class FallingBlockEntityMixin extends Entity {
    public FallingBlockEntityMixin(EntityType<?> type, World world) {
        super(type, world);
    }

    @Inject(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/FallingBlockEntity;setVelocity(Lnet/minecraft/util/math/Vec3d;)V", ordinal = 0))
    private void coolGravityShitLol(CallbackInfo ci) {
        World world = this.getEntityWorld();

        if (world.isClient()) {
            return;
        }

        BlockPos pos = this.getBlockPos();
        FluidState fluidState = world.getFluidState(pos);
        Vec3d velocity = this.getVelocity();

        var inWater = fluidState.isIn(FluidTags.WATER);
        var inLava = fluidState.isIn(FluidTags.LAVA);
        var inEnd = world.getDimensionEntry().matchesKey(DimensionTypes.THE_END);

        if (inEnd) {
            var newY = -velocity.y * 0.5;
            this.setVelocity(velocity.x * 0.95, newY, velocity.z * 0.95);
        } else if (inWater) {
            this.setVelocity(velocity.x * 0.95, velocity.y * 0.25, velocity.z * 0.95);
        } else if (inLava) {
            this.setVelocity(velocity.x * 0.95, velocity.y * 0.4, velocity.z * 0.95);
        }
    }
}