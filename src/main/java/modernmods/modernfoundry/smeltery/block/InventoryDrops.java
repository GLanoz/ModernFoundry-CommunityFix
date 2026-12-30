package modernmods.modernfoundry.smeltery.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.items.IItemHandler;

/** Only for the internal melting slots and duct filter, never an external capability. */
public final class InventoryDrops {
  private InventoryDrops() {}

  public static void release(Level level, BlockPos pos, IItemHandler inventory) {
    for (int slot = inventory.getSlots() - 1; slot >= 0; --slot) {
      ItemStack stack = inventory.extractItem(slot, Integer.MAX_VALUE, false);
      if (!stack.isEmpty()) {
        Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), stack);
      }
    }
  }
}
