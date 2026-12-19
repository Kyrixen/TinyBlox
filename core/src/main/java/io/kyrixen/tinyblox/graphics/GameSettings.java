package io.kyrixen.tinyblox.graphics;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;

import io.kyrixen.tinyblox.Constants;
import io.kyrixen.tinyblox.graphics.texture.TextureManager;
import io.kyrixen.tinyblox.menu.settings.uisettingsaddon.ToggleButton;
import io.kyrixen.tinyblox.menu.settings.uisettingsaddon.ToggleButton.ToggleButtonState;
import io.kyrixen.tinyblox.menu.ui.Button;
import io.kyrixen.tinyblox.menu.ui.Slider;
import io.kyrixen.tinyblox.sound.SoundManager;
import io.kyrixen.tinyblox.utils.RendererUtils;
import io.kyrixen.tinyblox.utils.TinyIdentifier;
import io.kyrixen.tinyblox.utils.TinyIdentifier.IdentifierType;

public class GameSettings {

    private boolean showing = false;
    private boolean redirectMenu = false;
    
    private final Button exitButton;
    private final Button exitButtonMenu;

    private final ToggleButton fpsButton;
    private final ToggleButton vsyncButton;

    private final Slider fpsSlider;
    private final Slider musicSlider;

    private final SoundManager uiSoundManager;
    private final TextureManager textureManager;

    private static final TinyIdentifier grayButton = new TinyIdentifier("tinyblox", IdentifierType.TEXTURE,"gray_button");
    private static final TinyIdentifier redButton = new TinyIdentifier("tinyblox", IdentifierType.TEXTURE,"red_button");
    private static final TinyIdentifier whiteSlider = new TinyIdentifier("tinyblox", IdentifierType.TEXTURE,"white_slider");


    // Constructor
    public GameSettings(TextureManager textureManager) {

        this.textureManager = textureManager;

        this.uiSoundManager = new SoundManager();


        this.exitButton = new Button(uiSoundManager);
        this.exitButtonMenu = new Button(uiSoundManager);
        this.fpsButton = new ToggleButton(uiSoundManager);
        this.vsyncButton = new ToggleButton(uiSoundManager);

        this.fpsSlider = new Slider(uiSoundManager);
        this.musicSlider = new Slider(uiSoundManager);


        init();

    }


    // Helper methods //

    private void init() {

        uiSoundManager.loadUI();

        exitButton.init(Constants.GRID_SIZE * 17, 118, 48 * 5, 16 * 5, "EXIT", 1.5f);
        exitButton.initTexture(textureManager.getTexture(grayButton));

        exitButtonMenu.init(Constants.GRID_SIZE * 17, 32, 48 * 5, 16 * 5, "EXIT MENU", 1.25f);
        exitButtonMenu.initTexture(textureManager.getTexture(redButton));

        fpsButton.init(Constants.GRID_SIZE * 17, 388, 48 * 5, 16 * 5, "SHOW FPS", 1.5f);
        fpsButton.initTexture(textureManager.getTexture(grayButton));

        vsyncButton.init(Constants.GRID_SIZE * 17, 474, 48 * 5, 16 * 5, "VSYNC", 1.5f);
        vsyncButton.initTexture(textureManager.getTexture(grayButton));
        vsyncButton.setToggleState(ToggleButtonState.ON);

        fpsSlider.init(Constants.GRID_SIZE * 10, 220, 128 * 4, 16 * 4, Constants.FPS / 1000f, 1000f, "FPS");
        fpsSlider.initTexture(textureManager.getTexture(whiteSlider), Color.LIGHT_GRAY, Color.GRAY, Color.DARK_GRAY);

        musicSlider.init(Constants.GRID_SIZE * 10, 300, 128 * 4, 16 * 4, Constants.VOLUME / 100f, 100f, "VOLUME");
        musicSlider.initTexture(textureManager.getTexture(whiteSlider), Color.LIGHT_GRAY, Color.GRAY, Color.DARK_GRAY);

    }

    public void update() {
     
        exitButton.updateState();
        exitButtonMenu.updateState();
        fpsButton.updateState();
        vsyncButton.updateState();

        fpsSlider.updateState();
        musicSlider.updateState();

        if(exitButton.pressed()) showing = false;
        if(exitButtonMenu.pressed()) { showing = false; redirectMenu = true; }
        
        if(fpsButton.pressed()) Constants.SHOW_FPS = !Constants.SHOW_FPS;
        if(vsyncButton.pressed()) { RendererUtils.updateVsync(!Constants.VSYNC); }

        if(fpsSlider.pressed()) { RendererUtils.updateFPS(fpsSlider.getValue()); }
        if(musicSlider.pressed()) { Constants.VOLUME = musicSlider.getValue(); }

    }

    public void render(RendererStack rendererStack) {

        rendererStack.shape.begin(ShapeType.Filled);
        rendererStack.shape.setColor(0.05f, 0.05f, 0.05f, 0.65f);
        rendererStack.shape.rect(0, 0, Constants.WINDOW_WIDTH, Constants.WINDOW_HEIGHT);
        rendererStack.shape.setColor(1f, 1f, 1f, 1f);
        rendererStack.shape.end();

        rendererStack.batch.begin();
        exitButton.render(rendererStack);
        exitButtonMenu.render(rendererStack);
        fpsButton.render(rendererStack);
        vsyncButton.render(rendererStack);
        rendererStack.batch.end();

        fpsSlider.render(rendererStack);
        musicSlider.render(rendererStack);

    }

    public void resize(int width, int height) {

        exitButton.resize(width, height);
        exitButtonMenu.resize(width, height);
        
        fpsButton.resize(width, height);
        vsyncButton.resize(width, height);

        fpsSlider.resize(width, height);
        musicSlider.resize(width, height);

    }

    // Setter and Getters //

    public void setShow(boolean show) {
        this.showing = show;
    }

    public boolean isShowing() {
        return this.showing;
    }

    public boolean shouldRedirectToMenu() {
        return this.redirectMenu;
    }

}
