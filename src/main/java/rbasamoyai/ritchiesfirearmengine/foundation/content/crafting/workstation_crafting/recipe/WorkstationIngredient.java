package rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import rbasamoyai.ritchiesfirearmengine.foundation.content.crafting.workstation_crafting.menu.GenericWorkstationMenu;
import rbasamoyai.ritchiesfirearmengine.utils.RFEByteBufCodecUtils;

import java.util.Optional;
import java.util.function.Predicate;

public record WorkstationIngredient(Ingredient ingredient, int consumedCount, boolean catalyst, int displayX, int displayY,
                                    Optional<ResourceLocation> icon, Optional<String> slotText)
        implements Predicate<ItemStack> {

    public static final Codec<WorkstationIngredient> CODEC = RecordCodecBuilder.create(o -> o.group(
            Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(WorkstationIngredient::ingredient),
            Codec.intRange(1, 99).optionalFieldOf("consumed_count", 1).forGetter(WorkstationIngredient::consumedCount),
            Codec.BOOL.optionalFieldOf("catalyst", false).forGetter(WorkstationIngredient::catalyst),
            Codec.intRange(GenericWorkstationMenu.MIN_SLOT_X, GenericWorkstationMenu.MAX_SLOT_X).fieldOf("display_x").forGetter(WorkstationIngredient::displayX),
            Codec.intRange(GenericWorkstationMenu.MIN_SLOT_Y, GenericWorkstationMenu.MAX_SLOT_Y).fieldOf("display_y").forGetter(WorkstationIngredient::displayY),
            ResourceLocation.CODEC.optionalFieldOf("icon").forGetter(WorkstationIngredient::icon),
            Codec.STRING.optionalFieldOf("slot_text").forGetter(WorkstationIngredient::slotText)
    ).apply(o, WorkstationIngredient::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, WorkstationIngredient> STREAM_CODEC = RFEByteBufCodecUtils.composite7(
            Ingredient.CONTENTS_STREAM_CODEC, WorkstationIngredient::ingredient,
            ByteBufCodecs.VAR_INT, WorkstationIngredient::consumedCount,
            ByteBufCodecs.BOOL, WorkstationIngredient::catalyst,
            ByteBufCodecs.VAR_INT, WorkstationIngredient::displayX,
            ByteBufCodecs.VAR_INT, WorkstationIngredient::displayY,
            ByteBufCodecs.optional(ResourceLocation.STREAM_CODEC), WorkstationIngredient::icon,
            ByteBufCodecs.optional(ByteBufCodecs.STRING_UTF8), WorkstationIngredient::slotText,
            WorkstationIngredient::new);

    @Override
    public boolean test(ItemStack itemStack) {
        return this.ingredient.test(itemStack) && this.consumedCount <= itemStack.getCount();
    }

    public boolean testTypeOnly(ItemStack itemStack) { return this.ingredient.test(itemStack); }

}
