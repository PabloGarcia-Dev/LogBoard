package com.example.logboard;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity
public class RoundStat {

    @PrimaryKey(autoGenerate = true)
    int roundStatID;

    int roundID; // FK, identifying which round these stats correlate to
    int playerID; // FK, identifying whose stats these are for the given round

    // And any other stats we can think of to store/record for a round!!! :D
    int score;
    int health;
    boolean won;

    // Empty Constructor
    public RoundStat(){}

    public RoundStat(int roundID, int playerID, int score, int health, boolean won)
    {
        this.roundID = roundID;
        this.playerID = playerID;
        this.score = score;
        this.health = health;
        this.won = won; // i doubt we will start off winning the round, but maybe
        // the data for the round was entered post-completion
    }

    // Getters/Setters
    public int getHealth() {
        return health;
    }

    public void setHealth(int health) {
        this.health = health;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public boolean isWon() {
        return won;
    }

    public void setWon(boolean won) {
        this.won = won;
    }
}
