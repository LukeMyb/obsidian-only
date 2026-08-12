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

// プレイヤーのログインやリスポーンを管理するクラスをターゲットにします
@Mixin(PlayerManager.class)
public class PlayerSpawnMixin {

    // ワールドに参加した直後に処理を割り込ませます
    @Inject(method = "onPlayerConnect", at = @At("TAIL"))
    private void forceSurfaceSpawnOnConnect(ClientConnection connection, ServerPlayerEntity player, CallbackInfo ci) {
        ServerWorld world = player.getServerWorld();
        BlockPos currentPos = player.getBlockPos();
        
        // 現在のX, Z座標における、空に一番近いブロックの座標を取得
        BlockPos topPos = world.getTopPosition(Heightmap.Type.MOTION_BLOCKING, currentPos);
        
        // プレイヤーを強制的にその高さ（地表）へテレポートさせて位置を確定
        player.teleport(world, topPos.getX() + 0.5, topPos.getY(), topPos.getZ() + 0.5, player.yaw, player.pitch);
    }

    // 死亡後のリスポーン時にも同じ処理を行います
    @Inject(method = "respawnPlayer", at = @At("TAIL"))
    private void forceSurfaceSpawnOnRespawn(ServerPlayerEntity player, boolean alive, CallbackInfoReturnable<ServerPlayerEntity> cir) {
        ServerPlayerEntity newPlayer = cir.getReturnValue(); // リスポーン後の新しいプレイヤーデータ
        ServerWorld world = newPlayer.getServerWorld();
        BlockPos currentPos = newPlayer.getBlockPos();
        
        BlockPos topPos = world.getTopPosition(Heightmap.Type.MOTION_BLOCKING, currentPos);
        newPlayer.teleport(world, topPos.getX() + 0.5, topPos.getY(), topPos.getZ() + 0.5, newPlayer.yaw, newPlayer.pitch);
    }
}