package mctbl.tinkersreborn.library.gui;

import java.util.List;
import java.util.Map;
import java.util.Stack;

import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import mctbl.tinkersreborn.common.TinkersRebornGeneral;
import mctbl.tinkersreborn.common.manuals.TinkersRebornTurnPageButton;
import mctbl.tinkersreborn.common.manuals.TinkersRebornTurnPageButton.ButtonType;
import mctbl.tinkersreborn.library.event.Sounds;
import mctbl.tinkersreborn.library.manuals.AbstractManualPage;
import mctbl.tinkersreborn.library.manuals.ManualBookData;

@SideOnly(Side.CLIENT)
public class GuiManual extends GuiScreen {

    private static final ResourceLocation bookTexture = new ResourceLocation(
        "tinkersreborn",
        "textures/gui/book/book.png");

    private static final float GUIMAXPERCENTAGE = 0.85f; // The maximum percentage that the manual GUI can occupy
    public static int COVER_WIDTH = 206;
    public static int COVER_HEIGHT = 200;
    public static int GUI_MARGIN = 12;

    protected int bookTotalPages;
    protected Stack<Integer> jumpFromPage = new Stack<>();
    protected int currentPage;
    protected int previousRenderPage;
    protected ManualBookData bookData;

    public float scale = 1.0f;
    protected int guiLeft;
    protected int guiTop;
    /*
     * [0, 19]
     */
    protected int manualTicks;

    private TinkersRebornTurnPageButton buttonNextPage;
    private TinkersRebornTurnPageButton buttonPreviousPage;
    private TinkersRebornTurnPageButton buttonHomePage;
    private TinkersRebornTurnPageButton buttonBackToJumpFrom;

    public static final int leftPageStartX = 19;
    public static final int rightPageStartX = 213;
    protected final int pageStartY = 17;

    public final float backgroundR;
    public final float backgroundG;
    public final float backgroundB;

    public RenderItem renderItem = new RenderItem();

    public GuiManual(ManualBookData bookData) {
        this.bookData = bookData;
        this.currentPage = 0;
        this.previousRenderPage = 0;

        int backGroundColor = bookData.getDefinition()
            .getColor();

        this.backgroundR = ((backGroundColor >> 16) & 0xFF) / 255.0f;
        this.backgroundG = ((backGroundColor >> 8) & 0xFF) / 255.0f;
        this.backgroundB = (backGroundColor & 0xFF) / 255.0f;

        this.buttonNextPage = new TinkersRebornTurnPageButton(1, COVER_WIDTH * 2 - 40, 172, ButtonType.nextPage);
        this.buttonPreviousPage = new TinkersRebornTurnPageButton(2, 22, 172, ButtonType.previousPage);
        this.buttonHomePage = new TinkersRebornTurnPageButton(3, 4, 5, ButtonType.homePage);
        this.buttonBackToJumpFrom = new TinkersRebornTurnPageButton(4, COVER_WIDTH - 9, 178, ButtonType.backToJumpFrom);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.manualTicks = (this.manualTicks + 1) % 20;

        if (this.previousRenderPage != this.currentPage) {
            this.previousRenderPage = this.currentPage;
            TinkersRebornGeneral.proxy
                .playSound(PositionedSoundRecord.func_147673_a(Sounds.getSoundResourceLocation(Sounds.turn_page)));
        }

        this.drawDefaultBackground();

        int manualMouseX = this.screenToManualX(mouseX);
        int manualMouseY = this.screenToManualY(mouseY);

        GL11.glPushMatrix();
        GL11.glPushAttrib(
            GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT | GL11.GL_TEXTURE_BIT);

        try {
            GL11.glTranslatef(this.guiLeft, this.guiTop, 0.0F);
            GL11.glScalef(this.scale, this.scale, 1.0F);

            this.setupManualRenderState();
            this.drawManualBackground();
            this.drawManualControls(manualMouseX, manualMouseY);

            this.drawManualPages(manualMouseX, manualMouseY, partialTicks);
        } finally {
            GL11.glPopAttrib();
            GL11.glPopMatrix();
        }

        super.drawScreen(mouseX, mouseY, partialTicks);

        this.drawManualTooltip(mouseX, mouseY, manualMouseX, manualMouseY);
    }

