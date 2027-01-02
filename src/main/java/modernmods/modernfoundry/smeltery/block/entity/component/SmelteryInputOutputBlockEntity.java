package modernmods.modernfoundry.smeltery.block.entity.component;
import net.minecraft.core.HolderLookup;

import lombok.Getter;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import modernmods.modernfoundry.smeltery.block.entity.controller.HeatingStructureBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;
import modernmods.hilt.block.entity.IRetexturedBlockEntity;
import modernmods.hilt.util.RetexturedHelper;
import modernmods.modernfoundry.common.multiblock.IMasterLogic;
import modernmods.modernfoundry.smeltery.TinkerSmeltery;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.Objects;

import static modernmods.hilt.util.RetexturedHelper.TAG_TEXTURE;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * Shared logic between drains and ducts
 */
public abstract class SmelteryInputOutputBlockEntity<T> extends SmelteryComponentBlockEntity implements IRetexturedBlockEntity {
  private static final String TAG_FLUID_PORT_MODE = "fluidPortMode";

  public enum FluidPortMode {
    BOTH(true, true),
    INPUT(true, false),
    OUTPUT(false, true);

    private final boolean allowsFill;
    private final boolean allowsDrain;

    FluidPortMode(boolean allowsFill, boolean allowsDrain) {
      this.allowsFill = allowsFill;
      this.allowsDrain = allowsDrain;
    }

    public FluidPortMode next() {
      return values()[(ordinal() + 1) % values().length];
    }

    public boolean allowsFill() {
      return allowsFill;
    }

    public boolean allowsDrain() {
      return allowsDrain;
    }

    private static FluidPortMode fromTag(CompoundTag tags) {
      if (tags.contains(TAG_FLUID_PORT_MODE, Tag.TAG_STRING)) {
        try {
          return valueOf(tags.getString(TAG_FLUID_PORT_MODE));
        } catch (IllegalArgumentException ignored) {
          // Unknown values are treated like legacy ports.
        }
      }
      return BOTH;
    }
  }

  @Getter
  private FluidPortMode fluidPortMode = FluidPortMode.BOTH;

  /* Retexturing */
  @Nonnull
  @Getter
  private Block texture = Blocks.AIR;

  protected SmelteryInputOutputBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
    super(type, pos, state);
  }

  private void invalidatePort() {
    if (level != null) level.invalidateCapabilities(worldPosition);
  }

  public boolean cycleFluidPortMode() {
    FluidPortMode next = fluidPortMode.next();
    if (next == fluidPortMode) {
      return false;
    }
    fluidPortMode = next;
    invalidatePort();
    setChangedFast();
    if (level != null) {
      level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }
    return true;
  }

  @Override
  public void onMasterLoad(IMasterLogic master) {
    invalidatePort();
  }

  @Override
  protected void setMaster(@Nullable BlockPos master, @Nullable Block block) {
    assert level != null;

    // if we have a new master, invalidate handlers
    boolean masterChanged = !Objects.equals(getMasterPos(), master);
    super.setMaster(master, block);
    // notify neighbors of the change (state change skips the notify flag)
    if (masterChanged) {
      invalidatePort();
      level.blockUpdated(worldPosition, getBlockState().getBlock());
    }
  }

  @Nullable
  protected HeatingStructureBlockEntity controller() {
    BlockPos pos = getMasterPos();
    if (level == null || isRemoved() || pos == null || !level.isLoaded(pos) || !validateMaster()) return null;
    return level.getBlockEntity(pos) instanceof HeatingStructureBlockEntity controller
      && !controller.isRemoved() && controller.getStructure() != null ? controller : null;
  }

  /* Retexturing */

  @Override
  @Nonnull
  public ModelData getModelData() {
    return RetexturedHelper.getModelData(getTexture());
  }

  @Override
  public String getTextureName() {
    return RetexturedHelper.getTextureName(texture);
  }

  @Override
  public void updateTexture(String name) {
    Block oldTexture = texture;
    texture = RetexturedHelper.getBlock(name);
    if (oldTexture != texture) {
      setChangedFast();
      RetexturedHelper.onTextureUpdated(this);
    }
  }

  /* NBT */

  @Override
  protected boolean shouldSyncOnUpdate() {
    return true;
  }

  @Override
  public void saveSynced(CompoundTag tags, HolderLookup.Provider registries) {
    super.saveSynced(tags, registries);
    tags.putString(TAG_FLUID_PORT_MODE, fluidPortMode.name());
    if (texture != Blocks.AIR) {
      tags.putString(TAG_TEXTURE, getTextureName());
    }
  }

  @Override
  public void loadAdditional(CompoundTag tags, HolderLookup.Provider registries) {
    super.loadAdditional(tags, registries);
    fluidPortMode = FluidPortMode.fromTag(tags);
    if (tags.contains(TAG_TEXTURE, Tag.TAG_STRING)) {
      texture = RetexturedHelper.getBlock(tags.getString(TAG_TEXTURE));
      RetexturedHelper.onTextureUpdated(this);
    }
  }

  /** Fluid implementation of smeltery IO */
  public static abstract class SmelteryFluidIO extends SmelteryInputOutputBlockEntity<IFluidHandler> {
    protected SmelteryFluidIO(BlockEntityType<?> type, BlockPos pos, BlockState state) {
      super(type, pos, state);
    }

    protected IFluidHandler wrapFluidHandler(IFluidHandler handler) {
      return new PortFluidHandler(handler, this);
    }

    @Nullable
    public IFluidHandler exposedFluid() {
      var controller = controller();
      return controller == null ? null : wrapFluidHandler(controller.getTank());
    }
  }

  private static final class PortFluidHandler implements IFluidHandler {
    private final IFluidHandler parent;
    private final SmelteryFluidIO port;

    private PortFluidHandler(IFluidHandler parent, SmelteryFluidIO port) {
      this.parent = parent;
      this.port = port;
    }

    @Override
    public int getTanks() {
      return parent.getTanks();
    }

    @Override
    public FluidStack getFluidInTank(int tank) {
      return parent.getFluidInTank(tank);
    }

    @Override
    public int getTankCapacity(int tank) {
      return parent.getTankCapacity(tank);
    }

    @Override
    public boolean isFluidValid(int tank, FluidStack stack) {
      return port.getFluidPortMode().allowsFill() && parent.isFluidValid(tank, stack);
    }

    @Override
    public int fill(FluidStack resource, FluidAction action) {
      return port.getFluidPortMode().allowsFill() ? parent.fill(resource, action) : 0;
    }

    @Override
    public FluidStack drain(FluidStack resource, FluidAction action) {
      return port.getFluidPortMode().allowsDrain() ? parent.drain(resource, action) : FluidStack.EMPTY;
    }

    @Override
    public FluidStack drain(int maxDrain, FluidAction action) {
      return port.getFluidPortMode().allowsDrain() ? parent.drain(maxDrain, action) : FluidStack.EMPTY;
    }
  }

  /** Item implementation of smeltery IO */
  public static class ChuteBlockEntity extends SmelteryInputOutputBlockEntity<IItemHandler> {
    @Nullable
    public IItemHandler getItemHandler() {
      var controller = controller();
      return controller == null ? null : controller.getMeltingInventory();
    }

    public ChuteBlockEntity(BlockPos pos, BlockState state) {
      this(TinkerSmeltery.chute.get(), pos, state);
    }

    protected ChuteBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
      super(type, pos, state);
    }
  }

}
