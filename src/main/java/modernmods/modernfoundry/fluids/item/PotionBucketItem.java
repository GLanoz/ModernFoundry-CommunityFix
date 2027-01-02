package modernmods.modernfoundry.fluids.item;

import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.context.UseOnContext;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import modernmods.modernfoundry.compat.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluid;
import modernmods.modernfoundry.compat.neoforged.neoforge.capabilities.ICapabilityProvider;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.capability.wrappers.FluidBucketWrapper;
import modernmods.modernfoundry.library.utils.TagUtil;
import modernmods.modernfoundry.library.utils.Util;

import javax.annotation.Nonnull;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

/** Implements filling a bucket with an NBT fluid */
public class PotionBucketItem extends PotionItem {
  private final Supplier<? extends Fluid> supplier;
  public PotionBucketItem(Supplier<? extends Fluid> supplier, Properties builder) {
    super(builder);
    this.supplier = supplier;
  }

  public Fluid getFluid() {
    return supplier.get();
  }

  /** Pre-component buckets may carry only the legacy Potion tag. */
  private static PotionContents bucketContents(ItemStack stack) {
    PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
    if (contents != null && !contents.equals(PotionContents.EMPTY)) return contents;
    return new PotionContents(PotionUtils.getPotion(TagUtil.getTag(stack)));
  }

  @Override
  public String getDescriptionId(ItemStack stack) {
    Holder<Potion> potion = bucketContents(stack).potion().orElse(Potions.WATER);
    String bucketKey = Potion.getName(Optional.of(potion), getDescriptionId() + ".effect.");
    if (Util.canTranslate(bucketKey)) {
      return bucketKey;
    }
    return super.getDescriptionId();
  }

  @Override
  public Component getName(ItemStack stack) {
    Holder<Potion> potion = bucketContents(stack).potion().orElse(Potions.WATER);
    String bucketKey = Potion.getName(Optional.of(potion), getDescriptionId() + ".effect.");
    if (Util.canTranslate(bucketKey)) {
      return Component.translatable(bucketKey);
    }
    // default to filling with the contents
    return Component.translatable(getDescriptionId() + ".contents", Component.translatable(Potion.getName(Optional.of(potion), "item.minecraft.potion.effect.")));
  }

  @Override
  public ItemStack getDefaultInstance() {
    return PotionUtils.setPotion(new ItemStack(this), Potions.AWKWARD);
  }

  /** Block use pours the potion. Air use still drinks it, and tanks own their interactions. */
  @Override
  public InteractionResult useOn(UseOnContext context) {
    Level level = context.getLevel();
    Player player = context.getPlayer();
    ItemStack stack = context.getItemInHand();
    BlockPos hit = context.getClickedPos();
    BlockPos target = hit.relative(context.getClickedFace());
    PotionContents contents = bucketContents(stack);
    if (player == null || !contents.hasEffects()
        || !level.isInWorldBounds(target) || !level.hasChunkAt(target)
        || !level.mayInteract(player, hit) || !level.mayInteract(player, target)
        || !player.mayUseItemAt(target, context.getClickedFace(), stack)
        || !level.getBlockState(target).canBeReplaced()
        || level.getCapability(Capabilities.FluidHandler.BLOCK, hit, context.getClickedFace()) != null) {
      return InteractionResult.PASS;
    }
    if (!level.isClientSide) {
      var point = context.getClickLocation().relative(context.getClickedFace(), 0.01D);
      AreaEffectCloud cloud = new AreaEffectCloud(level, point.x, point.y, point.z);
      cloud.setOwner(player);
      cloud.setPotionContents(contents);
      cloud.setRadius(1.0F);
      cloud.setRadiusOnUse(-0.5F);
      cloud.setWaitTime(10);
      cloud.setRadiusPerTick(-cloud.getRadius() / cloud.getDuration());
      if (!level.addFreshEntity(cloud)) return InteractionResult.FAIL;
      if (!player.getAbilities().instabuild) {
        player.setItemInHand(context.getHand(), ItemUtils.createFilledResult(stack, player, new ItemStack(Items.BUCKET)));
      }
      player.awardStat(Stats.ITEM_USED.get(this));
      level.playSound(null, target, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
      level.gameEvent(player, GameEvent.FLUID_PLACE, target);
    }
    return InteractionResult.sidedSuccess(level.isClientSide);
  }

  @Override
  public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity living) {
    Player player = living instanceof Player p ? p : null;
    if (player instanceof ServerPlayer serverPlayer) {
      CriteriaTriggers.CONSUME_ITEM.trigger(serverPlayer, stack);
    }

    // Bucket effects last 2.5 times as long.
    if (!level.isClientSide) {
      for (MobEffectInstance effect : bucketContents(stack).getAllEffects()) {
        if (effect.getEffect().value().isInstantenous()) {
          effect.getEffect().value().applyInstantenousEffect(player, player, living, effect.getAmplifier(), 2.5D);
        } else {
          MobEffectInstance newEffect = new MobEffectInstance(effect.getEffect(), effect.getDuration() * 5 / 2, effect.getAmplifier(), effect.isAmbient(), effect.isVisible(), effect.showIcon());
          living.addEffect(newEffect);
        }
      }
    }

    if (player != null) {
      player.awardStat(Stats.ITEM_USED.get(this));
      if (!player.getAbilities().instabuild) {
        stack.shrink(1);
      }
    }

    if (player == null || !player.getAbilities().instabuild) {
      if (stack.isEmpty()) {
        return new ItemStack(Items.BUCKET);
      }
      if (player != null) {
        player.getInventory().add(new ItemStack(Items.BUCKET));
      }
    }
    living.gameEvent(GameEvent.DRINK);
    return stack;
  }

  @Override
  public void appendHoverText(ItemStack pStack, Item.TooltipContext pContext, List<Component> pTooltip, TooltipFlag pFlag) {
    PotionContents contents = bucketContents(pStack);
    contents.addPotionTooltip(pTooltip::add, 2.5f, 20.0F);
    for (MobEffectInstance effect : contents.getAllEffects()) {
      if (!effect.getEffect().value().isInstantenous() && effect.getDuration() > 0) {
        pTooltip.add(Component.translatable("item.modernfoundry.potion_bucket.duration_hint")
          .withStyle(net.minecraft.ChatFormatting.GRAY));
        break;
      }
    }
  }

  @Override
  public int getUseDuration(ItemStack pStack, LivingEntity entity) {
    return 96; // 3x duration of potion bottles
  }

  public static class PotionBucketWrapper extends FluidBucketWrapper {
    public PotionBucketWrapper(ItemStack container) {
      super(container);
    }

    @Nonnull
    @Override
    public FluidStack getFluid() {
      FluidStack stack = new FluidStack(((PotionBucketItem)container.getItem()).getFluid(), FluidType.BUCKET_VOLUME);
      TagUtil.setTag(stack, TagUtil.getTag(container));
      stack.set(DataComponents.POTION_CONTENTS, bucketContents(container));
      return stack;
    }
  }
}
