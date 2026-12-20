package io.kyrixen.tinyblox;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;

import io.kyrixen.tinyblox.crafting.recipe.RecipeRegister;
import io.kyrixen.tinyblox.crafting.rendering.CraftingRenderer;
import io.kyrixen.tinyblox.entities.mob.Player;
import io.kyrixen.tinyblox.graphics.FPSCounter;
import io.kyrixen.tinyblox.graphics.GameSettings;
import io.kyrixen.tinyblox.graphics.RendererStack;
import io.kyrixen.tinyblox.graphics.animation.AnimationManager;
import io.kyrixen.tinyblox.graphics.texture.TextureManager;
import io.kyrixen.tinyblox.hud.HUDRenderer;
import io.kyrixen.tinyblox.inventory.ItemRegister;
import io.kyrixen.tinyblox.menu.Menu;
import io.kyrixen.tinyblox.saving.entities.PlayerLoader;
import io.kyrixen.tinyblox.saving.world.WorldManager;
import io.kyrixen.tinyblox.sound.SoundManager;
import io.kyrixen.tinyblox.utils.DebugInfo;
import io.kyrixen.tinyblox.utils.Logger;
import io.kyrixen.tinyblox.utils.MiscUtils;
import io.kyrixen.tinyblox.utils.Peripheral;
import io.kyrixen.tinyblox.utils.RendererUtils;
import io.kyrixen.tinyblox.world.Camera;
import io.kyrixen.tinyblox.world.EnemySpawner;
import io.kyrixen.tinyblox.world.FrequencyType;
import io.kyrixen.tinyblox.world.Terrain;
import io.kyrixen.tinyblox.world.TerrainRenderer;
import io.kyrixen.tinyblox.world.TimeCycle;
import io.kyrixen.tinyblox.world.TimeCycle.DayTime;
import io.kyrixen.tinyblox.world.chunk.structures.StructureRegister;
import io.kyrixen.tinyblox.world.chunk.tile.TileRegister;
import io.kyrixen.tinyblox.world.chunk.tile.TileRenderer;

public class Engine implements Screen {

    // Main reference
    private final Main main;

    // Player
    private Player player;

    // Flag for exiting
    public boolean exit = false;

    // Autosave counter
    private long lastAutoSave;

    // Module components
    private Controller controller;
    private final TextureManager textures;
    private final AnimationManager animations;
    private final RendererStack rendererStack;
    private TileRenderer tileRenderer;
    private TerrainRenderer terrainRenderer;
    private CraftingRenderer craftingRenderer;
    private HUDRenderer hudRenderer;
    private GameSettings gameSettings;
    private Terrain terrain;
    private TimeCycle timeCycle;
    private FPSCounter fpsCounter;
    private SoundManager soundManager;
    private EnemySpawner enemySpawner;


    public Engine(Main main, RendererStack rendererStack, TextureManager tex) {
        this.main = main;
        this.textures = tex;
        this.rendererStack = rendererStack;
        this.animations = new AnimationManager();
    }

    @Override
    public void show() {

        // Module components init
        controller = new Controller();
        tileRenderer = new TileRenderer(textures);
        terrainRenderer = new TerrainRenderer(tileRenderer);
        craftingRenderer = new CraftingRenderer(textures);
        hudRenderer = new HUDRenderer(textures);
        gameSettings = new GameSettings(textures);
        terrain = new Terrain(Constants.MAP_WIDTH, Constants.MAP_HEIGHT, (int) Math.floor(Math.random() * Integer.MAX_VALUE), FrequencyType.NORMAL, false);
        timeCycle = new TimeCycle();
        fpsCounter = new FPSCounter();
        soundManager = new SoundManager();
        enemySpawner = new EnemySpawner(soundManager);

        init();

    }


    private void init() {

        // Sets input processor
        Gdx.input.setInputProcessor(new Peripheral());

        // Initialize sprites
        textures.loadHUD();
        textures.loadGame();

        // Initialize animations
        animations.loadAnimations(textures);

        // Sound init
        soundManager.loadSFX();
        soundManager.loadHUD();
        soundManager.loadUI();

        // Load tiles
        TileRegister.initTiles();

        // Load items
        ItemRegister.initItems();

        // Load recipes
        RecipeRegister.initRecipes();

        // Load structures
        StructureRegister.initStructures();

        // Terrain init
        terrain.init(soundManager);

        // Time init
        timeCycle.setDayTime(DayTime.DAY);
        terrain.rebuildLighting();

        // Spawn cords
        int[] spawn = MiscUtils.spawnNearCenter(terrain);

        player = PlayerLoader.load(rendererStack.camera, soundManager, animations);
        if(player == null || player.isDead()) { player = new Player(spawn[0], spawn[1], rendererStack.camera, soundManager, animations); player.setLevel((byte) spawn[2]); }
        player.initTexture();

        lastAutoSave = System.currentTimeMillis();

    }

    // Game loop
    @Override
    public void render(float delta) {

        if(exit || (Gdx.input.isKeyPressed(Input.Keys.ESCAPE) && Gdx.input.isKeyPressed(Input.Keys.ALT_LEFT))) Gdx.app.exit();
        if(Peripheral.keyJustPressed(Input.Keys.ESCAPE)) gameSettings.setShow(!gameSettings.isShowing());
    
        update(delta);
        render();

        RendererUtils.limitFPS();

    }

