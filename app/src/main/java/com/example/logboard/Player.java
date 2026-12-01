package com.example.logboard;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity
public class Player{
    public static final int[] COLOR_PALETTE = {
            0xFFEF476F, 0xFF4CC9F0, 0xFFFFD166, 0xFF9B5DE5, 0xFF06D6A0, 0xFFF78C6B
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
    public static int colorForName(String name){
        return COLOR_PALETTE[Math.abs(name.hashCode()) % COLOR_PALETTE.length];
    }
}
