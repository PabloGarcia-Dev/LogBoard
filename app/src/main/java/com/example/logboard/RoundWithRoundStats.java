package com.example.logboard;

import androidx.room.Embedded;
import androidx.room.Relation;

import java.util.List;

public class RoundWithRoundStats{

    @Embedded
    public Round round;

    @Relation(
            parentColumn = "roundID",   // column in Round
            entityColumn = "roundID"    // FK column in RoundStat
    )
    public List<RoundStat> roundStats;

}