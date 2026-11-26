package net.zz.zzeh;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.zz.zzeh.block.ExtremeIce;
import net.zz.zzeh.block.ExtremeIceW;

public class blocks
{
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS,zzeh.MODID);
    public static final RegistryObject<Block> EXTREME_ICE = registerBlock("extreme_ice",ExtremeIce::new);
    public static final RegistryObject<Block> EXTREME_ICEW = registerBlock("extreme_icew",ExtremeIceW::new);
    private static <T extends Block> RegistryObject<T> registerBlock(String name, java.util.function.Supplier<T> blockSupplier) {
        RegistryObject<T> block = BLOCKS.register(name, blockSupplier);
        items.ITEMS.register(name,() -> new BlockItem(block.get(), new Item.Properties()));
        return block;
    }
}
