package modernmods.modernfoundry.smeltery.block.entity.module;

import java.util.ArrayList;
import modernmods.modernfoundry.smeltery.block.entity.tank.SmelteryTank;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.fluids.capability.templates.EmptyFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import modernmods.hilt.block.entity.HiltBlockEntity;
import modernmods.modernfoundry.library.recipe.melting.IMeltingContainer.IOreRate;
import modernmods.modernfoundry.library.recipe.melting.IMeltingRecipe;

public class ByproductMeltingModuleInventory extends MeltingModuleInventory {
  public ByproductMeltingModuleInventory(HiltBlockEntity parent, IFluidHandler fluidHandler, IOreRate oreRate, int size) {
    super(parent, fluidHandler, oreRate, size);
  }

  public ByproductMeltingModuleInventory(HiltBlockEntity parent, IFluidHandler fluidHandler, IOreRate oreRate) {
    super(parent, fluidHandler, oreRate);
  }

  @Override
  protected boolean tryFillTank(int index, IMeltingRecipe recipe) {
    MeltingModule module = getModule(index);
    Outputs outputs = new Outputs();
    outputs.fill(recipe.getOutput(module), FluidAction.EXECUTE);
    recipe.handleByproducts(module, outputs);
    // All layers share one capacity. Independent simulations would reuse the same free space.
    if (fluidHandler instanceof SmelteryTank<?> tank) {
      if (outputs.amount > tank.getRemainingSpace()) {
        return false;
      }
    } else {
      // External handlers do not expose shared capacity. Only a single fill is safe.
      if (outputs.fluids.size() > 1 || (!outputs.fluids.isEmpty()
          && fluidHandler.fill(outputs.fluids.get(0), FluidAction.SIMULATE) != outputs.amount)) {
        return false;
      }
    }
    for (FluidStack fluid : outputs.fluids) {
      fluidHandler.fill(fluid, FluidAction.EXECUTE);
    }
    return true;
  }

  /** Collect the recipe's actual scaled results once, before touching the tank. */
  private static final class Outputs extends EmptyFluidHandler {
    private final ArrayList<FluidStack> fluids = new ArrayList<>();
    private long amount;

    @Override
    public int fill(FluidStack resource, FluidAction action) {
      if (action.execute() && !resource.isEmpty()) {
        fluids.add(resource.copy());
        amount += resource.getAmount();
      }
      return resource.getAmount();
    }
  }
}
