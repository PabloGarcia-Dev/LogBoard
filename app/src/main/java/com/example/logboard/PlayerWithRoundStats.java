package com.example.logboard;

import androidx.room.Embedded;
import androidx.room.Relation;

import java.util.List;

public class PlayerWithRoundStats {

    @Embedded
    public Player player;

    @Relation(
            parentColumn = "playerID",
            entityColumn = "roundStatID"
    )
    public List<RoundStat> playerRoundStats;
}
