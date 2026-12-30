package com.gmail.rohzek.simpleindustry.selftest;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.gmail.rohzek.simpleindustry.SimpleIndustry;
import com.gmail.rohzek.simpleindustry.blockentities.MachineBlockEntity;
import com.gmail.rohzek.simpleindustry.blocks.MachineBlock;
import com.gmail.rohzek.simpleindustry.blocks.SIBlocks;
import com.gmail.rohzek.simpleindustry.client.MachineScreen;
import com.gmail.rohzek.simpleindustry.menu.MachineMenu;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;

/** Development only. Joins a world, draws every machine and its screen, then closes the game. */
public class ClientTest 
{
	private static final Set<Object> DRAWN = new HashSet<>();
	private static int ticks;
	private static int waiting;
	
	public static void register() 
	{
		NeoForge.EVENT_BUS.addListener(ClientTest::tick);
		NeoForge.EVENT_BUS.addListener(ClientTest::drawn);
	}
	
	private static void drawn(ScreenEvent.Render.Post event) 
	{
		if (event.getScreen() instanceof MachineScreen screen) DRAWN.add(((MachineMenu) screen.getMenu()).getType());
	}
	
	private static List<MachineBlock> machines() 
	{
		return List.of(SIBlocks.GENERATOR.get(), SIBlocks.BATTERY.get(), SIBlocks.PULVERIZER.get(), 
				SIBlocks.ELECTRIC_SMELTER.get(), SIBlocks.FUEL_PULVERIZER.get());
	}
	
	private static void tick(ClientTickEvent.Post event) 
	{
		Minecraft minecraft = Minecraft.getInstance();
		MinecraftServer server = minecraft.getSingleplayerServer();
		if (minecraft.player == null || server == null) 
		{
			// If the world never opens, the log says what was on screen instead
			if (++waiting % 600 == 0) 
			{
				//? if >=26.2 {
				/*Object screen = minecraft.gui.screen();
				*///?} else {
				Object screen = minecraft.screen;
				//?}
				SimpleIndustry.LOGGER.info("CLIENTTEST waiting on {}", screen);
			}
			return;
		}
		ticks++;
		
		List<MachineBlock> machines = machines();
		BlockPos base = new BlockPos(0, 200, 0);
		
		if (ticks == 40) server.execute(() -> {
			var level = server.overworld();
			for (int i = 0; i < machines.size(); i++) level.setBlock(base.east(i), machines.get(i).defaultBlockState(), 3);
			level.setBlock(base.east(machines.size()), SIBlocks.CABLE.get().defaultBlockState(), 3);
			level.setBlock(base.offset(2, -1, 2), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 3);
			// Stand on the stone looking at the machines, so they and Jade's overlay are drawn
			server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "tp @a 2.5 200 2.5 180 20");
		});
		
		// Open each machine's screen in turn
		int index = (ticks - 100) / 30;
		if (ticks >= 100 && (ticks - 100) % 30 == 0 && index < machines.size()) server.execute(() -> {
			ServerPlayer player = server.getPlayerList().getPlayers().get(0);
			player.closeContainer();
			player.openMenu((MachineBlockEntity) server.overworld().getBlockEntity(base.east(index)));
		});
		
		if (ticks == 100 + 30 * machines.size() + 20) 
		{
			if (DRAWN.size() == machines.size()) SimpleIndustry.LOGGER.info("CLIENTTEST PASS");
			else SimpleIndustry.LOGGER.error("CLIENTTEST FAIL: only drew {} of {} screens", DRAWN.size(), machines.size());
			minecraft.stop();
		}
	}
}
