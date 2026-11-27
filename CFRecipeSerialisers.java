package net.atired.creaturefeature.init;

import com.mojang.serialization.MapCodec;
import java.util.function.Supplier;
import net.atired.creaturefeature.CreatureFeature;
import net.atired.creaturefeature.recipe.FlowerCloneRecipe;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Patched: the original used StreamCodec.unit(new FlowerCloneRecipe()), which only
 * accepts that exact instance, while MapCodec.unit(FlowerCloneRecipe::new) builds a
 * fresh instance on every datapack load. Recipe sync to the client then failed with
 * "Can't encode FlowerCloneRecipe@x, expected FlowerCloneRecipe@y" and kicked the player.
 * The stream codec now writes nothing and reads a fresh instance, like vanilla special recipes.
 */
public class CFRecipeSerialisers<T extends Recipe<?>> {
    public static final DeferredRegister<RecipeSerializer<?>> RECIPES =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, "creaturefeature");

    private static final StreamCodec<RegistryFriendlyByteBuf, FlowerCloneRecipe> FLOWER_CLONE_STREAM_CODEC =
            StreamCodec.of((buf, recipe) -> {}, buf -> new FlowerCloneRecipe());

    public static Supplier<RecipeSerializer<FlowerCloneRecipe>> FLOWER_CLONE = RECIPES.register(
            "crafting_special_flowerclone",
            () -> new RecipeSerializer<>(MapCodec.unit(FlowerCloneRecipe::new), FLOWER_CLONE_STREAM_CODEC));

    static <S extends RecipeSerializer<T>, T extends Recipe<?>> S register(String name, S serializer) {
        return Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, CreatureFeature.getId(name), serializer);
    }

    public static void init() {
    }
}
