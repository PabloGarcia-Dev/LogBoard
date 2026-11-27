package com.example.logboard;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity
public class Player {
    @PrimaryKey(autoGenerate = true)
    private int playerID;
    private String name;
    private int playerColor;
    private int totalWins;

    // Empty constructor
    public Player(){};

    public Player(String name) // in case we don't want to pass in totalWins = 0 when creating a new Player
    {
        this.name = name;
        playerColor = colorHash(playerID);
        totalWins = 0;
    }
    public Player(String name, int totalWins)
    {
        this.name = name;
        playerColor = colorHash(playerID);
        this.totalWins = totalWins;
    }

    // Custom colorHash function to write
    public static int colorHash(int playerID)
    {
        return playerID;
    }

    public int getTotalWins() {
        return totalWins;
    }

    public void setTotalWins(int totalWins) {
        this.totalWins = totalWins;
    }

    public int getPlayerColor() {
        return playerColor;
    }

    public void setPlayerColor(int playerColor) {
        this.playerColor = playerColor;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setPlayerID(int playerID) {
        this.playerID = playerID;
    }

    public int getPlayerID()
    {
        return playerID;
    }
}
