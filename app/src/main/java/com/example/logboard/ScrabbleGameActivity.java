package com.example.logboard;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ScrabbleGameActivity extends AppCompatActivity {
    private LogBoardDatabase database;
    private Round round;
    private List<RoundStat> roundStats;
    private final List<Player> players = new ArrayList<>();
    private final List<List<Integer>> turnScores = new ArrayList<>();

    private ScorePlayerAdapter adapter;
    private TextView tvTurnInfo, btnAddScore;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.games_scrabble);
        View rootView = findViewById(R.id.main);

        int originalLeft = rootView.getPaddingLeft();
        int originalTop = rootView.getPaddingTop();
        int originalRight = rootView.getPaddingRight();
        int originalBottom = rootView.getPaddingBottom();

        ViewCompat.setOnApplyWindowInsetsListener(rootView, (view, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            view.setPadding(originalLeft + systemBars.left, originalTop + systemBars.top, originalRight + systemBars.right, originalBottom + systemBars.bottom);

            return insets;
        });

        database = LogBoardDatabase.getInstance(this);
        int roundID = getIntent().getIntExtra(GameScreens.EXTRA_ROUND_ID, -1);

        RoundWithRoundStats roundWithStats = database.roundWithRoundStatsDAO().getRoundWithStats(roundID);

        if(roundWithStats == null) {
            finish();
            return;
        }

        // Set up the round and round stats
        round = roundWithStats.round;
        roundStats = roundWithStats.roundStats;
        roundStats.sort(Comparator.comparingInt(roundStat -> roundStat.seat));

        for(RoundStat roundStat : roundStats){
            players.add(database.playerDAO().getPlayer(roundStat.playerID));
            turnScores.add(parseScores(roundStat.details));
        }

        tvTurnInfo = findViewById(R.id.tvTurnInfo);
        btnAddScore = findViewById(R.id.btnAddScore);

        // Set up the recycler view
        RecyclerView rvPlayers = findViewById(R.id.rvPlayers);
        rvPlayers.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ScorePlayerAdapter(players, roundStats, 0, playerIndex -> { });
        rvPlayers.setAdapter(adapter);

        // Set up the buttons and listeners
        btnAddScore.setOnClickListener(clickedView -> showScoreDialog());
        findViewById(R.id.btnUndoTurn).setOnClickListener(clickedView -> undoTurn());
        findViewById(R.id.btnEndGame).setOnClickListener(clickedView -> confirmEndGame());
        findViewById(R.id.btnPause).setOnClickListener(clickedView -> PauseMenu.show(this, round));
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                PauseMenu.show(ScrabbleGameActivity.this, round); // Pass the round object to the PauseMenu
            }
        });

        refreshTurnDisplay();
    }

    // Helper method to parse the scores string into a list of integers
    private int totalTurns(){
        int total = 0;

        for(List<Integer> playerTurns : turnScores) {
            total += playerTurns.size();
        }
        return total;
    }

    // Helper method to get the index of the current player
    private int currentPlayerIndex(){
        return totalTurns() % players.size();
    }

    // Helper method to refresh the turn display
    private void refreshTurnDisplay(){
        int currentIndex = currentPlayerIndex();
        String currentName = players.get(currentIndex).name;

        tvTurnInfo.setText("Turn " + (totalTurns() + 1) + " · " + currentName + "'s turn");
        btnAddScore.setText("Add Score for " + currentName);
        adapter.setHighlightedIndex(currentIndex);
    }

    // Helper method to show the score dialog
    private void showScoreDialog() {
        int currentIndex = currentPlayerIndex();
        View dialogView = LayoutInflater.from(this).inflate(R.layout.games_dialog_points, null);
        TextView tvPointsHint = dialogView.findViewById(R.id.tvPointsHint);
        EditText etPoints = dialogView.findViewById(R.id.etPoints);
        tvPointsHint.setText("Word score (enter 0 to pass)");

        // Show the dialog with the EditText
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(players.get(currentIndex).name + "'s turn")
                .setView(dialogView)
                .setPositiveButton("Add", null)
                .setNegativeButton("Cancel", null)
                .create();

        // Set up the positive button listener
        dialog.setOnShowListener(shownDialog ->
                dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(clickedView -> {
                    String pointsText = etPoints.getText().toString().trim();

                    if(pointsText.isEmpty()){
                        etPoints.setError("Enter a score (0 to pass)");
                        return;
                    }

                    // Add the score to the current player's turn scores
                    int points = Integer.parseInt(pointsText);
                    turnScores.get(currentIndex).add(points);
                    saveAllStats();

                    // Update the turn display
                    String message = points == 0 ? players.get(currentIndex).name + " passed" : "+" + points + " for " + players.get(currentIndex).name;
                    Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                }));

        dialog.show();
    }

    // Helper method to save all stats and undo turn
    private void undoTurn() {
        int turnCount = totalTurns();

        // If there are no turns to undo, show a toast message
        if(turnCount == 0){
            Toast.makeText(this, "No turns to undo", Toast.LENGTH_SHORT).show();
            return;
        }

        int lastPlayerIndex = (turnCount - 1) % players.size();
        List<Integer> lastPlayerTurns = turnScores.get(lastPlayerIndex);
        lastPlayerTurns.remove(lastPlayerTurns.size() - 1);

        saveAllStats();

        Toast.makeText(this, "Undid " + players.get(lastPlayerIndex).name + "'s turn",
                Toast.LENGTH_SHORT).show();
    }

    // Helper method to end the game
    private void confirmEndGame(){
        if (totalTurns() == 0) {
            Toast.makeText(this, "Play at least one turn first", Toast.LENGTH_SHORT).show();
            return;
        }

        List<Integer> playerOrder = new ArrayList<>();

        for(int playerIndex = 0; playerIndex < players.size(); playerIndex++){
            playerOrder.add(playerIndex);
        }

        playerOrder.sort((firstIndex, secondIndex) -> roundStats.get(secondIndex).score - roundStats.get(firstIndex).score);

        // Calculate the top score and the names of the winners
        int topScore = roundStats.get(playerOrder.get(0)).score;
        StringBuilder results = new StringBuilder();
        List<String> winnerNames = new ArrayList<>();

        for(int playerIndex : playerOrder){
            int score = roundStats.get(playerIndex).score;
            results.append(players.get(playerIndex).name).append(" — ").append(score).append(" points\n");

            // Check if the player has the top score
            if(score == topScore) winnerNames.add(players.get(playerIndex).name);
        }

        // Show the dialog with the results
        String title = winnerNames.size() == 1 ? winnerNames.get(0) + " wins!" : "Tie: " + String.join(" & ", winnerNames);

        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(results.toString().trim())
                .setPositiveButton("Finish Game", (dialog, which) -> finishGame(topScore))
                .setNegativeButton("Keep Playing", null)
                .show();
    }

    // Helper method to finish game
    private void finishGame(int topScore){
        for(RoundStat roundStat : roundStats){
            roundStat.won = roundStat.score == topScore;
        }

        database.roundStatDAO().updateRoundStats(roundStats);
        round.completed = true;
        database.roundDAO().updateRound(round);

        Toast.makeText(this, "Result saved", Toast.LENGTH_SHORT).show();

        finish();
    }

    // Saving the player stats
    private void saveAllStats(){
        for(int playerIndex = 0; playerIndex < roundStats.size(); playerIndex++){
            List<Integer> playerTurns = turnScores.get(playerIndex);
            RoundStat roundStat = roundStats.get(playerIndex);

            StringBuilder details = new StringBuilder();
            int total = 0;

            // Build the details string
            for(int turnIndex = 0; turnIndex < playerTurns.size(); turnIndex++){

                if (turnIndex > 0) details.append(",");

                details.append(playerTurns.get(turnIndex));
                total += playerTurns.get(turnIndex);
            }
            roundStat.details = details.toString();
            roundStat.score = total;
        }

        database.roundStatDAO().updateRoundStats(roundStats);
        adapter.notifyDataSetChanged();

        refreshTurnDisplay();
    }

    // Helper method to parse the scores string
    private List<Integer> parseScores(String details) {
        List<Integer> scores = new ArrayList<>();

        if(details == null || details.isEmpty()) return scores;

        // Split the details string into a list of scores
        for(String scoreValue : details.split(",")){
            scores.add(Integer.parseInt(scoreValue));
        }

        return scores;
    }
}