package com.example.obsidian_only.mixin;

import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.ChunkRegion;
import net.minecraft.world.gen.StructureAccessor;
import net.minecraft.world.gen.chunk.ChunkGenerator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// チャンク生成の全体を管理するクラスをターゲットにします
@Mixin(ChunkGenerator.class)
public class ExampleMixin {

	// 地形と装飾（木や鉱石など）がすべて配置し終わった瞬間に割り込みます
	@Inject(method = "generateFeatures", at = @At("TAIL"))
	private void sweepChunkAndReplace(ChunkRegion region, StructureAccessor accessor, CallbackInfo ci) {
		// 現在処理しているチャンクの開始座標を取得
		int startX = region.getCenterChunkX() * 16;
		int startZ = region.getCenterChunkZ() * 16;

		// メモリ消費を抑えるための再利用可能な座標変数
		BlockPos.Mutable pos = new BlockPos.Mutable();

		// 1チャンク全体（16 x 256 x 16）を一括スキャン
		for (int x = 0; x < 16; x++) {
			for (int z = 0; z < 16; z++) {
				for (int y = 0; y < 256; y++) {
					pos.set(startX + x, y, startZ + z);
					BlockState state = region.getBlockState(pos);

					// 空気ブロックならスキップ（超高速化）
					if (state.isAir()) continue;

					Block block = state.getBlock();

					// 例外ルール（絶対に残すもの）
					if (block == Blocks.WATER || block == Blocks.LAVA || block == Blocks.BEDROCK ||
							block == Blocks.END_PORTAL_FRAME || block == Blocks.END_PORTAL || block == Blocks.OBSIDIAN) {
						continue;
					}

					// ブロックエンティティ（チェスト、スポナー、かまどなど）は残す
					if (block instanceof BlockEntityProvider) {
						continue;
					}

					// 草、花、雪などの非固体ブロック（当たり判定がないもの）は空気に変え、地表のスポーン空間を確保する
					if (!state.getMaterial().isSolid()) {
						region.setBlockState(pos, Blocks.AIR.getDefaultState(), 3);
					} else {
						// それ以外のすべてのブロック（石、土、木、ネザーラックなど）は黒曜石にする
						region.setBlockState(pos, Blocks.OBSIDIAN.getDefaultState(), 3);
					}
				}
			}
		}
	}
}