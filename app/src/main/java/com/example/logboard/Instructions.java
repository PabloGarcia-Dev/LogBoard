package com.example.logboard;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity
public class Instructions {

    @PrimaryKey(autoGenerate = true)
    private int instructionsID;

    private int gameID;
    private String fullInstructions;
    private String[] turnByTurn;

    public Instructions(){}

    public Instructions(int gameID) // simpler constructor, in case we don't have all instructions
    {
        this.gameID = gameID;
    }
    public Instructions(int gameID, String fullInstructions, String[] turnByTurn)
    {
        this.gameID = gameID;
        this.fullInstructions = fullInstructions;
        this.turnByTurn = turnByTurn;
    }

    // Getters and Setters
    public String getFullInstructions() {
        return fullInstructions;
    }

    public void setFullInstructions(String fullInstructions) {
        this.fullInstructions = fullInstructions;
    }

    public String[] getTurnByTurn() {
        return turnByTurn;
    }

    public void setTurnByTurn(String[] turnByTurn) {
        this.turnByTurn = turnByTurn;
    }

    public int getGameID() {
        return gameID;
    }

    public void setGameID(int gameID) {
        this.gameID = gameID;
    }

    public int getInstructionsID() {
        return instructionsID;
    }

    public void setInstructionsID(int instructionsID) {
        this.instructionsID = instructionsID;
    }
}
