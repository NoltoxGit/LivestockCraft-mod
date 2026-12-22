package fr.noltox.livestockcraft.entity.bovine;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import fr.noltox.livestockcraft.registry.ModLootConditions;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;

import java.util.List;
import java.util.Set;

/**
 * Loot condition {@code livestockcraft:bovine_breed}: passes when the dying bovine shows one of {@code breeds}
 * (skin ids such as {@code holstein} or {@code aurochs_cold}). Keeps every breed's drops in the one entity table that
 * loot viewers (JER, EMI Loot) read.
 */
public record BovineBreedCondition(List<String> breeds) implements LootItemCondition {

	public static final MapCodec<BovineBreedCondition> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
		Codec.STRING.listOf().fieldOf("breeds").forGetter(BovineBreedCondition::breeds)
	).apply(instance, BovineBreedCondition::new));

	public BovineBreedCondition {
		breeds = List.copyOf(breeds);
	}

	@Override
	public LootItemConditionType getType() {
		return ModLootConditions.BOVINE_BREED.get();
	}

	@Override
	public Set<LootContextParam<?>> getReferencedContextParams() {
		return Set.of(LootContextParams.THIS_ENTITY);
	}

	@Override
	public boolean test(LootContext context) {
		return context.getParamOrNull(LootContextParams.THIS_ENTITY) instanceof BovineEntity bovine
			&& breeds.contains(bovine.getSkinId());
	}

	/** Builder for datagen. */
	public static LootItemCondition.Builder breeds(List<String> breeds) {
		BovineBreedCondition condition = new BovineBreedCondition(breeds);
		return () -> condition;
	}
}
