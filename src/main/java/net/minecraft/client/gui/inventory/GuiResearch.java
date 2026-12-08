package net.minecraft.client.gui.inventory;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.ContainerResearch;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

import java.io.IOException;

// Remember keyBindResearch
public class GuiResearch extends GuiContainer
{
    /** The player inventory currently bound to this GuiEnchantment instance. */
    private final InventoryPlayer playerInventory;
    private final ContainerResearch container;

    private static final ResourceLocation researchGuiTextures = new ResourceLocation("textures/gui/container/research.png");

    public GuiResearch(InventoryPlayer playerInv, World worldIn)
    {
        super(new ContainerResearch(playerInv, worldIn));
        this.playerInventory=playerInv;
        this.container = (ContainerResearch) this.inventorySlots;
        this.ySize=192;
    }

    /**
     * Draw the foreground layer for the GuiContainer (everything in front of the items). Args : mouseX, mouseY
     */
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY)
    {
        this.fontRendererObj.drawString(I18n.format("container.research", new Object[0]), 8, 6, 4210752);
        this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 4210752);

        ItemStack researchItem = this.container.tableInventory.getStackInSlot(0);
        if (researchItem != null)
        {
            int lineCount = this.fontRendererObj.listFormattedStringToWidth(I18n.format("desc."+researchItem.getUnlocalizedName()), 119).size();
            float scale = (lineCount > 7) ? 0.80F : 1.0F;
            // black: 0x1E1E1E, brown: 0x3F3322
            this.fontRendererObj.drawSplitStringScale(EnumChatFormatting.ITALIC+I18n.format("desc."+researchItem.getUnlocalizedName()), 48 /*49,42*/, 20 /*22,16*/, 119 /*114,123 -> good options: 119, 116*/, 0x1E1E1E,scale);
        }
    }

    /**
     * Args : renderPartialTicks, mouseX, mouseY
     */
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY)
    {
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        this.mc.getTextureManager().bindTexture(researchGuiTextures);
        int i = (this.width - this.xSize) / 2;
        int j = (this.height - this.ySize) / 2;
        this.drawTexturedModalRect(i, j, 0, 0, this.xSize, this.ySize);
    }

    /**
     * Called when the mouse is clicked. Args : mouseX, mouseY, clickedButton
     */
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException
    {
        super.mouseClicked(mouseX, mouseY, mouseButton);
    }

    /**
     * Called from the main game loop to update the screen.
     */
    public void updateScreen()
    {
        super.updateScreen();
        this.updateDescription();
    }

    public void updateDescription()
    {
        // TODO:
    }
}
