package com.example.logboard;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import java.util.List;

// DAO for Game entity
@Dao
public interface GameDAO{
    @Insert
    void insertGames(List<Game> games);

    @Update
    void updateGame(Game game); // Update method for Game entity

    @Query("SELECT * FROM Game WHERE gameID = :gameID")
    Game getGame(int gameID);

    @Query("SELECT * FROM Game ORDER BY gameName")
    List<Game> getAllGames();

    @Query("SELECT * FROM Game WHERE favorite = 1 ORDER BY gameName")
    List<Game> getFavoriteGames();

    @Query("SELECT COUNT(*) FROM Game")
    int countGames();
}