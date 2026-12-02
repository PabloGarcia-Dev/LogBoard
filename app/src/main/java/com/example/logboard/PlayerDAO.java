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

    // DAO for PlayerWithWins entity
    @Query("SELECT Player.*, " + "COALESCE(SUM(RoundStat.won), 0) AS wins, " + "COUNT(Round.roundID) AS gamesPlayed " + "FROM Player " +
            "LEFT JOIN RoundStat ON RoundStat.playerID = Player.playerID " + "LEFT JOIN Round ON Round.roundID = RoundStat.roundID AND Round.completed = 1 " +
            "GROUP BY Player.playerID " + "ORDER BY wins DESC, Player.name")
    List<PlayerWithWins> getLeaderboard();

    // DAO for GameRecord entity
    @Query("SELECT Game.gameName AS gameName, " + "Game.iconName AS iconName, " + "SUM(RoundStat.won) AS wins, " + "COUNT(*) AS played " + "FROM RoundStat " +
            "JOIN Round ON Round.roundID = RoundStat.roundID AND Round.completed = 1 " + "JOIN Game ON Game.gameID = Round.gameID " +
            "WHERE RoundStat.playerID = :playerID " + "GROUP BY Game.gameID " + "ORDER BY wins DESC, Game.gameName")
    List<GameRecord> getGameRecords(int playerID);
}