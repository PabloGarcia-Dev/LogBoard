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

public class DominoGameActivity extends AppCompatActivity {
    // Methods Uno will Overwrite when it gets loaded
    protected String getGameTitle() { return "Dominoes"; }
    protected int getTargetScore() { return 100; }
    protected int getMaxPointsPerHand() { return 168; }
    protected String getPointsHint() { return "Pips left in the other players' hands"; }

    // Database and round variables
    private LogBoardDatabase database;
    private Round round;
    private List<RoundStat> roundStats;
    private final List<Player> players = new ArrayList<>();
    private final List<List<Integer>> handHistory = new ArrayList<>();

    // UI elements
    private ScorePlayerAdapter adapter;
    private TextView tvHandInfo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.games_domino);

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

        // If round is not found, finish the activity
        if(roundWithStats == null){
            finish();
            return;
        }

        // Set round variables
        round = roundWithStats.round;
        roundStats = roundWithStats.roundStats;
        roundStats.sort(Comparator.comparingInt(roundStat -> roundStat.seat));

        // Populate players and hand history
        for(RoundStat roundStat : roundStats){
            players.add(database.playerDAO().getPlayer(roundStat.playerID));
            handHistory.add(parseHands(roundStat.details));
        }

        // Set up UI elements
        TextView tvGameTitle = findViewById(R.id.tvGameTitle);
        tvGameTitle.setText(getGameTitle());
        tvHandInfo = findViewById(R.id.tvHandInfo);

        // Set up RecyclerView
        RecyclerView rvPlayers = findViewById(R.id.rvPlayers);
        rvPlayers.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ScorePlayerAdapter(players, roundStats, getTargetScore(), this::showPointsDialog);
        rvPlayers.setAdapter(adapter);

        // Set up buttons
        findViewById(R.id.btnUndoHand).setOnClickListener(clickedView -> undoLastHand());
        findViewById(R.id.btnPause).setOnClickListener(clickedView -> PauseMenu.show(this, round));
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true){
            @Override
            public void handleOnBackPressed() {
                PauseMenu.show(DominoGameActivity.this, round);
            }
        });

        updateHandInfo();
    }

    // Helper methods
    private void showPointsDialog(int winnerIndex) {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.games_dialog_points, null);
        TextView tvPointsHint = dialogView.findViewById(R.id.tvPointsHint);
        EditText etPoints = dialogView.findViewById(R.id.etPoints);
        tvPointsHint.setText(getPointsHint());

        // Set up dialog
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(players.get(winnerIndex).name + " won the hand")
                .setView(dialogView)
                .setPositiveButton("Add", null)
                .setNegativeButton("Cancel", null)
                .create();

        // Set up positive button listener
        dialog.setOnShowListener(shownDialog ->
                dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(clickedView -> {
                    String pointsText = etPoints.getText().toString().trim();

                    int points = pointsText.isEmpty() ? 0 : Integer.parseInt(pointsText);

                    // Check if points are valid
                    if(points < 1 || points > getMaxPointsPerHand()){
                        etPoints.setError("Enter 1–" + getMaxPointsPerHand());
                        return;
                    }

                    recordHand(winnerIndex, points);
                    dialog.dismiss();
                }));

        dialog.show();
    }

    // Helper methods
    private void recordHand(int winnerIndex, int points){
        for(int playerIndex = 0; playerIndex < players.size(); playerIndex++){
            handHistory.get(playerIndex).add(playerIndex == winnerIndex ? points : 0);
        }

        saveAllStats();
        Toast.makeText(this, "+" + points + " for " + players.get(winnerIndex).name, Toast.LENGTH_SHORT).show();
    }

    private void undoLastHand(){
        int handCount = handHistory.get(0).size();

        // Check if there are any hands to undo
        if(handCount == 0){
            Toast.makeText(this, "No hands to undo", Toast.LENGTH_SHORT).show();
            return;
        }

        // Undo the last hand
        for(List<Integer> playerHands : handHistory){
            playerHands.remove(playerHands.size() - 1);
        }

        saveAllStats();
        Toast.makeText(this, "Hand " + handCount + " undone", Toast.LENGTH_SHORT).show();
    }

    // Helper methods
    private void saveAllStats(){
        for(int playerIndex = 0; playerIndex < roundStats.size(); playerIndex++){
            List<Integer> playerHands = handHistory.get(playerIndex);
            RoundStat roundStat = roundStats.get(playerIndex);

            StringBuilder details = new StringBuilder();
            int total = 0;

            // Convert hand history to string
            for(int handIndex = 0; handIndex < playerHands.size(); handIndex++){
                if (handIndex > 0) details.append(",");
                details.append(playerHands.get(handIndex));
                total += playerHands.get(handIndex);
            }

            roundStat.details = details.toString();
            roundStat.score = total;
        }

        // Update database
        database.roundStatDAO().updateRoundStats(roundStats);
        adapter.notifyDataSetChanged(); // Update RecyclerView adapter
        updateHandInfo();

        checkForWinner(); // Check for winner after saving stats
    }

    // Helper methods
    private List<Integer> parseHands(String details){
        List<Integer> hands = new ArrayList<>();

        if(details == null || details.isEmpty()) return hands; // Return empty list if details is null or empty

        // Convert string to list of integers
        for(String handValue : details.split(",")){
            hands.add(Integer.parseInt(handValue));
        }

        return hands;
    }

    // Helper methods
    private void updateHandInfo(){
        int nextHand = handHistory.get(0).size() + 1;
        tvHandInfo.setText("Hand " + nextHand + " · First to " + getTargetScore()); // Update text view
    }

    private void checkForWinner(){
        int topScore = 0;

        // Find top score
        for(RoundStat roundStat : roundStats){
            topScore = Math.max(topScore, roundStat.score);
        }
        if(topScore < getTargetScore()){
            return;
        }

        List<String> winnerNames = new ArrayList<>();
        for(int playerIndex = 0; playerIndex < roundStats.size(); playerIndex++){
            if(roundStats.get(playerIndex).score == topScore) winnerNames.add(players.get(playerIndex).name); // Add winner to list
        }

        // Show winner dialog
        String title = winnerNames.size() == 1 ? winnerNames.get(0) + " wins!" : "Tie: " + String.join(" & ", winnerNames);

        // Show winner dialog and finish activity if there is a winner
        int finalTopScore = topScore;
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage("Reached " + topScore + " points (target " + getTargetScore() + ").")
                .setPositiveButton("Finish Game", (dialog, which) -> finishGame(finalTopScore))
                .setNegativeButton("Undo Last Hand", (dialog, which) -> undoLastHand())
                .setCancelable(false)
                .show();
    }

    // Helper methods
    private void finishGame(int topScore){
        for(RoundStat roundStat : roundStats){
            roundStat.won = roundStat.score == topScore;
        }

        database.roundStatDAO().updateRoundStats(roundStats);

        // Update round to completed
        round.completed = true;
        database.roundDAO().updateRound(round);

        // Show result dialog and finish activity
        Toast.makeText(this, "Result saved", Toast.LENGTH_SHORT).show();
        finish();
    }
}