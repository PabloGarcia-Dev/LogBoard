package com.example.logboard;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity
public class GameStat {

    @PrimaryKey(autoGenerate = true)
    int gameStatID;

    int gameID;
    int playerID;

    int wins;
    int points;
    int timesPlayed;
    int avgHealth;

    public GameStat(){}

    public GameStat(int gameID, int playerID, int wins, int points, int timesPlayed, int avgHealth)
    {
        this.gameID = gameID;
        this.playerID = playerID;
        this.wins = wins;
        this.points = points;
        this.timesPlayed = timesPlayed;
        this.avgHealth = avgHealth;
    }



}
