package com.gmail.rohzek.simpleindustry.loot;

import java.util.Set;

import com.gmail.rohzek.simpleindustry.items.SIItems;
import com.gmail.rohzek.simpleindustry.lib.ConfigurationManager;
import com.gmail.rohzek.simpleindustry.lib.ConfigurationManager.UpgradeSource;
import com.gmail.rohzek.simpleindustry.lib.Reference;
import com.mojang.serialization.MapCodec;

import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.event.LootTableLoadEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/** Puts efficiency upgrades in some dungeon, mineshaft and stronghold chests. */
public class UpgradeLoot 
{
	public static final DeferredRegister<MapCodec<? extends ICondition>> CONDITIONS = 
			DeferredRegister.create(NeoForgeRegistries.Keys.CONDITION_CODECS, Reference.MODID);
	
	static 
	{
		CONDITIONS.register("craftable_upgrades", () -> CraftableUpgradesCondition.CODEC);
	}
	
	private static final Set<String> CHESTS = Set.of("chests/simple_dungeon", "chests/abandoned_mineshaft",
			"chests/stronghold_corridor", "chests/stronghold_crossing");
	
	public static void addToChests(LootTableLoadEvent event) 
	{
		UpgradeSource source = ConfigurationManager.GENERAL.upgradeSource.get();
		if (source == UpgradeSource.CRAFT || !event.getName().getNamespace().equals("minecraft") || !CHESTS.contains(event.getName().getPath())) return;
		
		// Much more common when looting is the only way to get them
		float chance = source == UpgradeSource.LOOT ? 0.4f : 0.15f;
		event.getTable().addPool(LootPool.lootPool()
				.add(LootItem.lootTableItem(SIItems.EFFICIENCY_UPGRADE.get()))
				.when(LootItemRandomChanceCondition.randomChance(chance))
				.build());
	}
}
