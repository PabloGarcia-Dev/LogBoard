package com.example.logboard;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity
public class Game{
    // constants for game types
    public static final String TYPE_MTG = "MTG";
    public static final String TYPE_MINI_GOLF = "MINI_GOLF";
    public static final String TYPE_DOMINO = "DOMINO";
    public static final String TYPE_UNO = "UNO";
    public static final String TYPE_SCRABBLE = "SCRABBLE";

    @PrimaryKey(autoGenerate = true)
    public int gameID;

    public String gameName;
    public String gameType;          // one of the TYPE_ constants: decides which screen opens
    public String gameDescription;
    public String fullInstructions;
    public String iconName;          // drawable name, e.g. "ic_mtg_logo"
    public boolean favorite;

    // constructors
    public Game(String gameName, String gameType, String gameDescription, String fullInstructions, String iconName){
        this.gameName = gameName;
        this.gameType = gameType;
        this.gameDescription = gameDescription;
        this.fullInstructions = fullInstructions;
        this.iconName = iconName;
    }

    // Player Limits per game
    public int getMinPlayers(){
        if(gameType.equals(TYPE_MINI_GOLF)) return 1;
        return 2;
    }

    public int getMaxPlayers(){
        if(gameType.equals(TYPE_DOMINO) || gameType.equals(TYPE_SCRABBLE)) return 4;
        return 6;
    }
}
