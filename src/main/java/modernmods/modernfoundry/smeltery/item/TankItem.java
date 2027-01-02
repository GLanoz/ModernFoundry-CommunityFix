package modernmods.modernfoundry.smeltery.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemUtils;
import modernmods.modernfoundry.fluids.fluids.PotionFluidType;
import modernmods.modernfoundry.fluids.item.PotionBucketItem;
import modernmods.modernfoundry.fluids.item.ContainerFoodItem.FluidContainerFoodItem;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import modernmods.hilt.data.loadable.Loadables;
import modernmods.hilt.fluid.FluidTransferHelper;
import modernmods.hilt.fluid.tooltip.FluidTooltipHandler;
import modernmods.hilt.fluid.transfer.FluidContainerTransferManager;
import modernmods.hilt.fluid.transfer.IFluidContainerTransfer.TransferDirection;
import modernmods.hilt.fluid.transfer.IFluidContainerTransfer.TransferResult;
import modernmods.hilt.item.BlockTooltipItem;
import modernmods.hilt.registration.object.EnumObject;
import modernmods.modernfoundry.TConstruct;
import modernmods.modernfoundry.common.TinkerTags;
import modernmods.modernfoundry.library.recipe.FluidValues;
import modernmods.modernfoundry.library.utils.NBTTags;
import modernmods.modernfoundry.library.utils.TagUtil;
import modernmods.modernfoundry.smeltery.TinkerSmeltery;
import modernmods.modernfoundry.smeltery.block.component.SearedTankBlock.TankType;
import modernmods.modernfoundry.smeltery.block.entity.component.TankBlockEntity;

import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;

public class TankItem extends BlockTooltipItem {
  public static final String FLUID_ID = TConstruct.makeTranslationKey("item", "tank.fluid_id");
  private static final Predicate<FluidStack> NO_FILL = FluidStack::isEmpty;
  private final boolean limitStackSize;
  public TankItem(Block blockIn, Properties builder, boolean limitStackSize) {
    super(blockIn, builder);
    this.limitStackSize = limitStackSize;
  }

  /** Checks if the tank item is filled */
  private static boolean isFilled(ItemStack stack) {
    // has a container if not empty
    CompoundTag nbt = TagUtil.getTag(stack);
    return nbt != null && nbt.contains(NBTTags.TANK, Tag.TAG_COMPOUND);
  }

  @Override
  public boolean hasCraftingRemainingItem(ItemStack stack) {
    return isFilled(stack);
  }

  @Override
  public ItemStack getCraftingRemainingItem(ItemStack stack) {
    return isFilled(stack) ? new ItemStack(this) : ItemStack.EMPTY;
  }

  @Override
  public int getMaxStackSize(ItemStack stack) {
    if (!limitStackSize) {
      return super.getMaxStackSize(stack);
    }
    return isFilled(stack) ? 16: 64;
  }

