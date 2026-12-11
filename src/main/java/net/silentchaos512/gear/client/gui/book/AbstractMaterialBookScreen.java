package net.silentchaos512.gear.client.gui.book;

import com.google.common.collect.ImmutableList;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.silentchaos512.gear.SilentGear;
import net.silentchaos512.gear.client.gui.book.page.Page;
import net.silentchaos512.gear.client.gui.book.page.SectionBuilder;
import net.silentchaos512.gear.client.gui.book.page.element.PageElement;
import net.silentchaos512.gear.client.gui.component.TexturedButton;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;

public class AbstractMaterialBookScreen extends Screen {
    public static final Identifier BOOK_TEXTURE = SilentGear.getId("textures/gui/guide_book.png");
    public static final Identifier PAGE_BACKWARD = Identifier.withDefaultNamespace("widget/page_backward");
    public static final Identifier PAGE_BACKWARD_HIGHLIGHTED = Identifier.withDefaultNamespace("widget/page_backward_highlighted");
    public static final Identifier PAGE_FORWARD = Identifier.withDefaultNamespace("widget/page_forward");
    public static final Identifier PAGE_FORWARD_HIGHLIGHTED = Identifier.withDefaultNamespace("widget/page_forward_highlighted");
    public static final Identifier PAGE_RETURN = SilentGear.getId("textures/gui/sprites/widget/page_return.png");
    public static final Identifier PAGE_RETURN_HIGHLIGHTED = SilentGear.getId("textures/gui/sprites/widget/page_return_highlighted.png");

    @Nullable private final Screen previousScreen;
    private List<Page> pages;
    private int leftPageIndex = 0;

    public AbstractMaterialBookScreen(@Nullable Screen previousScreen, Component title) {
        this(previousScreen, title, Collections.emptyList());
    }

    public AbstractMaterialBookScreen(@Nullable Screen previousScreen, Component title, List<Page> pages) {
        super(title);
        this.previousScreen = previousScreen;
        this.pages = ImmutableList.copyOf(pages);
    }

    public AbstractMaterialBookScreen(@Nullable Screen previousScreen, Component title, SectionBuilder pagesBuilder) {
        this(previousScreen, title, pagesBuilder.build());
    }

    protected void setPages(List<Page> pages) {
        // Ideally, this should only be called in the constructor
        this.pages = pages;
        this.leftPageIndex = 0;
    }

    protected void setPages(SectionBuilder builder) {
        // Ideally, this should only be called in the constructor
        setPages(builder.build());
    }

    @Nullable
    protected Page getLeftPage() {
        return getPage(this.leftPageIndex);
    }

    @Nullable
    protected Page getRightPage() {
        return getPage(this.leftPageIndex + 1);
    }

