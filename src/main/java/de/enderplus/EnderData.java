package de.enderplus;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.world.item.ItemStack;

/** Wird am Spieler gespeichert und bleibt auch nach dem Tod erhalten. */
public record EnderData(int unlocked, List<Entry> items) {
	public record Entry(int slot, ItemStack stack) {
		static final Codec<Entry> CODEC = RecordCodecBuilder.create(i -> i.group(
				Codec.INT.fieldOf("slot").forGetter(Entry::slot),
				ItemStack.CODEC.fieldOf("stack").forGetter(Entry::stack)
		).apply(i, Entry::new));
	}

	static final Codec<EnderData> CODEC = RecordCodecBuilder.create(i -> i.group(
			Codec.INT.fieldOf("unlocked").forGetter(EnderData::unlocked),
			Entry.CODEC.listOf().fieldOf("items").forGetter(EnderData::items)
	).apply(i, EnderData::new));

	public static final AttachmentType<EnderData> TYPE = AttachmentRegistry.create(
			EnderPlus.id("ender_data"),
			builder -> builder.persistent(CODEC).copyOnDeath());

	static void initialize() {
	}
}
