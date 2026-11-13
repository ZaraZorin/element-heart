package net.zz.zzeh;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public class ModNetwork {
    private static final String PROTOCOL_VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
        new ResourceLocation(zzeh.MODID, "main"),
        () -> PROTOCOL_VERSION,
        PROTOCOL_VERSION::equals,
        PROTOCOL_VERSION::equals
    );

    public static void register() {
        int id = 0; // 数据包的唯一ID
        CHANNEL.registerMessage(
            id++,
            KeyHoldPacket.class,
            KeyHoldPacket::encode,      // 编码器
            KeyHoldPacket::decode,      // 解码器
            KeyHoldPacket::handle       // 处理器
        );
    }
}