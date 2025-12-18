package net.zz.zzeh;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(zzeh.MODID)
public class zzeh
{
    public static final String MODID = "zzeh";
    public zzeh(FMLJavaModLoadingContext context)
    {
        IEventBus modEventBus = context.getModEventBus();
        blocks.BLOCKS.register(modEventBus);
        items.ITEMS.register(modEventBus);
        MinecraftForge.EVENT_BUS.register(this);
        context.registerConfig(ModConfig.Type.COMMON,Config.SPEC);
    }
}