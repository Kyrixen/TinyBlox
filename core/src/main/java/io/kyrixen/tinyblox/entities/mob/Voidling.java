package io.kyrixen.tinyblox.entities.mob;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;

import io.kyrixen.tinyblox.Constants;
import io.kyrixen.tinyblox.collision.EntityCollision;
import io.kyrixen.tinyblox.graphics.RendererStack;
import io.kyrixen.tinyblox.sound.SoundManager;
import io.kyrixen.tinyblox.utils.RandomUtils;
import io.kyrixen.tinyblox.utils.TinyIdentifier;
import io.kyrixen.tinyblox.utils.TinyIdentifier.IdentifierType;
import io.kyrixen.tinyblox.world.Terrain;
import io.kyrixen.tinyblox.world.TerrainRenderer;
import io.kyrixen.tinyblox.world.chunk.ChunkLight;
import io.kyrixen.tinyblox.world.chunk.tile.Tile;
import io.kyrixen.tinyblox.world.chunk.tile.TileRenderer;
import io.kyrixen.tinyblox.world.chunk.tile.TileStack;

public class Voidling extends Enemy {
    
    private Player player = null;

    public Voidling(float x, float y, SoundManager soundManager) {
        
        super(x, y, soundManager);
        this.entityID = new TinyIdentifier("tinyblox", IdentifierType.ENTITY, "voidling");

        this.maxHealth = (int) (40 * Constants.DIFFICULTY.getDiffMult());
        this.health = 40 * Constants.DIFFICULTY.getDiffMult();

        this.attackDamage = (int) (20 * Constants.DIFFICULTY.getDiffMult());

        this.activationRange = 3;

        this.setSpeed(Speed.SNAIL);

    }
    
    public Voidling(int id, float x, float y, SoundManager soundManager) {
        
        super(id, x, y, soundManager);
        this.entityID = new TinyIdentifier("tinyblox", IdentifierType.ENTITY, "voidling");

        this.maxHealth = (int) (40 * Constants.DIFFICULTY.getDiffMult());
        this.health = 40 * Constants.DIFFICULTY.getDiffMult();

        this.attackDamage = (int) (20 * Constants.DIFFICULTY.getDiffMult());

        this.activationRange = 3;

        this.setSpeed(Speed.SNAIL);

    }


    @Override
    public void update(float deltaTime, Terrain terrain) {

        super.update(deltaTime, terrain);

        if(player != null) teleportPlayer(player, terrain);

    }

    @Override
    public void render(Terrain terrain, TerrainRenderer terrainRenderer, Player player, TileRenderer tileRenderer, RendererStack rendererStack) {

        SpriteBatch batch = rendererStack.batch;

        // Get brightness and local light
        Color localLightColor = new ChunkLight(terrain.getLightColor((int) x / Constants.GRID_SIZE, (int) y / Constants.GRID_SIZE, level())).toColor();
        Color brightnessColor = new Color(terrainRenderer.getAmbientColor());

        localLightColor.add(brightnessColor);

        localLightColor.r = Math.min(1.25f, localLightColor.r);
        localLightColor.g = Math.min(1.25f, localLightColor.g);
        localLightColor.b = Math.min(1.25f, localLightColor.b);

        localLightColor.r = 0.5f + localLightColor.r * 0.5f;
        localLightColor.g = 0.5f + localLightColor.g * 0.5f;
        localLightColor.b = 0.5f + localLightColor.b * 0.5f;


        int levelDiff = level() - player.level();
        
        float alpha = 0.45f;
        alpha = MathUtils.clamp(1f - levelDiff * 0.15f, 0.15f, 0.6f);

        float multiplier = 1f + levelDiff * 0.15f;
        multiplier = MathUtils.clamp(multiplier, 0.3f, 1.5f);

        brightnessColor.r *= multiplier;
        brightnessColor.g *= multiplier;
        brightnessColor.b *= multiplier;

        batch.setColor(brightnessColor.r, brightnessColor.g, brightnessColor.b, alpha);
        tileRenderer.draw(this.texture, x, y, this.flip, rendererStack);
        batch.setColor(1.0f, 1.0f, 1.0f, 1.0f);

    }

    private void teleportPlayer(Player player, Terrain terrain) {

        for(int attempt = 0; attempt < 100; attempt++) {

            int choosenX = RandomUtils.randomInt((int) player.x() - 100 * Constants.GRID_SIZE, (int) player.x() + 100 * Constants.GRID_SIZE);
            int choosenY = RandomUtils.randomInt((int) player.y() - 100 * Constants.GRID_SIZE, (int) player.y() + 100 * Constants.GRID_SIZE);
            choosenX -= choosenX % Constants.GRID_SIZE;
            choosenY -= choosenY % Constants.GRID_SIZE;

            TileStack choosenStack = terrain.getWorldTileStack(choosenX / Constants.GRID_SIZE, choosenY / Constants.GRID_SIZE);
            if(choosenStack == null) continue;

            if(choosenStack.height() >= Constants.MAX_WORLD_HEIGHT) continue;
            Tile choosenBelowTile = choosenStack.getTopTerrain();
            if(choosenBelowTile == null) continue;
        
            Tile choosenTile = choosenStack.get((byte) (choosenBelowTile.level() + 1));
            if(choosenTile != null && !choosenTile.type().isEmpty()) continue;

            player.setX(choosenX);
            player.setY(choosenY);
            player.setLevel((byte) (choosenBelowTile.level() + 1));

            this.player = null;

            return;

        }
    
    }

    @Override
    public void initTexture() {
        this.texture = new TinyIdentifier("tinyblox", IdentifierType.TEXTURE, "voidling");
    }

    @Override
    public void checkPlayer(Player player) {

        updateTarget(player);
        
        if(this.player != null) return;
        if(!EntityCollision.checkTileCollision(player, this)) return;

        this.player = player;
        player.damage(attackDamage);

    }

    @Override
    public String toString() {
        return "Voidling(" + this.currentID + ")[" + this.entityID + "] { " + "x: " + this.x + ", y: " + this.y  + ", level: " + this.level + ", chasing:" + Boolean.toString(this.chasing) + ", moving: " + Boolean.toString(this.moving) + " }";
    }

}