    private void drawManualTooltip(int mouseX, int mouseY, int manualX, int manualY) {
        int leftIndex = this.currentPage;
        int rightIndex = leftIndex + 1;
        List<AbstractManualPage> pages = this.bookData.getPages();
        if (manualX >= leftPageStartX && manualX <= leftPageStartX + AbstractManualPage.contentWidth
            && leftIndex < pages.size()) {
            pages.get(leftIndex)
                .drawToolTips(mouseX, mouseY, manualX - leftPageStartX, manualY - pageStartY, this);
        }
        if (manualX >= rightPageStartX && manualX <= rightPageStartX + AbstractManualPage.contentWidth
            && rightIndex < pages.size()) {
            pages.get(rightIndex)
                .drawToolTips(mouseX, mouseY, manualX - rightPageStartX, manualY - pageStartY, this);
        }
    }

    @Override
    public void drawHoveringText(List<String> textLines, int x, int y, FontRenderer font) {
        super.drawHoveringText(textLines, x, y, font);
    }

    @Override
    public void initGui() {
        super.initGui();
        this.bookData.getPages()
            .forEach(AbstractManualPage::setupTranslate);
        this.manualTicks = 0;

        this.scale = Math.max(
            0.99f,
            Math.min(
                (this.width - GUI_MARGIN * 2) * GUIMAXPERCENTAGE / (COVER_WIDTH * 2),
                (this.height - GUI_MARGIN * 2) * GUIMAXPERCENTAGE / COVER_HEIGHT));

        int renderedWidth = Math.round(COVER_WIDTH * 2 * scale);
        int renderedHeight = Math.round(COVER_HEIGHT * scale);

        this.guiLeft = (this.width - renderedWidth) / 2;
        this.guiTop = (this.height - renderedHeight) / 2;

        this.bookTotalPages = this.bookData.getPages()
            .size();
    }

    private void setupManualRenderState() {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);

        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glEnable(GL11.GL_BLEND);

