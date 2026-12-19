package io.kyrixen.tinyblox.menu.selection;

import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.utils.ScreenUtils;

import io.kyrixen.tinyblox.Constants;
import io.kyrixen.tinyblox.Engine;
import io.kyrixen.tinyblox.Main;
import io.kyrixen.tinyblox.graphics.RendererStack;
import io.kyrixen.tinyblox.graphics.texture.TextureManager;
import io.kyrixen.tinyblox.menu.Menu;
import io.kyrixen.tinyblox.menu.creator.Creator;
import io.kyrixen.tinyblox.menu.selection.uiselectionaddon.PopupSelect;
import io.kyrixen.tinyblox.menu.ui.Button;
import io.kyrixen.tinyblox.menu.ui.UIRenderer;
import io.kyrixen.tinyblox.platform.Platform;
import io.kyrixen.tinyblox.saving.blueprints.world.WorldBlueprint;
import io.kyrixen.tinyblox.sound.SoundManager;
import io.kyrixen.tinyblox.tutorial.Tutorial;
import io.kyrixen.tinyblox.utils.Logger;
import io.kyrixen.tinyblox.utils.Peripheral;
import io.kyrixen.tinyblox.utils.TinyIdentifier;
import io.kyrixen.tinyblox.utils.TinyIdentifier.IdentifierType;

public class Selection implements Screen {
    
    public boolean exit = false;
    
    private final Main main;

    private Button loadButton;
    private Button createButton;
    private Button deleteButton;

    private Button exportButton;
    private Button importButton;

    private PopupSelect popupSelect;
    private boolean popupShowed = false;
    private boolean worldDeleted = false;

    private SoundManager uiSoundManager;

    private final RendererStack rendererStack;

    private final TextureManager tex;
    private final UIRenderer uiRenderer;
    private final WorldList worldList;

    private static final TinyIdentifier grayButton = new TinyIdentifier("tinyblox", IdentifierType.TEXTURE,"gray_button");
    private static final TinyIdentifier redButton = new TinyIdentifier("tinyblox", IdentifierType.TEXTURE,"red_button");
    private static final TinyIdentifier greenButton = new TinyIdentifier("tinyblox", IdentifierType.TEXTURE,"green_button");
    private static final TinyIdentifier worldSlot = new TinyIdentifier("tinyblox", IdentifierType.TEXTURE, "world_slot");
    private static final TinyIdentifier popupWindow = new TinyIdentifier("tinyblox", IdentifierType.TEXTURE, "popup_window");


    public Selection(Main main, RendererStack rendererStack, TextureManager tex, UIRenderer uiRenderer) {
        this.main = main;
        this.rendererStack = rendererStack;
        this.tex = tex;
        this.uiRenderer = uiRenderer;
        this.worldList = new WorldList(tex.getTexture(worldSlot));
    }

    @Override
    public void show() {
        
        this.uiSoundManager = new SoundManager();

        this.loadButton = new Button(uiSoundManager);
        this.createButton = new Button(uiSoundManager);
        this.deleteButton = new Button(uiSoundManager);

        this.exportButton = new Button(uiSoundManager);
        this.importButton = new Button(uiSoundManager);

        this.popupSelect = new PopupSelect(uiSoundManager, "YOU DONT HAVE ANY WORLDS. DO YOU WANT TO START TUTORIAL?");

        init();
    
    }


    private void init() {
        
        uiSoundManager.loadUI();


        createButton.init(20, 8, 48 * 5, 16 * 5, "CREATE", 1.5f);
        createButton.initTexture(tex.getTexture(grayButton));

        loadButton.init(280, 8, 240, 80, "LOAD", 1.5f);
        loadButton.initTexture(tex.getTexture(grayButton));

        deleteButton.init(540, 8, 48 * 5, 16 * 5, "DELETE", 1.5f);
        deleteButton.initTexture(tex.getTexture(redButton));


        exportButton.init(588, Constants.WINDOW_HEIGHT - 8 - 16 * 4, 48 * 4, 16 * 4, "EXPORT", 1.5f);
        exportButton.initTexture(tex.getTexture(grayButton));
        
        importButton.init(20, Constants.WINDOW_HEIGHT - 8 - 16 * 4, 48 * 4, 16 * 4, "IMPORT", 1.5f);
        importButton.initTexture(tex.getTexture(grayButton));

        popupSelect.init(Constants.WINDOW_WIDTH / 2 - (32 * 12) / 2, Constants.WINDOW_HEIGHT - (Constants.WINDOW_HEIGHT / 2 + (24 * 12) / 2), 32 * 12, 24 * 12);
        popupSelect.initTexture(tex.getTexture(popupWindow), tex.getTexture(greenButton), tex.getTexture(redButton));

        List<WorldBlueprint> worlds = new ArrayList<>(WorldListScanner.getWorlds());
        worldList.updateWorldSlots(worlds);

    }

