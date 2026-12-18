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


    // Getters //

    public static String getDebugInfo() {
        return ("X: " + playerX + " Y: " + playerY + " Level: " + playerLevel + "\nHealth: " + playerHealth + " Stamina: " + playerStamina + "\nTime: " + String.format("%.4f", time) + "(" + dayTime.name().toUpperCase() + ")" + " Save: " + lastSave + " ms").toUpperCase();
    }

    public static void printDebugInfo(RendererStack rendererStack) {

        if(!Constants.DEBUG) return;
        
        rendererStack.font.getData().setScale(0.5f);
        rendererStack.font.setColor(0f, 1f, 0f, 1f);

        rendererStack.font.draw(rendererStack.batch, getDebugInfo(), 25, Gdx.graphics.getHeight() - 25f);
        
        rendererStack.font.setColor(1f, 1f, 1f, 1f);
        rendererStack.font.getData().setScale(1f);

    }

}
