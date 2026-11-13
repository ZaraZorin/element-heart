package net.zz.zzeh;

import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

public class KeyHoldPacket {
    private final boolean isHolding;
    private final char key;

    public KeyHoldPacket(boolean isHolding,char key) {
        this.isHolding = isHolding;
        this.key = key;
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeBoolean(isHolding);
        buf.writeChar(key);
    }

    public static KeyHoldPacket decode(FriendlyByteBuf buf) {
        return new KeyHoldPacket(buf.readBoolean(),buf.readChar());
    }

    public void handle(Supplier<NetworkEvent.Context> ctx){
        ctx.get().enqueueWork(() -> {
            ServerPlayer sender = ctx.get().getSender();
            if (sender == null) return;
            if (this.isHolding) {
                if(this.key=='c')
                {
                    KeyHoldStatus.ch.add(sender.getUUID());
                }
                else if(this.key=='v')
                {
                    KeyHoldStatus.vh.add(sender.getUUID());
                }
            } else {
                if(this.key=='c')
                {
                    KeyHoldStatus.ch.remove(sender.getUUID());
                }
                else if(this.key=='v')
                {
                    KeyHoldStatus.vh.remove(sender.getUUID());
                }
            }
        });
        ctx.get().setPacketHandled(true);
    }
}