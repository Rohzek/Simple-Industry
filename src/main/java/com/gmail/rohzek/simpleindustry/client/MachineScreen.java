package com.gmail.rohzek.simpleindustry.client;

import com.gmail.rohzek.simpleindustry.menu.MachineMenu;

//? if >=26.1 {
/*import net.minecraft.client.gui.GuiGraphicsExtractor;
*///?} else {
import net.minecraft.client.gui.GuiGraphics;
//?}
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

/** One screen for every machine, drawn with plain rectangles so no GUI textures are needed. */
public class MachineScreen extends AbstractContainerScreen<MachineMenu>
{
	public MachineScreen(MachineMenu menu, Inventory inventory, Component title) 
	{
		super(menu, inventory, title);
	}

	//? if >=26.1 {
	/*@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) 
	{
		super.extractBackground(graphics, mouseX, mouseY, partialTick);
		drawMachine(graphics);
	}
	
	private void drawMachine(GuiGraphicsExtractor graphics) 
	*///?} else {
	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) 
	{
		super.render(graphics, mouseX, mouseY, partialTick);
		renderTooltip(graphics, mouseX, mouseY);
	}
	
	@Override
	protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) 
	{
		drawMachine(graphics);
	}
	
	private void drawMachine(GuiGraphics graphics) 
	//?}
	{
		int x = leftPos, y = topPos;
		
		graphics.fill(x, y, x + imageWidth, y + imageHeight, 0xFFC6C6C6);
		
		for (Slot slot : menu.slots) 
		{
			graphics.fill(x + slot.x - 1, y + slot.y - 1, x + slot.x + 17, y + slot.y + 17, 0xFF555555);
			graphics.fill(x + slot.x, y + slot.y, x + slot.x + 16, y + slot.y + 16, 0xFF8B8B8B);
		}
		
		// Progress (or remaining fuel) bar
		if (menu.progressMax() > 0) 
		{
			int width = 24 * menu.progress() / menu.progressMax();
			graphics.fill(x + 80, y + 39, x + 104, y + 45, 0xFF555555);
			graphics.fill(x + 80, y + 39, x + 80 + width, y + 45, 0xFFFFFFFF);
		}
		
		if (menu.capacity() == 0) 
		{
			// No FE: show the fuel left beside the fuel slot
			int flame = 14 * menu.burn() / 1000;
			graphics.fill(x + 40, y + 54, x + 46, y + 68, 0xFF373737);
			graphics.fill(x + 40, y + 68 - flame, x + 46, y + 68, 0xFFFF9020);
			return;
		}
		
		// Energy bar
		int capacity = Math.max(1, menu.capacity());
		int filled = (int) (50L * menu.energy() / capacity);
		graphics.fill(x + 10, y + 17, x + 22, y + 69, 0xFF373737);
		graphics.fill(x + 11, y + 68 - filled, x + 21, y + 68, 0xFFD03020);
		
		String stored = menu.energy() + " / " + menu.capacity() + " FE";
		//? if >=26.1 {
		/*graphics.text(font, stored, x + 30, y + 60, 0xFF404040, false);
		*///?} else {
		graphics.drawString(font, stored, x + 30, y + 60, 0xFF404040, false);
		//?}
	}
}
