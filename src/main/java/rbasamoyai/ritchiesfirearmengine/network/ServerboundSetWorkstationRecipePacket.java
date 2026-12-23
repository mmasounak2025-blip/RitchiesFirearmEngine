package rbasamoyai.ritchiesfirearmengine.network;

import net.minecraft.network.PacketListener;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.jetbrains.annotations.Nullable;
import rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.menu.GenericWorkstationMenu;

import java.util.Optional;
import java.util.concurrent.Executor;

public record ServerboundSetWorkstationRecipePacket(Optional<ResourceLocation> recipeId) implements RFEPacket {

    public static final StreamCodec<RegistryFriendlyByteBuf, ServerboundSetWorkstationRecipePacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.optional(ResourceLocation.STREAM_CODEC), ServerboundSetWorkstationRecipePacket::recipeId,
            ServerboundSetWorkstationRecipePacket::new);

    public static ServerboundSetWorkstationRecipePacket fromRecipeHolder(@Nullable RecipeHolder<?> recipeHolder) {
        Optional<ResourceLocation> optional = Optional.ofNullable(recipeHolder).map(RecipeHolder::id);
        return new ServerboundSetWorkstationRecipePacket(optional);
    }

    @Override
    public void handle(Executor exec, PacketListener listener, Player player) {
        exec.execute(() -> {
            if (player.containerMenu instanceof GenericWorkstationMenu workstationMenu)
                workstationMenu.setCurrentRecipeOnServer(this.recipeId.orElse(null));
        });
    }

}
