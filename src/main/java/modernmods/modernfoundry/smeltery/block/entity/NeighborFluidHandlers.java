package modernmods.modernfoundry.smeltery.block.entity;

import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

import javax.annotation.Nullable;
import java.util.EnumMap;

/** Server-side lookups follow NeoForge invalidations even without neighbor block updates. */
final class NeighborFluidHandlers {
  private final BlockEntity owner;
  private final EnumMap<Direction,BlockCapabilityCache<IFluidHandler,Direction>> caches = new EnumMap<>(Direction.class);

  NeighborFluidHandlers(BlockEntity owner) {
    this.owner = owner;
  }

  @Nullable
  IFluidHandler get(Direction side) {
    if (owner.isRemoved() || !(owner.getLevel() instanceof ServerLevel server)) return null;
    return caches.computeIfAbsent(side, direction -> BlockCapabilityCache.create(
      Capabilities.FluidHandler.BLOCK, server, owner.getBlockPos().relative(direction), direction.getOpposite()
    )).getCapability();
  }
}
