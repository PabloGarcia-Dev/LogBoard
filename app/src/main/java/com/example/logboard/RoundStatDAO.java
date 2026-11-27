package com.example.logboard;

import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

public interface RoundStatDAO {
    @Insert
    void insertRoundStat(RoundStat roundStat);
    @Update
    void updateRoundStat(RoundStat roundStat);
    @Delete
    void deleteRoundStat(RoundStat roundStat);
    @Query("SELECT * FROM RoundStat WHERE roundStatID = :roundStatID")
    Game getRoundStat(int roundStatID);
    @Query("SELECT * FROM RoundStat")
    List<RoundStat> getAllRoundStats();
}
