package io.kyrixen.tinyblox.entities;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

import io.kyrixen.tinyblox.Constants;
import io.kyrixen.tinyblox.entities.mob.MobEntity;
import io.kyrixen.tinyblox.entities.mob.Player;
import io.kyrixen.tinyblox.graphics.RendererStack;
import io.kyrixen.tinyblox.inventory.Item;
import io.kyrixen.tinyblox.sound.SoundManager;
import io.kyrixen.tinyblox.utils.RandomUtils;
import io.kyrixen.tinyblox.utils.TinyIdentifier;
import io.kyrixen.tinyblox.utils.TinyIdentifier.IdentifierType;
import io.kyrixen.tinyblox.utils.MiscUtils;
import io.kyrixen.tinyblox.world.Terrain;
import io.kyrixen.tinyblox.world.TerrainRenderer;
import io.kyrixen.tinyblox.world.chunk.ChunkLight;
import io.kyrixen.tinyblox.world.chunk.tile.TileRenderer;
import io.kyrixen.tinyblox.world.chunk.tile.TileRenderer.FlipType;

public class ItemEntity extends Entity {

    // Floating offsets
    private float floatOffsetY = 3f;
    private float floatOffsetX = 2f;

    // Item type
    private final Item item;

    // Player
    private final MobEntity mob;

    private final SoundManager soundManager;

    private final TinyIdentifier PICKUP_ITEM_SOUND = new TinyIdentifier("tinyblox", IdentifierType.SOUND, "pickup_item");

    public ItemEntity(float x, float y, SoundManager soundManager, Item item, MobEntity mob) {

        super(x, y, Constants.GRID_SIZE / 3, Constants.GRID_SIZE / 3);
        this.entityID = new TinyIdentifier("tinyblox", IdentifierType.ENTITY, "item_entity");

        this.soundManager = soundManager;

        this.item = item;
        this.mob = mob;
        this.texture = item.textureID();

        this.x += RandomUtils.randomInt(-3, 3);
        this.y += RandomUtils.randomInt(-3, 3);

        this.dirY = 1;
        this.dirX = 1;

    }


    @Override
    // Update item entity
    public void update(float deltaTime, Terrain terrain) {

        floatOffsetY += dirY * 15f * deltaTime;
        floatOffsetX += dirX * 1f * deltaTime;
        if(Math.abs(floatOffsetY) > 3f) dirY = dirY  * -1;
        if(Math.abs(floatOffsetX) > 2f) dirX = dirX  * -1;
        
        float itemCenterX = x + width / 2f;
        float itemCenterY = y + height / 2f;
        float mobCenterX = mob.x() + mob.width() / 2f;
        float mobCenterY = mob.y() + mob.height() / 2f;

        float dx = mobCenterX - itemCenterX;
        float dy = mobCenterY - itemCenterY;
        float distance = (float) Math.sqrt(dx * dx + dy * dy);

        if(distance <= 1f || distance > 48f) return;

        x += dx / distance * 15f * deltaTime;
        y += dy / distance * 15f * deltaTime;
        level = mob.level();

    }


    @Override
    // Render item entity
    public void render(Terrain terrain, TerrainRenderer terrainRenderer, Player player, TileRenderer tileRenderer, RendererStack rendererStack) {

        SpriteBatch batch = rendererStack.batch;

        // Get brightness and local light
        Color localLightColor = new ChunkLight(terrain.getLightColor((int) x / Constants.GRID_SIZE, (int) y / Constants.GRID_SIZE, level())).toColor();
        Color brightnessColor = new Color(terrainRenderer.getAmbientColor());

        localLightColor.add(brightnessColor);

        localLightColor.r = Math.min(1.25f, localLightColor.r);
        localLightColor.g = Math.min(1.25f, localLightColor.g);
        localLightColor.b = Math.min(1.25f, localLightColor.b);

        float r = 0.65f + localLightColor.r * 0.35f;
        float g = 0.65f + localLightColor.g * 0.35f;
        float b = 0.65f + localLightColor.b * 0.35f;

        batch.setColor(r, g, b, 1f);
        tileRenderer.draw(this.texture, (int)(x + floatOffsetX), (int) (y + floatOffsetY), Constants.GRID_SIZE / 2f, Constants.GRID_SIZE / 2f, FlipType.NONE, rendererStack);
        batch.setColor(1f, 1f, 1f, 1f);

    }

    // Pick up the item
    public Item pickup() {
        soundManager.getSound(PICKUP_ITEM_SOUND).play(MiscUtils.getFloatSound(40), RandomUtils.randomFloat(0.95f, 1.2f), 0f);
        return this.item;
    }

    // Gets current item
    public Item getItem() {
        return this.item;
    }

    @Override
    public String toString() {
        return "ItemEntity(" + this.currentID + ")[" + this.entityID + "] { " + "x: " + this.x + ", y: " + this.y  + ", level: " + this.level + " }";
    }


}
