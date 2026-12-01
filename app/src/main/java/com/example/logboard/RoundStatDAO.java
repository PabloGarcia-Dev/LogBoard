package com.example.logboard;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Update;
import java.util.List;

// DAO for RoundStat entity
@Dao
public interface RoundStatDAO {
    @Insert
    void insertRoundStats(List<RoundStat> roundStats); // Insert a list of round stats

    @Update
    void updateRoundStats(List<RoundStat> roundStats); // Update a list of round stats
}