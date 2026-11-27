package com.example.logboard;

import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

public interface GameStatDAO {
    @Insert
    void insertGameStat(GameStat gameStat);
    @Update
    void updateGameStat(GameStat gameStat);
    @Delete
    void deleteGameStat(GameStat gameStat);
    @Query("SELECT * FROM GameStat WHERE gameStatID = :gameStatID")
    Game getGameStat(int gameStatID);
    @Query("SELECT * FROM GameStat")
    List<GameStat> getAllGameStats();
}
