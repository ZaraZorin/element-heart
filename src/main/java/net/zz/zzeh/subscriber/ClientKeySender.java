package net.zz.zzeh.subscriber;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.TickEvent.ClientTickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.zz.zzeh.ModNetwork;
import net.zz.zzeh.KeyHoldPacket;

@Mod.EventBusSubscriber(modid = "zzeh", value = Dist.CLIENT)
public class ClientKeySender {
    private static boolean wcd = false;
    private static boolean wvd = false;

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        boolean icd = ClientKeyReg.KEY_SKILL.get().isDown();
        boolean ivd = ClientKeyReg.KEY_ACT.get().isDown();
        if (icd != wcd) {
            if (icd) {
                ModNetwork.CHANNEL.sendToServer(new KeyHoldPacket(true,'c'));
            } else {
                ModNetwork.CHANNEL.sendToServer(new KeyHoldPacket(false,'c'));
            }
            wcd = icd;
        }
        if (ivd != wvd) {
            if (ivd) {
                ModNetwork.CHANNEL.sendToServer(new KeyHoldPacket(true,'v'));
            } else {
                ModNetwork.CHANNEL.sendToServer(new KeyHoldPacket(false,'v'));
            }
            wvd = ivd;
        }
    }
}
