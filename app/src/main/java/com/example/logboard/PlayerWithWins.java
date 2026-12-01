package com.example.logboard;

import androidx.room.Embedded;

public class PlayerWithWins{
    // @Embedded Player takes the Player columns, and wins and gamesPlayed take the two calculated columns from the query below.
    @Embedded
    public Player player;

    public int wins;
    public int gamesPlayed;
}
