package modernmods.modernfoundry.shared.block;

import modernmods.hilt.block.InventoryBlock;
import modernmods.modernfoundry.shared.block.entity.TableBlockEntity;
import modernmods.modernfoundry.smeltery.block.entity.HeaterBlockEntity;
import modernmods.modernfoundry.smeltery.block.entity.component.DuctBlockEntity;
import modernmods.modernfoundry.smeltery.block.entity.controller.HeatingStructureBlockEntity;
import modernmods.modernfoundry.smeltery.block.entity.controller.MelterBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.IItemHandlerModifiable;

/** Drop the old block entity's storage, never a capability of the replacement block. */
public abstract class OwnedInventoryBlock extends InventoryBlock {
  protected OwnedInventoryBlock(Properties properties) {
    super(properties);
  }

  @Override
  public void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moving) {
    if (!level.isClientSide && !state.is(next.getBlock())) {
      BlockEntity owner = level.getBlockEntity(pos);
      if (owner instanceof TableBlockEntity table) {
        // The real slots exclude recipe previews and adjacent inventories. Sided
        // handlers may expose only the output of a casting table or casting tank.
        Containers.dropContents(level, pos, table);
        table.clearContent();
      } else if (owner instanceof HeatingStructureBlockEntity controller) {
        dropOwned(level, pos, controller.getMeltingInventory());
      } else if (owner instanceof MelterBlockEntity melter) {
        dropOwned(level, pos, melter.getItemHandler());
      } else if (owner instanceof DuctBlockEntity duct) {
        dropOwned(level, pos, duct.getItemHandler());
      } else if (owner instanceof HeaterBlockEntity heater) {
        dropOwned(level, pos, heater.getItemHandler());
      }
    }
    super.onRemove(state, level, pos, next, moving);
  }

  /** Hilt looks up the new state's capability here. The old inventory was handled above. */
  @Override
  protected final void dropInventoryItems(BlockState state, Level level, BlockPos pos, IItemHandler handler) {}

  public static void dropOwned(Level level, BlockPos pos, IItemHandlerModifiable handler) {
    if (level.isClientSide) return;
    for (int slot = handler.getSlots() - 1; slot >= 0; --slot) {
      ItemStack stored = handler.getStackInSlot(slot);
      if (!stored.isEmpty()) {
        // Extraction limits apply to automation, not destruction of the owner.
        ItemStack drop = stored.copy();
        handler.setStackInSlot(slot, ItemStack.EMPTY);
        Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), drop);
      }
    }
  }
}
