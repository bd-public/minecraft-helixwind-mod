package dev.helix.compat;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/**
 * The SMFT AgriCraft port builds separate instances for its JSON and unit stream codecs.
 * All instances of this stateless recipe describe exactly the same operation on the wire.
 */
@Pseudo
@Mixin(targets="com.agricraft.agricraft.common.item.crafting.MagnifyingHelmetRecipe",remap=false)
public abstract class MagnifyingRecipeMixin {
    @Override public boolean equals(Object other) {
        return other != null && getClass() == other.getClass();
    }
    @Override public int hashCode() { return getClass().hashCode(); }
}
