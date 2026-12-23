package rbasamoyai.ritchiesfirearmengine.network;

import net.minecraft.network.PacketListener;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.player.Player;
import rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.menu.GenericWorkstationMenu;

import java.util.concurrent.Executor;

public record ServerboundSetWorkstationRunningPacket(boolean start) implements RFEPacket {

    public static final StreamCodec<RegistryFriendlyByteBuf, ServerboundSetWorkstationRunningPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, ServerboundSetWorkstationRunningPacket::start,
            ServerboundSetWorkstationRunningPacket::new);

    @Override
    public void handle(Executor exec, PacketListener listener, Player player) {
        exec.execute(() -> {
            if (player.containerMenu instanceof GenericWorkstationMenu workstationMenu)
                workstationMenu.setWorkstationRunningOnServer(this.start);
        });
    }

}
