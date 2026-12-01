package com.example.logboard;

import android.content.Context;
import android.content.Intent;

public class GameScreens{
    public static final String EXTRA_ROUND_ID = "roundID";

    public static Intent createIntent(Context context, String gameType, int roundID){
        Class<?> screenClass = null; // holds a reference to a class itself

        // Note for Zack: Each game's Activity gets added here as we build it
        if(gameType.equals(Game.TYPE_MTG)) screenClass = MtgGameActivity.class;

        if(gameType.equals(Game.TYPE_MINI_GOLF)) screenClass = MiniGolfGameActivity.class;

        if(gameType.equals(Game.TYPE_DOMINO)) screenClass = DominoGameActivity.class;

        if (gameType.equals(Game.TYPE_UNO)) screenClass = UnoGameActivity.class;

        if (gameType.equals(Game.TYPE_SCRABBLE)) screenClass = ScrabbleGameActivity.class;

        if(screenClass == null) return null;

        Intent intent = new Intent(context, screenClass);
        intent.putExtra(EXTRA_ROUND_ID, roundID);



        return intent;
    }
}
