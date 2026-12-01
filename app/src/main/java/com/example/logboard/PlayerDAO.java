package com.example.logboard;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import java.util.List;

// DAO for Player entity
@Dao
public interface PlayerDAO{
    @Insert
    long insertPlayer(Player player);

    @Delete
    void deletePlayer(Player player);

    @Query("SELECT * FROM Player WHERE playerID = :playerID")
    Player getPlayer(int playerID);

    @Query("SELECT * FROM Player ORDER BY name")
    List<Player> getAllPlayers();

    @Query("SELECT COUNT(*) FROM Player WHERE name = :name COLLATE NOCASE")
    int countPlayersNamed(String name); // Count players with the same name (case-insensitive)

    @Query("SELECT playerColor FROM Player")
    List<Integer> getAllPlayerColors();
}