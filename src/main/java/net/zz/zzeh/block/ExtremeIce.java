package net.zz.zzeh.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class ExtremeIce extends Block {
    public ExtremeIce(){
        super(BlockBehaviour.Properties.of()
                .strength(8F, 15F)
                .friction(0.9F).noLootTable().noOcclusion().isViewBlocking((s, l, p) -> false));
    }
}