    private void update(float delta) {

        if(gameSettings.isShowing()) { gameSettings.update(); return; }
        if(gameSettings.shouldRedirectToMenu()) { WorldManager.saveWorld(terrain, player); main.setScreen(new Menu(main, rendererStack, textures)); }

        Camera camera = rendererStack.camera;

        timeCycle.updateDayTime(delta);
        DebugInfo.updateTime(timeCycle);
        terrainRenderer.updateAmbient(timeCycle);

        enemySpawner.updateSpawnRate(timeCycle);
        controller.update(delta, player, Peripheral.mouseScroll(), terrain);

        enemySpawner.spawn(player, terrain);

        player.update(delta, terrain);
        terrain.updateEntities(delta, player);

        // Update terrain
        terrain.updateLoadedChunks(player, soundManager);
        terrain.update();

        // Update camera
        camera.follow(player);
        terrainRenderer.checkRendered(terrain, camera);

        // Update player specific
        player.updateSelector();
        player.checkDropPickup(terrain);

        player.stats(camera);
        DebugInfo.updatePlayer(player);

        // Update HUD
        hudRenderer.update(player);

        if(player.isDead()) {
            Logger.LOGGER.debug("ENGINE", "Player is dead! Health: " + player.getHealth() + " | Game Over.");

            player.throwLoot(player, terrain);

            player.getInventory().clear();
            
            int[] spawn = MiscUtils.spawnNearCenter(terrain);            
            player.setX(spawn[0]);
            player.setY(spawn[1]);
            player.setLevel((byte) spawn[2]);
            player.setHealth(150 / Constants.DIFFICULTY.getDiffMult());
            
        }


        if(System.currentTimeMillis() - lastAutoSave >= Constants.AUTOSAVE_INTERVAL * 1000) {
            long start = System.currentTimeMillis();
            WorldManager.saveWorld(terrain, player);
            lastAutoSave = System.currentTimeMillis(); 
            long saveTime = System.currentTimeMillis() - start;
            DebugInfo.updateLastSave(saveTime);
            Logger.LOGGER.info("AUTOSAVE", "Save took: " + saveTime + "ms");
        }

    }

    private void render() {

        // Get renderers
        SpriteBatch batch = rendererStack.batch;
        ShapeRenderer shape = rendererStack.shape;

        // Clear window
        RendererUtils.clear();

        // Lower World
        batch.begin();
        terrainRenderer.renderLower(terrain, player, rendererStack);
        batch.end();

        // World highlights
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);


        // Entities
        batch.begin();
        terrainRenderer.renderEntities(terrain, player, rendererStack);
        player.render(terrain, terrainRenderer, player, tileRenderer, rendererStack);
        batch.end();

        // Above Terrain and Terrain Depth Overlay
        batch.begin();
        terrainRenderer.renderAbove(terrain, player, rendererStack);
        terrainRenderer.renderDepthOverlay(terrain, player, timeCycle, rendererStack);
        batch.end();

        shape.begin(ShapeType.Line);
        terrainRenderer.drawHeightEdges(terrain, player, rendererStack);
        player.renderSelector(rendererStack, terrain, terrainRenderer);
        shape.end();

        Gdx.gl.glDisable(GL20.GL_BLEND);

        // UI
        batch.begin();
        player.renderInvetory(textures, rendererStack);
        player.renderCraftingMenu(craftingRenderer, rendererStack);
        hudRenderer.render(rendererStack);
        fpsCounter.printFPS(rendererStack);
        DebugInfo.printDebugInfo(rendererStack);
        batch.end();


        // UI highlights
        shape.begin(ShapeType.Line);
        player.drawInventoryHighlight(rendererStack);
        shape.end();

        // Game settings
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        if(gameSettings.isShowing()) gameSettings.render(rendererStack);
        Gdx.gl.glDisable(GL20.GL_BLEND);

    }

    @Override
    public void resize(int width, int height) {
        // If the window is minimized on a desktop (LWJGL3) platform, width and height are 0, which causes problems.
        // In that case, we don't resize anything, and wait for the window to be a normal size before updating.
        if(width <= 0 || height <= 0) return;

        Constants.WINDOW_HEIGHT = height;
        Constants.WINDOW_WIDTH = width;

        hudRenderer.resize(width, height);
        gameSettings.resize(width, height);

        DebugInfo.resize(width, height);

        player.getInventoryRenderer().resize(width, height);
        player.getCraftingManager().resize(width, height);

        rendererStack.resize(width, height);

        Logger.LOGGER.info("ENGINE", "Resizing window!");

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

        Logger.LOGGER.info("ENGINE", "On cleanup");

        // Save world state
        WorldManager.saveWorld(terrain, player);

        // Clean up textures
        if(textures != null) { textures.cleanup(); }

        terrain.cleanup();

        if(soundManager != null) soundManager.cleanup();
        if(rendererStack != null) rendererStack.dispose();
    
    }

}