    // Game loop
    @Override
    public void render(float delta) {

        if(exit || (Gdx.input.isKeyPressed(Input.Keys.ESCAPE) && Gdx.input.isKeyPressed(Input.Keys.ALT_LEFT))) Gdx.app.exit();
        if(Peripheral.keyJustPressed(Input.Keys.ESCAPE)) main.setScreen(new Menu(main, rendererStack, tex));

        update(delta);
        draw();

    }

    private void update(float delta) {

        worldList.update(Peripheral.getMouseX(), Constants.WINDOW_HEIGHT - Peripheral.getMouseY(), Gdx.input.justTouched());

        if(worldList.getWorldCount() == 0 && !popupShowed && !worldDeleted) { popupSelect.showAndWait(); popupShowed = true; }

        popupSelect.updateState();
        if(popupSelect.isShowing()) return;

        if(popupSelect.getResult()) main.setScreen(new Tutorial(main, rendererStack, tex));


        loadButton.updateState();
        createButton.updateState();
        deleteButton.updateState();

        exportButton.updateState();
        importButton.updateState();

        if(createButton.pressed()) main.setScreen(new Creator(main, rendererStack, tex, uiRenderer));
        if(loadButton.pressed() && worldList.canLoad()) { Constants.CURRENT_WORLD = worldList.getWorld().worldName; main.setScreen(new Engine(main, rendererStack, tex)); }
        if(deleteButton.pressed()) { worldList.deleteWorld();  worldDeleted = true; }

        if(exportButton.pressed()) Platform.worldIE.exportWorld(worldList.getWorld().worldName);
        if(importButton.pressed()) Platform.worldIE.importWorld(worldList);
    
    }

    private void draw() {

        ScreenUtils.clear(0.45f, 0.70f, 0.95f, 1f);

        uiRenderer.showSelectionBackground(rendererStack);

        rendererStack.batch.begin();

        worldList.render(rendererStack);
        
        loadButton.render(rendererStack);
        createButton.render(rendererStack);
        deleteButton.render(rendererStack);
        
        exportButton.render(rendererStack);
        importButton.render(rendererStack);

        popupSelect.render(rendererStack);
        
        rendererStack.batch.end();

    }

    @Override
    public void resize(int width, int height) {
        // If the window is minimized on a desktop (LWJGL3) platform, width and height are 0, which causes problems.
        // In that case, we don't resize anything, and wait for the window to be a normal size before updating.
        if(width <= 0 || height <= 0) return;

        Constants.WINDOW_WIDTH = width;
        Constants.WINDOW_HEIGHT = height;
 
        worldList.resize(width, height);

        loadButton.resize(width, height);
        createButton.resize(width, height);
        deleteButton.resize(width, height);

        exportButton.resize(width, height);
        importButton.resize(width, height);

        popupSelect.resize(width, height);

        rendererStack.resize(width, height);

        Logger.LOGGER.info("SELECTION", "Resizing window!");

    }

    @Override
    public void pause() {
        // Invoked when your application is paused.
    }

    @Override
    public void resume() {
        // Invoked when your application is resumed after pause.
    }

    @Override
    public void hide() {
        // This method is called when another screen replaces this one.
    }

    @Override
    public void dispose() {

        Logger.LOGGER.info("MENU", "On menu cleanup");

        if(rendererStack != null) rendererStack.dispose();
        
        uiSoundManager.cleanup();
    
    }

}
