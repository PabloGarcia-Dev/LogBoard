package com.example.logboard;

import android.app.AlertDialog;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class MtgGameActivity extends AppCompatActivity {
    private LogBoardDatabase database;
    private List<RoundStat> roundStats;
    private Round round;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.games_mtg);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        database = LogBoardDatabase.getInstance(this);

        // Get the round ID from the intent
        int roundID = getIntent().getIntExtra(GameScreens.EXTRA_ROUND_ID, -1);
        RoundWithRoundStats roundWithStats = database.roundWithRoundStatsDAO().getRoundWithStats(roundID);
        if(roundWithStats == null){
            finish();
            return;
        }

        // Set up the round and round stats
        round = roundWithStats.round;

        roundStats = roundWithStats.roundStats;
        roundStats.sort(Comparator.comparingInt(roundStat -> roundStat.seat));

        buildGrid();
        checkForWinner();

        // Set up the pause button
        findViewById(R.id.btnPause).setOnClickListener(clickedView -> PauseMenu.show(this, round));

        // Set up the back button
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true){
            @Override
            public void handleOnBackPressed(){ // Back button pressed
                PauseMenu.show(MtgGameActivity.this, round);
            }
        });
    }

    // Build the grid of panels
    private void buildGrid() {
        boolean isLandscape = getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE;

        LinearLayout llGrid = findViewById(R.id.llGrid);
        llGrid.setOrientation(isLandscape ? LinearLayout.HORIZONTAL : LinearLayout.VERTICAL);

        int playerCount = roundStats.size();
        int groupCount = (playerCount + 1) / 2;
        int gutter = dpToPixels(3);

        for(int groupIndex = 0; groupIndex < groupCount; groupIndex++){
            // Portrait: each group is a row. Landscape: each group is a column.
            LinearLayout group = new LinearLayout(this);
            group.setOrientation(isLandscape ? LinearLayout.VERTICAL : LinearLayout.HORIZONTAL);

            llGrid.addView(group, isLandscape ? new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f) : new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

            for(int position = 0; position < 2; position++){
                int seat = groupIndex * 2 + position;
                if(seat >= playerCount){
                    break;
                }
                boolean isAlone = playerCount % 2 == 1 && seat == playerCount - 1;

                boolean useWidePanel;
                float panelRotation;
                if(isAlone){
                    useWidePanel = !isLandscape;             // portrait: bottom edge. landscape: right edge
                    panelRotation = isLandscape ? 180 : 0;
                }
                else if(isLandscape){
                    useWidePanel = true;
                    panelRotation = position == 0 ? 180 : 0; // top player flipped, bottom upright
                }
                else{
                    useWidePanel = false;
                    panelRotation = position == 0 ? 0 : 180; // left player as-is, right flipped
                }

                int panelLayout = useWidePanel ? R.layout.item_mtg_panel_wide : R.layout.item_mtg_panel;
                View panel = getLayoutInflater().inflate(panelLayout, group, false);

                // Set up the panel's layout
                LinearLayout.LayoutParams panelParams = isLandscape ? new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f) : new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f);

                panelParams.setMargins(gutter, gutter, gutter, gutter);

                setupPanel(panel, roundStats.get(seat), panelRotation);
                group.addView(panel, panelParams);
            }
        }
    }

    // Set up a panel for a player
    private int dpToPixels(int dp){
        return (int) (dp * getResources().getDisplayMetrics().density);
    }

    private void setupPanel(View panel, RoundStat roundStat, float panelRotation){
        Player player = database.playerDAO().getPlayer(roundStat.playerID);
        panel.setBackgroundColor(player.playerColor);
        panel.setRotation(panelRotation);

        // Set the panel's life
        TextView tvLife = panel.findViewById(R.id.tvLife);
        TextView tvPlayerName = panel.findViewById(R.id.tvPlayerName);
        tvPlayerName.setText(player.name);
        refreshPanel(panel, tvLife, roundStat);

        View btnIncrease = panel.findViewById(R.id.btnIncrease);
        View btnDecrease = panel.findViewById(R.id.btnDecrease);

        btnIncrease.setOnClickListener(clickedView -> changeLife(panel, tvLife, roundStat, 1));
        btnDecrease.setOnClickListener(clickedView -> changeLife(panel, tvLife, roundStat, -1));

        // Long press to increase/decrease by 5
        btnIncrease.setOnLongClickListener(clickedView -> {
            changeLife(panel, tvLife, roundStat, 5);
            return true;
        });
        btnDecrease.setOnLongClickListener(clickedView -> {
            changeLife(panel, tvLife, roundStat, -5);
            return true;
        });
    }

    // Change the life of a player
    private void changeLife(View panel, TextView tvLife, RoundStat roundStat, int amount){
        roundStat.health = Math.max(0, Math.min(999, roundStat.health + amount));
        refreshPanel(panel, tvLife, roundStat);
        database.roundStatDAO().updateRoundStats(Collections.singletonList(roundStat));

        checkForWinner();
    }

    // Refresh the panel's life
    private void refreshPanel(View panel, TextView tvLife, RoundStat roundStat){
        tvLife.setText(String.valueOf(roundStat.health));
        panel.setAlpha(roundStat.health == 0 ? 0.35f : 1f);
    }

    // Check if there is a winner
    private void checkForWinner(){
        RoundStat lastStanding = null;
        int playersAlive = 0;
        for(RoundStat roundStat : roundStats){
            if(roundStat.health > 0){
                playersAlive++;
                lastStanding = roundStat;
            }
        }

        if(playersAlive == 1 && roundStats.size() > 1) showWinnerDialog(lastStanding);
    }

    // Show the winner dialog
    private void showWinnerDialog(RoundStat winnerStat){
        Player winner = database.playerDAO().getPlayer(winnerStat.playerID);

        new AlertDialog.Builder(this)
                .setTitle(winner.name + " wins!")
                .setMessage("Every other player is at 0 life. Save this result?")
                .setPositiveButton("Finish Game", (dialog, which) -> finishGame(winnerStat))
                .setNegativeButton("Keep Playing", null)
                .setCancelable(false)
                .show();
    }

    // Finish the game
    private void finishGame(RoundStat winnerStat){
        for(RoundStat roundStat : roundStats){
            roundStat.won = (roundStat == winnerStat);
        }
        database.roundStatDAO().updateRoundStats(roundStats);

        round.completed = true;
        database.roundDAO().updateRound(round);

        Toast.makeText(this, "Result saved", Toast.LENGTH_SHORT).show();
        finish();
    }
}