  @Override
  public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
    if (TagUtil.hasTag(stack)) {
      FluidTank tank = getTank(stack, 1);
      if (tank.getFluidAmount() > 0) {
        FluidStack fluid = tank.getFluid();
        tooltip.add(fluid.getDisplayName().plainCopy().withStyle(ChatFormatting.GRAY));
        if (flag.isAdvanced()) {
          tooltip.add(Component.translatable(FLUID_ID, Loadables.FLUID.getKey(fluid.getFluid())).withStyle(ChatFormatting.DARK_GRAY));
        }
        FluidTooltipHandler.appendMaterial(fluid, tooltip);
      }
    }
    else {
      super.appendHoverText(stack, context, tooltip, flag);
    }
  }

  /** Checks if the given stack has fluid transfer */
  public static boolean mayHaveFluid(ItemStack stack) {
    return FluidContainerTransferManager.INSTANCE.mayHaveTransfer(stack) || stack.getCapability(Capabilities.FluidHandler.ITEM) != null;
  }

  @Override
  public boolean overrideStackedOnOther(ItemStack held, Slot slot, ClickAction action, Player player) {
    // take over right click, assuming the target has an item. If not, then we want to place 1 item in the slot
    if (action == ClickAction.SECONDARY && slot.allowModification(player)) {
      ItemStack slotStack = slot.getItem();
      // The target tank handles both stacks together, including unlike tank types.
      if (slotStack.getItem() instanceof TankItem) return false;
      // if it's the same item, we might want to transfer fluid or just move 1 item; overrideOtherStackedOnMe will handle deciding which to take
      if (!slotStack.isEmpty() && held.getItem() != slotStack.getItem() && mayHaveFluid(slotStack)) {
        // target must be stack size 1, if not then it's not safe to modify it
        if (slotStack.getCount() == 1) {
          // transfer fluid - but we work with just 1 tank at a time instead of trying to transfer the whole stack
          FluidTank tank = getTank(held, 1);
          TransferResult result = bottlePotion(tank, slotStack);
          if (result == null) result = FluidTransferHelper.interactWithStack(tank, slotStack, TransferDirection.REVERSE);
          // update held tank and slot item if something changed
          if (result != null) {
            // play sound
            if (player.level().isClientSide) {
              player.playSound(result.getSound());
            }
            // update stack
            slot.set(FluidTransferHelper.getOrTransferFilled(player, slotStack, result.stack()));
            // deal with remainder
            if (held.getCount() == 1) {
              setTank(held, tank);
            } else {
              // if we have multiple, toss the update anywhere
              ItemStack split = held.split(1);
              setTank(split, tank);
              if (!player.getInventory().add(split)) {
                player.drop(split, false);
              }
            }
          }
        } else {
          // we don't try filling items with a larger stack size as our transfer logic does not support that
          // however, supposing that item accepts it in their stack on me logic, let them respond
          // this won't run twice as we will be returning true regardless
          if (slotStack.isItemEnabled(player.level().enabledFeatures())) {
            AbstractContainerMenu menu = player.containerMenu;
            slotStack.overrideOtherStackedOnMe(held, slot, action, player, new SlotAccess() {
              @Override
              public ItemStack get() {
                return menu.getCarried();
              }

              @Override
              public boolean set(ItemStack stack) {
                menu.setCarried(stack);
                return true;
              }
            });
          }
        }
        return true;
      }
    }
    return false;
  }

  /** Transfer whole increments for both stacks. Only write per-item amounts to inventory. */
  private static boolean transferTanks(ItemStack target, ItemStack cursor, Slot slot, SlotAccess access) {
    if (ItemStack.isSameItemSameComponents(target, cursor)) return false;
    int a = target.getCount(), b = cursor.getCount();
    FluidTank left = getTank(target, 1);
    FluidTank right = getTank(cursor, 1);
    boolean pour = !right.isEmpty();
    FluidTank source = pour ? right : left;
    FluidTank dest = pour ? left : right;
    int from = pour ? b : a, to = pour ? a : b;
    if (source.isEmpty() || from <= 0 || to <= 0) return true;
    if (to > 16 && ((TankItem)(pour ? target : cursor).getItem()).limitStackSize) return true;
    int space = dest.fill(source.getFluid().copyWithAmount(dest.getCapacity()), FluidAction.SIMULATE);
    long available = Math.min((long) source.getFluidAmount() * from, (long) space * to);
    int gcd = from, n = to;
    while (n != 0) {
      int next = gcd % n;
      gcd = n;
      n = next;
    }
    int step = from / gcd * to;
    long amount = available - available % step;
    if (amount <= 0) return true;
    FluidStack moved = source.drain((int)(amount / from), FluidAction.EXECUTE);
    if (moved.getAmount() != amount / from
        || dest.fill(moved.copyWithAmount((int)(amount / to)), FluidAction.EXECUTE) != amount / to) return true;
    ItemStack newTarget = setTank(target.copy(), left);
    ItemStack newCursor = setTank(cursor.copy(), right);
    if (slot.mayPlace(newTarget) && access.set(newCursor)) slot.set(newTarget);
    return true;
  }

  /** Hilt's legacy bottle output copies custom data but omits vanilla potion contents. */
  @Nullable
  public static TransferResult bottlePotion(FluidTank tank, ItemStack bottle) {
    if (!bottle.is(Items.GLASS_BOTTLE) || !(tank.getFluid().getFluidType() instanceof PotionFluidType)) return null;
    FluidStack sample = tank.drain(250, FluidAction.SIMULATE);
    if (sample.getAmount() != 250) return null;
    ItemStack potion = new ItemStack(Items.POTION);
    potion.set(DataComponents.POTION_CONTENTS, PotionFluidType.contents(sample));
    tank.drain(250, FluidAction.EXECUTE);
    bottle.shrink(1);
    return new TransferResult(potion, sample, true);
  }

  /** Commit a complete dose only. Creative players keep the original filled container. */
  private static boolean pourDose(FluidTank tank, Player player, InteractionHand hand, FluidStack dose, ItemStack remainder) {
    if (dose.isEmpty()) return false;
    // A bucket may also carry legacy custom data that a bottled potion lacks.
    FluidStack stored = tank.getFluid();
    if (dose.getFluid().getFluidType() instanceof PotionFluidType && stored.getFluid() == dose.getFluid()
        && PotionFluidType.contents(stored).equals(PotionFluidType.contents(dose))) {
      dose = stored.copyWithAmount(dose.getAmount());
    }
    if (player.level().isClientSide || tank.fill(dose, FluidAction.SIMULATE) != dose.getAmount()) return true;
    if (tank.fill(dose, FluidAction.EXECUTE) == dose.getAmount()) {
      if (!player.isCreative()) {
        player.setItemInHand(hand, ItemUtils.createFilledResult(player.getItemInHand(hand), player, remainder));
      }
      FluidTransferHelper.playEmptySound(player.level(), player.blockPosition(), player, dose);
    }
    return true;
  }

  public static boolean interactWithPlacedTank(FluidTank tank, Player player, InteractionHand hand) {
    ItemStack held = player.getItemInHand(hand);
    if (held.getItem() instanceof PotionBucketItem) {
      FluidStack potion = new PotionBucketItem.PotionBucketWrapper(held.copyWithCount(1)).getFluid();
      return pourDose(tank, player, hand, potion, new ItemStack(Items.BUCKET));
    }
    if (held.getItem() instanceof FluidContainerFoodItem bottle) {
      return pourDose(tank, player, hand, bottle.getFluid(), new ItemStack(Items.GLASS_BOTTLE));
    }
    if (held.is(Items.GLASS_BOTTLE) && tank.getFluid().getFluidType() instanceof PotionFluidType) {
      if (!player.level().isClientSide) {
        // Creative createFilledResult skips identical potions. Reserve a real slot before draining.
        boolean creative = player.isCreative();
        int freeSlot = creative ? player.getInventory().getFreeSlot() : -1;
        if (creative && freeSlot < 0) return true;
        TransferResult result = bottlePotion(creative ? snapshot(tank) : tank, held.copyWithCount(1));
        if (result != null) {
          if (creative) {
            player.getInventory().setItem(freeSlot, result.stack());
            player.getInventory().setChanged();
          } else {
            player.setItemInHand(hand, ItemUtils.createFilledResult(held, player, result.stack()));
          }
          FluidTransferHelper.playFillSound(player.level(), player.blockPosition(), player, result.fluid());
        }
      }
      return true;
    }
    if (!player.isCreative() || held.isEmpty()) return false;
    if (!(held.getItem() instanceof TankItem item)) {
      if (!mayHaveFluid(held)) return false;
      // Probe on isolated copies, never return the empty remainder when pouring in creative.
      TransferResult result = FluidTransferHelper.interactWithStack(snapshot(tank), held.copyWithCount(1), TransferDirection.AUTO);
      if (result == null) return false;
      if (!result.didFill()) return pourDose(tank, player, hand, result.fluid(), ItemStack.EMPTY);
      if (!player.level().isClientSide) {
        int slot = player.getInventory().getFreeSlot();
        if (slot >= 0) {
          player.getInventory().setItem(slot, result.stack());
          player.getInventory().setChanged();
          FluidTransferHelper.playFillSound(player.level(), player.blockPosition(), player, result.fluid());
        }
      }
      return true;
    }
    if (player.level().isClientSide) return true;
    FluidTank carried = item.getTank(held);
    boolean take = !tank.isEmpty() && carried.getFluidAmount() < carried.getCapacity();
    FluidStack moved = take ? FluidTransferHelper.tryTransfer(snapshot(tank), carried, Integer.MAX_VALUE)
                            : FluidTransferHelper.tryTransfer(snapshot(carried), tank, Integer.MAX_VALUE);
    if (!moved.isEmpty()) {
      if (take) player.setItemInHand(hand, setTank(held.copy(), carried));
      if (take) FluidTransferHelper.playFillSound(player.level(), player.blockPosition(), player, moved);
      else FluidTransferHelper.playEmptySound(player.level(), player.blockPosition(), player, moved);
    }
    return true;
  }

  /** Updates the item the player is holding from the old instance */
  public static void updateHeldItem(Player player, ItemStack held, ItemStack result) {
    if (player.containerMenu.getCarried() == held) {
      player.containerMenu.setCarried(FluidTransferHelper.getOrTransferFilled(player, held, result));
    } else if (!player.getInventory().add(result)) {
      player.drop(result, false);
    }
  }

  @Override
  public boolean overrideOtherStackedOnMe(ItemStack stack, ItemStack held, Slot slot, ClickAction action, Player player, SlotAccess pAccess) {
    // take over right click, unless there is no held item (we still want split stack support)
    if (action == ClickAction.SECONDARY && slot.allowModification(player) && !held.isEmpty() && mayHaveFluid(held)) {
      if (held.getItem() instanceof TankItem) return transferTanks(stack, held, slot, pAccess);
      if (stack.getCount() == 1) {
        // transfer the fluid
        FluidTank tank = getTank(stack);
        // if both tanks are empty, just do standard stack operations; makes it nice and easy to move just 1 item at a time
        if (tank.isEmpty() && ItemStack.isSameItemSameComponents(stack, held)) {
          return false;
        }
        TransferResult result = bottlePotion(tank, held);
        if (result == null) result = FluidTransferHelper.interactWithStack(tank, held, TransferDirection.AUTO);
        if (result != null) {
          // play sound
          if (player.level().isClientSide) {
            player.playSound(result.getSound());
          }
          // update tank
          setTank(stack, tank);
          // update held item, assuming its actually held
          updateHeldItem(player, held, result.stack());
        }
      }
      return true;
    }
    return false;
  }

  /** Removes the tank from the given stack */
  private static void removeTank(ItemStack stack) {
    CompoundTag nbt = TagUtil.getTag(stack);
    if (nbt != null) {
      nbt.remove(NBTTags.TANK);
      TagUtil.setTag(stack, nbt);
    }
  }

  /** Writes a fluid stack to the legacy tank item tag shape. */
  public static CompoundTag writeFluid(FluidStack fluid) {
    CompoundTag tag = new CompoundTag();
    if (!fluid.isEmpty()) {
      tag.putString("FluidName", BuiltInRegistries.FLUID.getKey(fluid.getFluid()).toString());
      tag.putInt("Amount", fluid.getAmount());
      if (!fluid.isComponentsPatchEmpty()) {
        CompoundTag encoded = (CompoundTag) fluid.save(TagUtil.registryLookup());
        if (encoded.contains("components", Tag.TAG_COMPOUND)) {
          tag.put("components", encoded.getCompound("components"));
        }
      }
    }
    return tag;
  }

  /** Reads a fluid stack from the legacy tank item tag shape. */
  public static FluidStack readFluid(CompoundTag tag) {
    if (tag.contains("Fluid", Tag.TAG_COMPOUND)) {
      tag = tag.getCompound("Fluid");
    }
    boolean modern = tag.contains("id");
    ResourceLocation fluidName = ResourceLocation.tryParse(tag.getString(modern ? "id" : "FluidName"));
    int amount = tag.getInt(modern ? "amount" : "Amount");
    if (fluidName == null || amount <= 0) {
      return FluidStack.EMPTY;
    }
    if (tag.contains("components", Tag.TAG_COMPOUND)) {
      CompoundTag encoded = new CompoundTag();
      encoded.putString("id", fluidName.toString());
      encoded.putInt("amount", amount);
      encoded.put("components", tag.getCompound("components"));
      return FluidStack.parseOptional(TagUtil.registryLookup(), encoded);
    }
    return BuiltInRegistries.FLUID.getOptional(fluidName).map(fluid -> new FluidStack(fluid, amount)).orElse(FluidStack.EMPTY);
  }

  /** Writes a tank to the legacy tank item tag shape. */
  public static CompoundTag writeTank(FluidTank tank) {
    FluidStack fluid = tank.getFluid();
    // Item data always describes one tank, even when the handler operates on a stack.
    if (tank instanceof ScaledFluidTank scaled && !fluid.isEmpty()) {
      fluid = fluid.copyWithAmount(fluid.getAmount() / scaled.scale());
    }
    return writeFluid(fluid);
  }

  /** Reads a tank from the legacy tank item tag shape. */
  public static void readTank(FluidTank tank, CompoundTag tag) {
    FluidStack fluid = readFluid(tag);
    if (tank instanceof ScaledFluidTank scaled && !fluid.isEmpty()) {
      fluid.setAmount((int) Math.min(tank.getCapacity(), (long) fluid.getAmount() * scaled.scale()));
    }
    tank.setFluid(fluid);
  }

  /**
   * Sets the tank to the given stack
   * @param stack  Stack
   * @param tank   Tank instance
   * @return  Stack with tank
   */
  public static ItemStack setTank(ItemStack stack, FluidTank tank) {
    if (tank.isEmpty()) {
      removeTank(stack);
    } else {
      CompoundTag nbt = TagUtil.getOrCreateTag(stack);
      nbt.put(NBTTags.TANK, writeTank(tank));
      TagUtil.setTag(stack, nbt);
    }
    return stack;
  }

  /**
   * Sets the tank to the given stack
   * @param stack  Stack
   * @param fluid  Fluid
   * @return  Stack with tank
   */
  public static ItemStack setTank(ItemStack stack, FluidStack fluid) {
    if (fluid.isEmpty()) {
      removeTank(stack);
    } else {
      CompoundTag nbt = TagUtil.getOrCreateTag(stack);
      nbt.put(NBTTags.TANK, writeFluid(fluid));
      TagUtil.setTag(stack, nbt);
    }
    return stack;
  }

  /** Creates a stack with the given fluid and amount, not validated. */
  private static ItemStack setTank(ItemLike item, ResourceLocation fluid, int amount) {
    CompoundTag tag = new CompoundTag();
    tag.putString("FluidName", fluid.toString());
    tag.putInt("Amount", amount);
    ItemStack stack = new ItemStack(item);
    CompoundTag nbt = new CompoundTag();
    nbt.put(NBTTags.TANK, tag);
    TagUtil.setTag(stack, nbt);
    return stack;
  }

  /**
   * Gets the tank for the given stack, scaled by the stack size.
   * @param stack  Tank stack
   * @return  Tank stored in the stack
   */
  public FluidTank getTank(ItemStack stack) {
    int count = stack.getCount();
    FluidTank tank = getTank(stack, count);
    // disallow filling if the current size is larger than 16
    if (limitStackSize && count > 16) {
      tank.setValidator(NO_FILL);
    }
    return tank;
  }

  /**
   * Gets the tank for the given stack
   * @param stack  Tank stack
   * @param scale  Number of tanks in a stack, being filled or drained together.
   * @return  Tank stored in the stack
   */
  public static FluidTank getTank(ItemStack stack, int scale) {
    FluidTank tank = ScaledFluidTank.create(TankBlockEntity.getCapacity(stack.getItem()), scale);
    CompoundTag nbt = TagUtil.getTag(stack);
    if (nbt != null) {
      readTank(tank, nbt.getCompound(NBTTags.TANK));
    }
    return tank;
  }

  /**
   * Gets a string variant name for the given stack
   * @param stack  Stack instance to check
   * @return  String variant name
   */
  public static String getSubtype(ItemStack stack) {
    CompoundTag nbt = TagUtil.getTag(stack);
    if (nbt != null && nbt.contains(NBTTags.TANK, Tag.TAG_COMPOUND)) {
      FluidStack fluid = readFluid(nbt.getCompound(NBTTags.TANK));
      return fluid.isEmpty() ? "" : BuiltInRegistries.FLUID.getKey(fluid.getFluid()).toString();
    }
    return "";
  }

  /** Checks that a fluid has a fluid type, as a broken fluid from another mod throws when asked for it */
  public static boolean hasFluidType(Fluid fluid) {
    try {
      fluid.getFluidType();
      return true;
    } catch (RuntimeException e) {
      return false;
    }
  }

  /** Adds filled variants of all standard tank items to the given consumer */
  @SuppressWarnings("deprecation")
  public static void addFilledVariants(Consumer<ItemStack> output) {
    BuiltInRegistries.FLUID.holders().filter(holder -> {
      Fluid fluid = holder.value();
      return fluid.isSource(fluid.defaultFluidState()) && hasFluidType(fluid) && !holder.is(TinkerTags.Fluids.HIDE_IN_CREATIVE_TANKS);
    }).forEachOrdered(holder -> {
      // use an ingot variety for metals
      TankType tank, gauge;
      if (holder.is(TinkerTags.Fluids.METAL_TOOLTIPS)) {
        tank = TankType.INGOT_TANK;
        gauge = TankType.INGOT_GAUGE;
      } else {
        tank = TankType.FUEL_TANK;
        gauge = TankType.FUEL_GAUGE;
      }
      ResourceLocation fluidName = holder.key().location();
      output.accept(setTank(TinkerSmeltery.searedLantern, fluidName, FluidValues.LANTERN_CAPACITY));
      output.accept(fillTank(TinkerSmeltery.searedTank, tank, fluidName));
      output.accept(fillTank(TinkerSmeltery.searedTank, gauge, fluidName));
      output.accept(setTank(TinkerSmeltery.scorchedLantern, fluidName, FluidValues.LANTERN_CAPACITY));
      output.accept(fillTank(TinkerSmeltery.scorchedTank, tank, fluidName));
      output.accept(fillTank(TinkerSmeltery.scorchedTank, gauge, fluidName));
    });
  }

  /** Fills a tank stack with the given fluid */
  public static ItemStack fillTank(EnumObject<TankType,? extends ItemLike> tank, TankType type, Fluid fluid) {
    return setTank(new ItemStack(tank.get(type)), new FluidStack(fluid, type.getCapacity()));
  }

  /** Fills a tank stack with the given fluid */
  public static ItemStack fillTank(EnumObject<TankType,? extends ItemLike> tank, TankType type, ResourceLocation fluid) {
    return setTank(tank.get(type), fluid, type.getCapacity());
  }
  private static FluidTank snapshot(FluidTank source) {
    FluidTank copy = new FluidTank(source.getCapacity());
    copy.setFluid(source.getFluid().copy());
    return copy;
  }
}