    @Nullable
    protected Page getPage(int index) {
        if (index >= 0 && index < this.pages.size()) {
            return this.pages.get(index);
        }
        return null;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    /**
     * Height of the book texture, which is drawn 20 pixels below the top of the layout.
     */
    private static final int BOOK_HEIGHT = 179;
    private static final int BOOK_TOP = 20;

    /**
     * The top of the book's layout, placed so the book itself is centered vertically like it already was horizontally
     * (#896). Never above the screen.
     */
    protected int top() {
        return Math.max(0, (this.height - BOOK_HEIGHT) / 2 - BOOK_TOP);
    }

    @Override
    protected void init() {
        this.initTitleLabel();
        this.initCommonControls();
        this.initPageComponents();
    }

    private void initTitleLabel() {
        int width = this.font.width(this.title.getString());
        int height = this.font.lineHeight + PageElement.VERTICAL_PADDING;
        int x = this.width / 2 - width / 2;
        int y = top() + 10;
        this.addRenderableOnly(new StringWidget(x, y, width, height, this.title, this.font));
    }

    private void initPageComponents() {
        ComponentAccess componentAccess = new ComponentAccess(this);

        var leftPage = this.getLeftPage();
        if (leftPage != null) {
            int pageX = this.width / 2 - 130;
            int pageY = top() + 30;
            leftPage.init(componentAccess, font, pageX, pageY, this.leftPageIndex);
            addPageNumberLabel(pageX, pageY, this.leftPageIndex + 1);
        }

        var rightPage = this.getRightPage();
        if (rightPage != null) {
            int pageX = this.width / 2 + 10;
            int pageY = top() + 30;
            rightPage.init(componentAccess, font, pageX, pageY, this.leftPageIndex + 1);
            addPageNumberLabel(pageX, pageY, this.leftPageIndex + 2);
        }
    }

    private void addPageNumberLabel(int pageX, int pageY, int pageNumber) {
        String pageNumberFormat = String.format("%d / %d", pageNumber, this.pages.size());
        var width = font.width(pageNumberFormat);
        var height = font.lineHeight + PageElement.VERTICAL_PADDING;
        int x = pageX + Page.PAGE_WIDTH / 2 - width / 2;
        int y = pageY + Page.PAGE_HEIGHT;
        this.addRenderableOnly(new StringWidget(x, y, width, height, Component.literal(pageNumberFormat), this.font));
    }

    private void initCommonControls() {
        // Page Back
        if (this.leftPageIndex > 0) {
            var pageBackwardSprites = new WidgetSprites(PAGE_BACKWARD, PAGE_BACKWARD, PAGE_BACKWARD_HIGHLIGHTED);
            this.addRenderableWidget(new TexturedButton(true, this.width / 2 - 140, top() + 199, 23, 13, pageBackwardSprites, button -> this.onPageBackward()));
        }
        // Page Forward
        if (this.leftPageIndex < this.pages.size() - 2) {
            var pageForwardSprites = new WidgetSprites(PAGE_FORWARD, PAGE_FORWARD, PAGE_FORWARD_HIGHLIGHTED);
            this.addRenderableWidget(new TexturedButton(true, this.width / 2 + 117, top() + 199, 23, 13, pageForwardSprites, button -> this.onPageForward()));
        }
        // Page Return
        var pageReturnSprites = new WidgetSprites(PAGE_RETURN, PAGE_RETURN, PAGE_RETURN_HIGHLIGHTED);
        this.addRenderableWidget(new TexturedButton(false, this.width / 2 - 140, top() + 7, 23, 13, pageReturnSprites, button -> this.onPageReturn()));
    }

    // 26.4 removed Screen#addRenderableOnly
    protected <T extends Renderable> T addRenderableOnly(T renderable) {
        this.renderables.add(renderable);
        return renderable;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
        super.extractBackground(graphics);
        graphics.pose().pushMatrix();
        graphics.blit(GuiPipeline.TEXTURED, BOOK_TEXTURE, this.width / 2 - 140, top() + 20, 0f, 0f, 280, 179, 512, 512);
        graphics.pose().popMatrix();
    }

    protected  void onPageBackward() {
        if (this.leftPageIndex > 1) {
            this.leftPageIndex -= 2;
            this.rebuildWidgets();
        }
    }

    protected void onPageForward() {
        if (this.leftPageIndex < this.pages.size() - 2) {
            this.leftPageIndex += 2;
            this.rebuildWidgets();
        }
    }

    protected void onPageReturn() {
        if (this.previousScreen != null) {
            var minecraft = Minecraft.getInstance();
            minecraft.execute(() -> minecraft.gui.setScreen(this.previousScreen));
        } else {
            this.onClose();
        }
    }

    @SuppressWarnings({"UnusedReturnValue", "unused"})
    public record ComponentAccess(AbstractMaterialBookScreen screen) {
        public <T extends GuiEventListener & Renderable & NarratableEntry> T addRenderableWidget(T widget) {
            return this.screen.addRenderableWidget(widget);
        }

        public <T extends Renderable> T addRenderableOnly(T renderable) {
            return this.screen.addRenderableOnly(renderable);
        }

        public <T extends GuiEventListener & NarratableEntry> T addWidget(T listener) {
            return this.screen.addWidget(listener);
        }
    }
}
