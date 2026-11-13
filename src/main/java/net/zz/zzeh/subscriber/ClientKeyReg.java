package net.zz.zzeh.subscriber;

import org.lwjgl.glfw.GLFW;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.common.util.Lazy;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.zz.zzeh.zzeh;

@Mod.EventBusSubscriber(modid = zzeh.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientKeyReg {
        public static final Lazy<KeyMapping> KEY_SKILL = Lazy.of(() -> new KeyMapping(
        "key.zzeh.skill",
        InputConstants.Type.KEYSYM,
        GLFW.GLFW_KEY_C,
        "key.categories.misc"
    ));
        public static final Lazy<KeyMapping> KEY_ACT = Lazy.of(() -> new KeyMapping(
        "key.zzeh.act",
        InputConstants.Type.KEYSYM,
        GLFW.GLFW_KEY_V,
        "key.categories.misc"
    ));
    @SubscribeEvent
    public static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(KEY_SKILL.get());
        event.register(KEY_ACT.get());
    }
}