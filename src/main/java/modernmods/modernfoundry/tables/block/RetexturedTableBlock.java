package modernmods.modernfoundry.tables.block;

import net.neoforged.neoforge.items.IItemHandler;
import net.minecraft.world.Containers;
import modernmods.modernfoundry.tables.block.entity.table.RetexturedTableBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import modernmods.hilt.block.RetexturedBlock;
import modernmods.hilt.util.RetexturedHelper;

import javax.annotation.Nullable;
import java.util.List;

public abstract class RetexturedTableBlock extends TabbedTableBlock {
  public RetexturedTableBlock(Properties builder) {
    super(builder);
  }

  @Override
  public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
    RetexturedHelper.addTooltip(stack, tooltip, flag);
  }

  @Override
  public void setPlacedBy(Level world, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
    super.setPlacedBy(world, pos, state, placer, stack);
    RetexturedBlock.updateTextureBlock(world, pos, stack);
  }

  @Override
  public ItemStack getCloneItemStack(BlockState state, HitResult target, LevelReader world, BlockPos pos, Player player) {
    return RetexturedBlock.getPickBlock(world, pos, state);
  }

  @Override
  public void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moving) {
    if (!level.isClientSide && !state.is(next.getBlock()) && level.getBlockEntity(pos) instanceof RetexturedTableBlockEntity owner) {
      Containers.dropContents(level, pos, owner);
      owner.clearContent();
    }
    super.onRemove(state, level, pos, next, moving);
  }

  @Override
  protected void dropInventoryItems(BlockState state, Level level, BlockPos pos, IItemHandler handler) {
    // Already handled the old owner. Hilt may now see the replacement's inventory.
  }
}
