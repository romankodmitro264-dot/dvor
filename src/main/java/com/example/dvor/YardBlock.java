package com.example.dvor;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Лавочка и турник: правый клик даёт эффект. */
public class YardBlock extends Block {
    private final Holder<MobEffect> effect;
    private final int duration;
    private final VoxelShape shape;

    public YardBlock(Properties properties, Holder<MobEffect> effect, int duration, VoxelShape shape) {
        super(properties);
        this.effect = effect;
        this.duration = duration;
        this.shape = shape;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shape;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide()) {
            player.addEffect(new MobEffectInstance(effect, duration, 0));
        }
        return InteractionResult.SUCCESS;
    }
}