        OpenGlHelper.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, 1, 0);

        GL11.glDisable(GL11.GL_LIGHTING);
    }

    private void drawManualBackground() {
        this.mc.getTextureManager()
            .bindTexture(bookTexture);
        GL11.glColor4f(backgroundR, backgroundG, backgroundB, 1.0F);
        func_146110_a(0, 0, 0.0F, 0.0F, COVER_WIDTH * 2, COVER_HEIGHT, 512.0F, 512.0F);

        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        func_146110_a(0, 0, 0.0F, 200, COVER_WIDTH * 2, COVER_HEIGHT, 512.0F, 512.0F);
    }

    private void drawManualPages(int manualMouseX, int manualMouseY, float partialTicks) {
        int leftIndex = this.currentPage;
        int rightIndex = leftIndex + 1;
        List<AbstractManualPage> pages = this.bookData.getPages();
        if (leftIndex < pages.size()) {
            pages.get(leftIndex)
                .renderPage(
                    leftPageStartX,
                    pageStartY,
                    manualMouseX - leftPageStartX,
                    manualMouseY - pageStartY,
                    partialTicks,
                    this.manualTicks,
                    this);
        }

        if (rightIndex < pages.size()) {
            pages.get(rightIndex)
                .renderPage(
                    rightPageStartX,
                    pageStartY,
                    manualMouseX - rightPageStartX,
                    manualMouseY - pageStartY,
                    partialTicks,
                    this.manualTicks,
                    this);
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) {
        super.mouseClicked(mouseX, mouseY, mouseButton);

        int manualX = this.screenToManualX(mouseX);
        int manualY = this.screenToManualY(mouseY);
        if (this.buttonNextPage.contains(manualX, manualY)) {
            this.currentPage = Math.min(this.bookTotalPages - 1, this.currentPage + 2);
        } else if (this.buttonPreviousPage.contains(manualX, manualY)) {
            this.currentPage = Math.max(0, this.currentPage - 2);
        } else if (this.buttonHomePage.contains(manualX, manualY)) {
            this.currentPage = 0;
        } else if (this.buttonBackToJumpFrom.contains(manualX, manualY)) {
            this.currentPage = this.jumpFromPage.pop();
        }

        int leftIndex = this.currentPage;
        int rightIndex = leftIndex + 1;
        List<AbstractManualPage> pages = this.bookData.getPages();
        if (manualX >= leftPageStartX && manualX <= leftPageStartX + AbstractManualPage.contentWidth
            && leftIndex < pages.size()) {
            pages.get(leftIndex)
                .mouseClicked(manualX - leftPageStartX, manualY - pageStartY, mouseButton, this);
        }
        if (manualX >= rightPageStartX && manualX <= rightPageStartX + AbstractManualPage.contentWidth
            && rightIndex < pages.size()) {
            pages.get(rightIndex)
                .mouseClicked(manualX - rightPageStartX, manualY - pageStartY, mouseButton, this);
        }
    }

    @Override
    public void handleMouseInput() {
        int scrollAmount = Mouse.getEventDWheel();

        if (scrollAmount > 0 && currentPage > 0) {
            this.currentPage = Math.max(0, this.currentPage - 2);
        } else if (scrollAmount < 0 && currentPage + 2 < this.bookTotalPages) {
            this.currentPage = Math.min(this.bookTotalPages - 1, this.currentPage + 2);
        } else {
            super.handleMouseInput();
        }
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) {
        switch (keyCode) {
            case Keyboard.KEY_RIGHT -> this.currentPage = Math.min(this.bookTotalPages - 1, this.currentPage + 2);
            case Keyboard.KEY_D -> this.currentPage = Math.min(this.bookTotalPages - 1, this.currentPage + 2);
            case Keyboard.KEY_LEFT -> this.currentPage = Math.max(0, this.currentPage - 2);
            case Keyboard.KEY_A -> this.currentPage = Math.max(0, this.currentPage - 2);
            case Keyboard.KEY_E -> {
                this.mc.displayGuiScreen((GuiScreen) null);
                this.mc.setIngameFocus();
            }
            default -> super.keyTyped(typedChar, keyCode);
        }
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    private void drawManualControls(int manualMouseX, int manualMouseY) {
        this.updateManualControlState();

        this.buttonNextPage.drawButton(this.mc, manualMouseX, manualMouseY);
        this.buttonPreviousPage.drawButton(this.mc, manualMouseX, manualMouseY);
        this.buttonHomePage.drawButton(this.mc, manualMouseX, manualMouseY);
        this.buttonBackToJumpFrom.drawButton(this.mc, manualMouseX, manualMouseY);
    }

    private void updateManualControlState() {
        this.buttonNextPage.visible = this.currentPage + 2 < this.bookTotalPages;
        this.buttonPreviousPage.visible = this.currentPage > 0;
        this.buttonHomePage.visible = this.currentPage != 0;
        this.buttonBackToJumpFrom.visible = !this.jumpFromPage.isEmpty();
    }

    private int screenToManualX(int screenX) {
        return MathHelper.floor_float((screenX - this.guiLeft) / this.scale);
    }

    private int screenToManualY(int screenY) {
        return MathHelper.floor_float((screenY - this.guiTop) / this.scale);
    }

    public void tryToJumpToPage(String name) {
        Map<String, Integer> indexMap = this.bookData.getIndexMap();
        if (indexMap.containsKey(name)) {
            this.jumpFromPage.add(this.currentPage);
            this.currentPage = indexMap.get(name) / 2 * 2;
        }
    }
}
