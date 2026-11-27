package com.example.logboard;

import androidx.room.Embedded;
import androidx.room.Relation;

import java.util.List;

public class GameWithRounds {

    @Embedded
    public Game game; // e.g.: Catan, with many rounds played

    @Relation(
            parentColumn = "gameID",
            entityColumn = "roundID"
    )
    public List<Round> gameRounds;

}
