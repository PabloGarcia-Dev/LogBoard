package com.example.logboard;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import java.util.ArrayList;
import java.util.List;

// Database class for Room
@Database(entities = {Game.class, Player.class, Round.class, RoundStat.class}, version = 1)
public abstract class LogBoardDatabase extends RoomDatabase{
    // Abstract methods for each DAO
    public abstract PlayerDAO playerDAO();
    public abstract GameDAO gameDAO();
    public abstract RoundDAO roundDAO();
    public abstract RoundStatDAO roundStatDAO();
    public abstract RoundWithRoundStatsDAO roundWithRoundStatsDAO();

    private static LogBoardDatabase instance;

    // Singleton pattern to ensure only one instance of the database is created
    public static synchronized LogBoardDatabase getInstance(Context context) {
        if(instance == null){
            instance = Room.databaseBuilder(context.getApplicationContext(), LogBoardDatabase.class, "LogBoardDatabase").allowMainThreadQueries().fallbackToDestructiveMigration(true).build();

            if(instance.gameDAO().countGames() == 0){
                instance.gameDAO().insertGames(createDefaultGames());
            }
        }
        return instance;
    }

    // Create default games for the database if they don't exist
    private static List<Game> createDefaultGames(){
        List<Game> games = new ArrayList<>();

        // Add default games
        games.add(new Game("Magic: The Gathering", Game.TYPE_MTG, "Commander format, up to 6 players",
                "Each player starts at 40 life. Tap + or − on your panel to change your life total. "
                        + "A player whose life reaches 0 is out. The last player standing wins.",
                "ic_mtg_logo")); // Replace with the actual resource name

        games.add(new Game("Mini Golf", Game.TYPE_MINI_GOLF, "18 holes, lowest strokes wins",
                "Record each player's strokes on every hole. After the final hole, "
                        + "the player with the fewest total strokes wins.",
                "ic_minigolf_logo")); // Replace with the actual resource name

        games.add(new Game("Dominoes", Game.TYPE_DOMINO, "Double-six set, first to 100",
                "Each player draws 7 tiles. Players match tile ends on the board. "
                        + "The first player to empty their hand wins the hand and scores the pips left "
                        + "in everyone else's hands. The first player to reach 100 points wins.",
                "ic_domino_logo")); // Replace with the actual resource name

        games.add(new Game("Uno", Game.TYPE_UNO, "Points per round, first to 500",
                "The first player to play all their cards wins the round and scores the card points "
                        + "left in the other players' hands. The first player to reach 500 points wins.",
                "ic_uno_logo")); // Replace with the actual resource name

        games.add(new Game("Scrabble", Game.TYPE_SCRABBLE, "Highest score wins",
                "Players take turns forming words on the board. Add each word's points to that player's "
                        + "score. When the tiles run out, the player with the highest score wins.",
                "ic_scrabble_logo")); // Replace with the actual resource name

        return games;
    }
}