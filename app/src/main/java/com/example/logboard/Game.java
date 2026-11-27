package com.example.logboard;

import androidx.room.Embedded;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity
public class Game {
    @PrimaryKey(autoGenerate = true)
    private int gameID;
    private String gameName;
    private String gameDescription;

    @Embedded(prefix = "gameStat_")
    private GameStat gameStat;

    @Embedded(prefix = "instructions_")
    private Instructions instructions;

    public Game(){} // apparently room likes having an empty constructor??? Not sure...

    // Constructor
    public Game(String gameName, String gameDescription, GameStat gameStat, Instructions instructions)
    {
        this.gameName = gameName;
        this.gameDescription = gameDescription;
        this.gameStat = gameStat;
        this.instructions = instructions;
    }

    // Getters & Setters
    public int getGameID() {
        return gameID;
    }

    public void setGameID(int gameID) {
        this.gameID = gameID;
    }

    public String getGameName() {
        return gameName;
    }

    public void setGameName(String gameName) {
        this.gameName = gameName;
    }

    public String getGameDescription() {
        return gameDescription;
    }

    public void setGameDescription(String gameDescription) {
        this.gameDescription = gameDescription;
    }

    public GameStat getGameStat() {
        return gameStat;
    }

    public void setGameStat(GameStat gameStat) {
        this.gameStat = gameStat;
    }

    public Instructions getInstructions() {
        return instructions;
    }

    public void setInstructions(Instructions instructions) {
        this.instructions = instructions;
    }
}
