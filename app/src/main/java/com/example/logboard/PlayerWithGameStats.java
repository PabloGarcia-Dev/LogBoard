package com.example.logboard;

import androidx.room.Embedded;
import androidx.room.Relation;

import java.util.List;

public class PlayerWithGameStats {

    @Embedded
    public Player player;

    @Relation(
            parentColumn = "playerID",
            entityColumn = "gameStatID"
    )
    public List<GameStat> playerGameStats;
}
