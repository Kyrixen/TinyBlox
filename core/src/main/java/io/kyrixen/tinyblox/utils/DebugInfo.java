package io.kyrixen.tinyblox.utils;

import com.badlogic.gdx.Gdx;

import io.kyrixen.tinyblox.Constants;
import io.kyrixen.tinyblox.entities.mob.Player;
import io.kyrixen.tinyblox.graphics.RendererStack;
import io.kyrixen.tinyblox.world.TimeCycle;
import io.kyrixen.tinyblox.world.TimeCycle.DayTime;

@Experimental(since = "dev-3", reason = "New feature")
public class DebugInfo {
    
    private static float playerX = 0f;
    private static float playerY = 0f;
    private static byte playerLevel = 0;
    private static float playerHealth = 0f;
    private static float playerStamina = 0f;

    private static float time = 0f;
    private static DayTime dayTime = DayTime.DAWN;

    private static long lastSave = 0;

    private static final float baseScale = 0.5f;
    private static float scale = 0.5f;

    private static final float baseOffset = 25f;
    private static float offsetX = 25f;
    private static float offsetY = 25f;


    // Constructor (we dont need it)
    private DebugInfo() {}


    // Update methods //

    public static void updatePlayer(Player player) {

        if(!Constants.DEBUG) return;
        
        playerX = player.x();
        playerY = player.y();
        playerLevel = player.level();

        playerHealth = player.getHealth();
        playerStamina = player.getStamina();

    }

    public static void updateTime(TimeCycle timeCycle) {

        if(!Constants.DEBUG) return;

        time = timeCycle.getTime();
        dayTime = timeCycle.getDayTime();

    }

    public static void updateLastSave(long lastAutoSave) {
        if(!Constants.DEBUG) return;
        lastSave = lastAutoSave;
    }

    public static void resize(int width, int height) {

        float uiScale = Math.min(width / 800f, height / 600f);

        offsetX = baseOffset * uiScale;
        offsetY = baseOffset * uiScale;
        scale = baseScale * uiScale;

    }

    
    // Getters //

    public static String getDebugInfo() {
        return ("X: " + playerX + " Y: " + playerY + " Level: " + playerLevel + "\nHealth: " + playerHealth + " Stamina: " + playerStamina + "\nTime: " + String.format("%.4f", time) + "(" + dayTime.name().toUpperCase() + ")" + " Save: " + lastSave + " ms").toUpperCase();
    }

    public static void printDebugInfo(RendererStack rendererStack) {

        if(!Constants.DEBUG) return;
        
        rendererStack.font.getData().setScale(scale);
        rendererStack.font.setColor(0f, 1f, 0f, 1f);

        rendererStack.font.draw(rendererStack.batch, getDebugInfo(), offsetX, Gdx.graphics.getHeight() - offsetY);
        
        rendererStack.font.setColor(1f, 1f, 1f, 1f);
        rendererStack.font.getData().setScale(1f);

    }

}
