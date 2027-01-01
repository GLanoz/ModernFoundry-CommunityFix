package modernmods.modernfoundry.plugin.jei;

import java.util.List;
import lombok.Getter;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.neoforge.NeoForgeTypes;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import modernmods.hilt.fluid.FluidTransferHelper;
import modernmods.hilt.fluid.transfer.FluidContainerTransferManager;
import modernmods.modernfoundry.fluids.TinkerFluids;
import modernmods.modernfoundry.library.recipe.FluidValues;
import modernmods.hilt.fluid.transfer.IFluidContainerTransfer.TransferDirection;
import modernmods.modernfoundry.TConstruct;
import modernmods.modernfoundry.smeltery.TinkerSmeltery;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/** Show the active Hilt transfer without inventing a melting recipe. */
public final class StewTransferCategory implements IRecipeCategory<StewTransferCategory.Transfer> {
  public record Transfer(ItemStack input, FluidStack fluid, ItemStack remainder) {}
  static final RecipeType<Transfer> TYPE = RecipeType.create(TConstruct.MOD_ID, "stew_transfer", Transfer.class);
  @Getter private final IDrawable background;
  @Getter private final IDrawable icon;

  StewTransferCategory(IGuiHelper helper) {
    background = helper.createBlankDrawable(118, 24);
    icon = helper.createDrawableIngredient(VanillaTypes.ITEM_STACK, new ItemStack(TinkerSmeltery.searedCastingTank.get()));
  }

  static List<Transfer> recipes() {
    FluidTank tank = new FluidTank(1000);
    ItemStack input = new ItemStack(Items.RABBIT_STEW);
    var result = FluidTransferHelper.interactWithStack(tank, input.copy(), TransferDirection.AUTO);
    // Hilt syncs container item IDs, not transfer definitions, to remote clients.
    if (result == null && !Minecraft.getInstance().hasSingleplayerServer()
        && FluidContainerTransferManager.INSTANCE.mayHaveTransfer(input)
        && TinkerFluids.rabbitStew.get().defaultFluidState().is(TinkerFluids.rabbitStew.getTag())) {
      return List.of(new Transfer(input, new FluidStack(TinkerFluids.rabbitStew.get(), FluidValues.BOWL), new ItemStack(Items.BOWL)));
    }
    if (result == null || result.didFill() || tank.isEmpty()) return List.of();
    return List.of(new Transfer(input, tank.getFluid().copy(), result.stack()));
  }

  @Override public RecipeType<Transfer> getRecipeType() { return TYPE; }
  @Override public Component getTitle() { return new ItemStack(TinkerSmeltery.searedCastingTank.get()).getHoverName(); }

  @Override
  public void setRecipe(IRecipeLayoutBuilder builder, Transfer recipe, IFocusGroup focuses) {
    builder.addSlot(RecipeIngredientRole.INPUT, 2, 4).addItemStack(recipe.input());
    builder.addSlot(RecipeIngredientRole.OUTPUT, 38, 4)
      .setFluidRenderer(recipe.fluid().getAmount(), false, 16, 16)
      .addIngredient(NeoForgeTypes.FLUID_STACK, recipe.fluid());
    builder.addSlot(RecipeIngredientRole.OUTPUT, 100, 4).addItemStack(recipe.remainder());
  }

  @Override
  public void draw(Transfer recipe, IRecipeSlotsView slots, GuiGraphics graphics, double mouseX, double mouseY) {
    var font = Minecraft.getInstance().font;
    graphics.drawString(font, "→", 23, 8, 0xFF404040, false);
    graphics.drawString(font, recipe.fluid().getAmount() + " mB +", 56, 8, 0xFF404040, false);
  }
}
