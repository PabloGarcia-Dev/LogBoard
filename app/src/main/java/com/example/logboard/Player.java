package com.example.logboard;

import android.graphics.Color;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.util.List;

@Entity
public class Player{
    public static final int[] COLOR_PALETTE = {
            0xFFEF476F, 0xFF4CC9F0, 0xFFFFD166, 0xFF9B5DE5,
            0xFF06D6A0, 0xFFF78C6B, 0xFF3A86FF, 0xFF8AC926,
            0xFFFF9F1C, 0xFF2EC4B6, 0xFFF15BB5, 0xFF5E60CE
    };

    @PrimaryKey(autoGenerate = true)
    public int playerID;

    public String name;
    public int playerColor;

    public Player(String name, int playerColor){
        this.name = name;
        this.playerColor = playerColor;
    }

    // Special player hash so they can get a special color
    public static int pickUnusedColor(List<Integer> usedColors) {
        for (int color : COLOR_PALETTE) {
            if (!usedColors.contains(color)) {
                return color;
            }
        }
        for (int index = 0; ; index++) {
            float hue = (index * 137.508f) % 360f;
            int generatedColor = Color.HSVToColor(new float[]{hue, 0.65f, 0.95f});
            if (!usedColors.contains(generatedColor)) {
                return generatedColor;
            }
        }
    }
}
