package twilightmoonshine.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import twilightforest.block.entity.spawner.BossSpawnerBlockEntity;
import twilightmoonshine.TwilightMoonshine;
import twilightmoonshine.entity.MushroomKing;

public class MushroomKingBossSpawnerBlockEntity extends BossSpawnerBlockEntity<MushroomKing> {
    public MushroomKingBossSpawnerBlockEntity(BlockPos pos, BlockState state) {
        super(TwilightMoonshine.MUSHROOM_KING_BOSS_SPAWNER_BLOCK_ENTITY.get(), TwilightMoonshine.MUSHROOM_KING.get(), pos, state);
    }

    @Override
    protected int getRange() {
        return 12;
    }

    @Override
    public boolean anyPlayerInRange(Level level) {
        Player player = level.getNearestPlayer(
            this.getBlockPos().getX() + 0.5D,
            this.getBlockPos().getY() + 0.5D,
            this.getBlockPos().getZ() + 0.5D,
            this.getRange(),
            false
        );
        return player != null && Math.abs(player.getY() - this.getBlockPos().getY()) <= 5.0D;
    }

    @Override
    public ParticleOptions getSpawnerParticle() {
        return ParticleTypes.WITCH;
    }

    @Override
    protected void initializeCreature(MushroomKing myCreature) {
        super.initializeCreature(myCreature);
        myCreature.setPersistenceRequired();
    }
}
