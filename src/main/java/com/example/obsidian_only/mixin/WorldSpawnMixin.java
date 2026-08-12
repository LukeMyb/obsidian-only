package com.example.obsidian_only.mixin;

import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ServerWorld.class)
public class WorldSpawnMixin {

    @ModifyVariable(method = "setSpawnPos", at = @At("HEAD"), argsOnly = true)
    private BlockPos adjustSpawnHeight(BlockPos pos) {
        ServerWorld world = (ServerWorld) (Object) this;

        // 地形が未生成の時は、プレビューが黒くならないよう上空(Y=255)に仮置きする
        if (!world.isChunkLoaded(pos)) {
            return new BlockPos(pos.getX(), 255, pos.getZ());
        }

        BlockPos topPos = world.getTopPosition(Heightmap.Type.MOTION_BLOCKING, pos);

        if (topPos.getY() > 0) {
            return new BlockPos(pos.getX(), topPos.getY(), pos.getZ());
        }

        return pos;
    }
}