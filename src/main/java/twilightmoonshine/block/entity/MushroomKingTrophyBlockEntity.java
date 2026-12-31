package twilightmoonshine.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import twilightmoonshine.TwilightMoonshine;

public class MushroomKingTrophyBlockEntity extends BlockEntity {

    public MushroomKingTrophyBlockEntity(BlockPos pos, BlockState state) {
        super(TwilightMoonshine.MUSHROOM_KING_TROPHY_BLOCK_ENTITY.get(), pos, state);
    }
}
