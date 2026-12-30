package de.enderplus;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.Blocks;

public class EnderPlus implements ModInitializer {
	public static final MenuType<EnderMenu> MENU = Registry.register(
			BuiltInRegistries.MENU,
			id("ender"),
			new MenuType<>(EnderMenu::new, FeatureFlagSet.of()));

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath("enderplus", path);
	}

	@Override
	public void onInitialize() {
		EnderData.initialize();

		UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
			BlockPos pos = hit.getBlockPos();
			if (player.isSpectator() || !level.getBlockState(pos).is(Blocks.ENDER_CHEST)) {
				return InteractionResult.PASS;
			}
			// Schleichen mit Item in der Hand: Block platzieren wie gewohnt
			if (player.isSecondaryUseActive()
					&& (!player.getMainHandItem().isEmpty() || !player.getOffhandItem().isEmpty())) {
				return InteractionResult.PASS;
			}
			// Fester Block darueber: Truhe bleibt zu
			BlockPos above = pos.above();
			if (level.getBlockState(above).isRedstoneConductor(level, above)) {
				return InteractionResult.PASS;
			}
			if (!level.isClientSide()) {
				player.openMenu(new SimpleMenuProvider(
						(containerId, inventory, p) -> new EnderMenu(containerId, inventory, new EnderStorage(p), pos),
						Component.translatable("container.enderchest")));
				level.playSound(null, pos, SoundEvents.ENDER_CHEST_OPEN, SoundSource.BLOCKS, 0.5F, 1.0F);
			}
			return InteractionResult.SUCCESS;
		});
	}
}
