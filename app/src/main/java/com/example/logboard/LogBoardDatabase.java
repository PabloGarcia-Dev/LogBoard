package com.example.logboard;

import androidx.room.Database;
import androidx.room.RoomDatabase;

@Database(entities = {Player.class, Game.class, GameStat.class, Instructions.class, Round.class, RoundStat.class}, version = 1)
public abstract class LogBoardDatabase extends RoomDatabase {

    public abstract PlayerDAO playerDAO();

    public abstract GameDAO gameDAO();

    public abstract GameStatDAO gameStatDAO();

    public abstract GameWithRoundsDAO gameWithRoundsDAO();

    public abstract PlayerWithGameStatsDAO playerWithGameStatsDAO();

    public abstract PlayerWithRoundStatsDAO playerWithRoundStatsDAO();

    public abstract RoundDAO roundDAO();

    public abstract RoundStatDAO roundStatDAO();

    public abstract RoundWithRoundStatsDAO roundWithRoundStatsDAO();


}
