package com.example.obsidian_only.mixin;

import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.world.chunk.ProtoChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ProtoChunk.class)
public class ExampleMixin {
	@ModifyVariable(method = "setBlockState", at = @At("HEAD"), argsOnly = true)
	private BlockState injectSetBlockState(BlockState state) {
		// ★追加：空気は最初から除外して無駄な処理を省く
		if (state == null || state.isAir()) return state;

		Block block = state.getBlock();

		// 超高速化パス（ワールドの99%を占めるブロックを最初に判定し、重い処理を回避）
		if (block == Blocks.STONE || block == Blocks.DIRT || block == Blocks.GRASS_BLOCK ||
				block == Blocks.NETHERRACK || block == Blocks.END_STONE || block == Blocks.GRAVEL ||
				block == Blocks.SAND || block == Blocks.WATER || block == Blocks.LAVA || block == Blocks.BEDROCK) {

			if (block == Blocks.WATER || block == Blocks.LAVA || block == Blocks.BEDROCK) {
				return state;
			}
			return Blocks.OBSIDIAN.getDefaultState();
		}

		// 地中スポーン対策（草や花など、元々当たり判定がないブロックは空気に変える）
		if (!state.getMaterial().isSolid()) {
			return Blocks.AIR.getDefaultState();
		}

		// 必須ブロックの保護
		if (block == Blocks.OBSIDIAN || block == Blocks.END_PORTAL_FRAME || block == Blocks.END_PORTAL) {
			return state;
		}

		// 残りのごくわずかな未知のブロックのみ、重い判定（instanceof）を行う
		if (!(block instanceof BlockEntityProvider)) {
			return Blocks.OBSIDIAN.getDefaultState();
		}

		return state;
	}
}