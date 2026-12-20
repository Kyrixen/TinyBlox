package io.kyrixen.tinyblox.world;

import com.badlogic.gdx.graphics.Color;

import io.kyrixen.tinyblox.Constants;
import io.kyrixen.tinyblox.entities.Entity;
import io.kyrixen.tinyblox.entities.mob.Player;
import io.kyrixen.tinyblox.graphics.RendererStack;
import io.kyrixen.tinyblox.world.chunk.Chunk;
import io.kyrixen.tinyblox.world.chunk.ChunkRenderer;
import io.kyrixen.tinyblox.world.chunk.tile.Tile;
import io.kyrixen.tinyblox.world.chunk.tile.TileRenderer;
import io.kyrixen.tinyblox.world.chunk.tile.TileStack;

public class TerrainRenderer {
    
    // Renderers //
    
    private final ChunkRenderer chunkRenderer;
    private final TileRenderer tileRenderer;


    // Constructs terrain renderer
    public TerrainRenderer(TileRenderer  tileRenderer) {
        this.chunkRenderer = new ChunkRenderer(tileRenderer);
        this.tileRenderer = tileRenderer;
    }

    
    // Renders ambient light
    public void updateAmbient(TimeCycle timeCycle) {
        chunkRenderer.setAmbient(timeCycle.getBrightnessColor());
    }

    // Checks if chunks are in visible range
    public void checkRendered(Terrain terrain, Camera camera) {
        
        for(Chunk c : terrain.getChunks().values()) {
            c.checkIfOnScreen(camera);
        }

    }

    
    // Render chunks entities
    public void renderEntities(Terrain terrain, Player player, RendererStack rendererStack) {

        for(Chunk c : terrain.getChunks().values()) {
            if(!c.isVisible()) continue;
            Entity.renderAll(terrain, this, player, this.tileRenderer, c.getEntities(), rendererStack);
        }

    }

    // Render lower visible chunks
    public void renderLower(Terrain terrain, Player player, RendererStack rendererStack) {
        
        for(Chunk c : terrain.getChunks().values()) {
            chunkRenderer.renderLower(c, player, rendererStack);
        }

    }

    // Render above visible chunks
    public void renderAbove(Terrain terrain, Player player, RendererStack rendererStack) {
        
        boolean tileAbovePlayer = false;

        TileStack playerTileStack = terrain.getWorldTileStack((int) player.x() / Constants.GRID_SIZE, (int) player.y() / Constants.GRID_SIZE);
        if(playerTileStack != null) {
        
            for(byte level = 0; level < playerTileStack.stackSize(); level++) {

                Tile current = playerTileStack.get(level);
                if(current == null || current.type().isEmpty()) continue;

                if(player.level() < current.level()) tileAbovePlayer = true;

            }
       
        }


        for(Chunk c : terrain.getChunks().values()) {
            chunkRenderer.renderAbove(c, player, tileAbovePlayer, rendererStack);
        }

    }


    // Render overlay for visible chunks
    public void renderDepthOverlay(Terrain terrain, Player player, TimeCycle timeCycle, RendererStack rendererStack) {
        
        for(Chunk c : terrain.getChunks().values()) {
            chunkRenderer.renderDepthOverlay(c, player, timeCycle, rendererStack);
        }
    
    }

    // Draw edges on different heights
    public void drawHeightEdges(Terrain terrain, Player player, RendererStack rendererStack) {  

        for(Chunk c : terrain.getChunks().values()) {

            chunkRenderer.drawHeightEdges(c, terrain, rendererStack);
            chunkRenderer.drawCurrentHeightEdges(c, player, terrain, rendererStack);

        }

    }


    // Get chunk renderer
    public Color getAmbientColor() { return this.chunkRenderer.getAmbient(); }
    

}
