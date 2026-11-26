package net.zz.zzeh.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class ExtremeIceW extends Block {
    public ExtremeIceW(){
        super(BlockBehaviour.Properties.of()
                .strength(6F, 12F)
                .friction(1.0F).noLootTable().noOcclusion().isViewBlocking((s, l, p) -> false));
    }
}
