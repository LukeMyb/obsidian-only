package com.example.obsidian_only.mixin;

import net.minecraft.network.ClientConnection;
import net.minecraft.server.PlayerManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerManager.class)
public class PlayerSpawnMixin {

    @Inject(method = "onPlayerConnect", at = @At("TAIL"))
    private void forceSurfaceSpawnOnConnect(ClientConnection connection, ServerPlayerEntity player, CallbackInfo ci) {
        ServerWorld world = player.getServerWorld();
        BlockPos currentPos = player.getBlockPos();
        BlockPos topPos = world.getTopPosition(Heightmap.Type.MOTION_BLOCKING, currentPos);
        player.teleport(world, topPos.getX() + 0.5, topPos.getY(), topPos.getZ() + 0.5, player.yaw, player.pitch);
    }

    @Inject(method = "respawnPlayer", at = @At("TAIL"))
    private void forceSurfaceSpawnOnRespawn(ServerPlayerEntity player, boolean alive, CallbackInfoReturnable<ServerPlayerEntity> cir) {
        ServerPlayerEntity newPlayer = cir.getReturnValue();
        ServerWorld world = newPlayer.getServerWorld();
        BlockPos currentPos = newPlayer.getBlockPos();
        BlockPos topPos = world.getTopPosition(Heightmap.Type.MOTION_BLOCKING, currentPos);
        newPlayer.teleport(world, topPos.getX() + 0.5, topPos.getY(), topPos.getZ() + 0.5, newPlayer.yaw, newPlayer.pitch);
    }
}