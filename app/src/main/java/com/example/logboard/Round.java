package com.example.logboard;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.time.LocalDate;


@Entity
// Represents a specific "Round" being played of a certain Board Game;
// for example, a "Round" of Catan which we started on Wednesday.
// Stores the date started and roundID and gameID.
// PlayerInRound will represent each player in the round, and RoundStat will
// represent the stats of each player playing in the round.
public class Round {

    @PrimaryKey(autoGenerate = true)
    int roundID;

    int gameID; // which game this round corresponds to (e.g. a Round of CATAN/MTG)
    LocalDate date; // the date created, idk why seems helpful though
    boolean completed; // whether or not the round is still in-progress!

    // Empty constructor
    public Round(){}

    public Round(int gameID, LocalDate date, boolean completed)
    {
        this.gameID = gameID;
        this.date = date;
        this.completed = completed;
    }

}



