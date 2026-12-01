package com.example.logboard;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

// RoundStat entity for storing game stats for each round
@Entity(foreignKeys = {@ForeignKey(entity = Round.class, parentColumns = "roundID", childColumns = "roundID", onDelete = ForeignKey.CASCADE), @ForeignKey(entity = Player.class, parentColumns = "playerID", childColumns = "playerID", onDelete = ForeignKey.CASCADE)}, indices = {@Index("roundID"), @Index("playerID")})
public class RoundStat{
    // constants for game types
    @PrimaryKey(autoGenerate = true)
    public int roundStatID;
    public int roundID;
    public int playerID;
    public int seat;          // panel/column position on the game screen
    public int score;         // points for Domino, Uno and Scrabble or total strokes for Mini Golf
    public int health;        // MTG life total
    public String details;    // game-specific extras like Mini Golf strokes per hole
    public boolean won;

    // constructors for RoundStat
    public RoundStat(int roundID, int playerID, int seat, int score, int health){
        this.roundID = roundID;
        this.playerID = playerID;
        this.seat = seat;
        this.score = score;
        this.health = health;
    }
}