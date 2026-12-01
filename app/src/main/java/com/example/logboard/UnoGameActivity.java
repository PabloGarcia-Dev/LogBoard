package com.example.logboard;

public class UnoGameActivity extends DominoGameActivity {

    @Override
    protected String getGameTitle(){
        return "Uno";
    }

    @Override
    protected int getTargetScore(){
        return 500;
    }

    @Override
    protected int getMaxPointsPerHand(){
        return 999;
    }

    @Override
    protected String getPointsHint(){
        return "Card points left in the other players' hands";
    }
}