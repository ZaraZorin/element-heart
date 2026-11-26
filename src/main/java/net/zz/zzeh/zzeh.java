package net.zz.zzeh;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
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
        modEventBus.addListener(this::addCreative);
        context.registerConfig(ModConfig.Type.COMMON,Config.SPEC);
        ModNetwork.register();
    }
    private void addCreative(BuildCreativeModeTabContentsEvent event)
    {
        if(event.getTabKey() == CreativeModeTabs.COMBAT)
        {
            event.accept(items.FROST_HEART);
        }
        if(event.getTabKey() == CreativeModeTabs.INGREDIENTS)
        {
            event.accept(items.FROST_CORE);
        }
        if(event.getTabKey() == CreativeModeTabs.BUILDING_BLOCKS)
        {
            event.accept(blocks.EXTREME_ICE.get().asItem());
            event.accept(blocks.EXTREME_ICEW.get().asItem());
        }
    }
}