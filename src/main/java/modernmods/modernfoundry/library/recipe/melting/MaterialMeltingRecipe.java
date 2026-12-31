package modernmods.modernfoundry.library.recipe.melting;

import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import lombok.Getter;
import it.unimi.dsi.fastutil.objects.AbstractObject2IntMap;
import modernmods.modernfoundry.tools.TinkerToolParts;
import modernmods.modernfoundry.tools.data.material.MaterialIds;
import net.minecraft.world.item.Item;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import modernmods.hilt.data.loadable.Loadables;
import modernmods.hilt.data.loadable.field.ContextKey;
import modernmods.hilt.data.loadable.primitive.IntLoadable;
import modernmods.hilt.data.loadable.record.RecordLoadable;
import modernmods.hilt.recipe.IMultiRecipe;
import modernmods.hilt.recipe.helper.FluidOutput;
import modernmods.modernfoundry.TConstruct;
import modernmods.modernfoundry.library.materials.definition.MaterialVariant;
import modernmods.modernfoundry.library.materials.definition.MaterialVariantId;
import modernmods.modernfoundry.library.recipe.casting.material.MaterialCastingLookup;
import modernmods.modernfoundry.library.tools.part.IMaterialItem;
import modernmods.modernfoundry.smeltery.TinkerSmeltery;

import java.util.Comparator;
import java.util.List;

/**
 * Recipe to melt all castable tool parts of a given material
 */
public class MaterialMeltingRecipe implements IMeltingRecipe, IMultiRecipe<IDisplayableMeltingRecipe> {
  public static final RecordLoadable<MaterialMeltingRecipe> LOADER = RecordLoadable.create(
    ContextKey.ID.requiredField(),
    MaterialVariantId.LOADABLE.requiredField("input", r -> r.input.getVariant()),
    IntLoadable.FROM_ONE.requiredField("temperature", r -> r.temperature),
    FluidOutput.Loadable.REQUIRED.requiredField("result", r -> r.result),
    FluidOutput.Loadable.REQUIRED.list(0).defaultField("byproducts", List.of(), false, r -> r.byproducts),
    MaterialMeltingRecipe::new);

  @Getter
  private final ResourceLocation id;
  private final MaterialVariant input;
  private final int temperature;
  private final FluidOutput result;
  private final List<FluidOutput> byproducts;

  public MaterialMeltingRecipe(ResourceLocation id, MaterialVariantId input, int temperature, FluidOutput result, List<FluidOutput> byproducts) {
    this.id = id;
    this.input = MaterialVariant.of(input);
    this.temperature = temperature;
    this.result = result;
    this.byproducts = byproducts;
  }

  /** @deprecated use {@link #MaterialMeltingRecipe(ResourceLocation,MaterialVariantId,int,FluidOutput,List)} */
  @Deprecated(forRemoval = true)
  public MaterialMeltingRecipe(ResourceLocation id, MaterialVariantId input, int temperature, FluidOutput result) {
    this(id, input, temperature, result, List.of());
  }

  // The glass arrow head is made in the part builder for one unit (250 mB).
  // Respect casting costs from data packs and leave other materials untouched.
  private int materialCost(Item item) {
    int cost = MaterialCastingLookup.getItemCost(item);
    return cost == 0 && input.getVariant().getId().equals(MaterialIds.glass)
      && item == TinkerToolParts.arrowHead.get() ? 1 : cost;
  }

  @Override
  public boolean matches(IMeltingContainer inv, Level worldIn) {
    if (input.isUnknown()) {
      return false;
    }
    ItemStack stack = inv.getStack();
    if (stack.isEmpty() || materialCost(stack.getItem()) == 0) {
      return false;
    }
    return input.matchesVariant(stack);
  }

  @Override
  public int getTemperature(IMeltingContainer inv) {
    return temperature;
  }

  @Override
  public int getTime(IMeltingContainer inv) {
    int cost = materialCost(inv.getStack().getItem());
    return IMeltingRecipe.calcTimeForAmount(temperature, result.getAmount() * cost);
  }

  @Override
  public FluidStack getOutput(IMeltingContainer inv) {
    int cost = materialCost(inv.getStack().getItem());
    return result.get().copyWithAmount(result.getAmount() * cost);
  }

  @Override
  public void handleByproducts(IMeltingContainer inv, IFluidHandler handler) {
    if (!byproducts.isEmpty()) {
      int cost = materialCost(inv.getStack().getItem());
      for (FluidOutput byproduct : byproducts) {
        handler.fill(byproduct.get().copyWithAmount(byproduct.getAmount() * cost), FluidAction.EXECUTE);
      }
    }
  }

  @Override
  public RecipeSerializer<?> getSerializer() {
    return TinkerSmeltery.materialMeltingSerializer.get();
  }


  /* JEI display */
  private List<IDisplayableMeltingRecipe> multiRecipes = null;

  @Override
  public List<IDisplayableMeltingRecipe> getRecipes(RegistryAccess access) {
    if (multiRecipes == null) {
      if (input.get().isHidden()) {
        multiRecipes = List.of();
      } else {
        // grab and sort all parts that work
        MaterialVariantId inputId = input.getVariant();
        List<Entry<IMaterialItem>> entries = MaterialCastingLookup
          .getAllItemCosts().stream()
          .filter(entry -> entry.getKey().canUseMaterial(inputId.getId()))
          .sorted(Comparator.<Entry<IMaterialItem>,Integer>comparing(Entry::getIntValue).thenComparing(entry -> Loadables.ITEM.getKey(entry.getKey().asItem())))
          .toList();
        if (inputId.getId().equals(MaterialIds.glass)) {
          var head = TinkerToolParts.arrowHead.get();
          if (head.canUseMaterial(inputId.getId()) && MaterialCastingLookup.getItemCost((IMaterialItem)head) == 0) {
            entries = new java.util.ArrayList<>(entries);
            entries.add(0, new AbstractObject2IntMap.BasicEntry<IMaterialItem>(head, materialCost(head)));
          }
        }
        if (entries.isEmpty()) {
          TConstruct.LOG.warn("Failed to create display recipe for {}: found no tool parts that support {}", id, inputId);
          multiRecipes = List.of();
        } else {
          // start building the recipe
          DisplayMeltingRecipe.Builder recipe = DisplayMeltingRecipe.id(id).temperature(temperature).timeDynamic();
          // input items just use the material
          recipe.inputs(entries.stream().map(entry -> entry.getKey().withMaterialForDisplay(inputId)).toList());
          // fluids
          FluidStack output = this.result.get();
          recipe.outputs(entries.stream().map(entry -> output.copyWithAmount(output.getAmount() * entry.getIntValue())).toList());
          // if we have byproducts, scale those too
          for (FluidOutput byproduct : this.byproducts) {
            FluidStack fluid = byproduct.get();
            recipe.byproduct(entries.stream().map(entry -> fluid.copyWithAmount(fluid.getAmount() * entry.getIntValue())).toList());
          }
          this.multiRecipes = List.of(recipe.build());
        }
      }
    }
    return multiRecipes;
  }
}
