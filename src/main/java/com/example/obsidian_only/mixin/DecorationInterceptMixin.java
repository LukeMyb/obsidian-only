package com.example.obsidian_only.mixin;

import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.world.chunk.ProtoChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

// 装飾処理でブロックが配置される際の受け皿となるクラスをターゲットにします
@Mixin(ProtoChunk.class)
public class DecorationInterceptMixin {

    // ブロックが配置される瞬間に割り込み、条件に合わないものを弾きます
    @ModifyVariable(method = "setBlockState", at = @At("HEAD"), argsOnly = true)
    private BlockState interceptDecoration(BlockState state) {
        if (state == null || state.isAir()) return state;

        Block block = state.getBlock();

        // 木の生成アルゴリズムが地面を認識できるよう、ベースとなるブロックは一旦そのまま通す
        if (block == Blocks.GRASS_BLOCK || block == Blocks.DIRT || block == Blocks.STONE ||
                block == Blocks.CRIMSON_NYLIUM || block == Blocks.WARPED_NYLIUM || block == Blocks.SAND || block == Blocks.GRAVEL || block == Blocks.CLAY) {
            return state;
        }

        // 必須ブロック（水、溶岩、岩盤、ポータルなど）はそのまま通す
        if (block == Blocks.WATER || block == Blocks.LAVA || block == Blocks.BEDROCK ||
                block == Blocks.END_PORTAL_FRAME || block == Blocks.END_PORTAL || block == Blocks.OBSIDIAN) {
            return state;
        }

        // チェストやスポナーなどのブロックエンティティはそのまま通す
        if (block instanceof BlockEntityProvider) {
            return state;
        }

        // 葉っぱ、草、つるなどの非固体ブロックは空気に変換して消し飛ばす
        if (!state.getMaterial().isSolid()) {
            return Blocks.AIR.getDefaultState();
        }

        // 木の幹など、それ以外の固体ブロックはすべて黒曜石に変換する
        return Blocks.OBSIDIAN.getDefaultState();
    }
}