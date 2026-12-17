package net.shirojr.titanfabric.block.custom;

import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class TitanFabricOreBlock extends DropExperienceBlock {
    public TitanFabricOreBlock(BlockBehaviour.Properties settings, int minXp, int maxXp) {
        super(UniformInt.of(minXp, maxXp), settings);
    }
}
