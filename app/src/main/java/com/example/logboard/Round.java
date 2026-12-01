package com.example.logboard;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

// Game entity class for Room database
@Entity(foreignKeys = @ForeignKey(entity = Game.class, parentColumns = "gameID", childColumns = "gameID", onDelete = ForeignKey.CASCADE), indices = @Index("gameID"))
public class Round{
    @PrimaryKey(autoGenerate = true)
    public int roundID;

    public int gameID;
    public String roundName;     // from the "Enter Game Name" popup
    public long dateStarted;     // milliseconds since 1970 (epoch) time stamp
    public boolean completed;

    public Round(int gameID, String roundName, long dateStarted, boolean completed){
        this.gameID = gameID;
        this.roundName = roundName;
        this.dateStarted = dateStarted;
        this.completed = completed;
    }
}