package com.example.logboard;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import java.util.List;

// DAO for Round entity
@Dao
public interface RoundDAO{
    @Insert
    long insertRound(Round round);

    @Update
    void updateRound(Round round);

    @Delete
    void deleteRound(Round round);

    @Query("SELECT * FROM Round WHERE roundID = :roundID")
    Round getRound(int roundID);

    @Query("SELECT * FROM Round WHERE completed = 0 ORDER BY dateStarted DESC")
    List<Round> getUnfinishedRounds();

    // DAO for RoundStat entity
    @Query("DELETE FROM Round WHERE completed = 0 AND roundID IN " +
            "(SELECT roundID FROM RoundStat WHERE playerID = :playerID)")
    void deleteUnfinishedRoundsWithPlayer(int playerID);
}