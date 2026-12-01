package com.example.logboard;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class MiniGolfGameActivity extends AppCompatActivity {
    // Constants
    private static final int HOLE_COUNT = 18;
    private static final int MAX_STROKES = 10;
    private static final String KEY_CURRENT_HOLE = "currentHole";

    // Instance variables
    private LogBoardDatabase database;
    private Round round;
    private List<RoundStat> roundStats;
    private final List<Player> players = new ArrayList<>();
    private int[][] strokes;
    private int currentHole;

    // UI elements
    private MiniGolfAdapter adapter;
    private TextView tvHole, btnPreviousHole, btnNextHole;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.games_minigolf);

        View rootView = findViewById(R.id.main);
        int originalLeft = rootView.getPaddingLeft();
        int originalTop = rootView.getPaddingTop();
        int originalRight = rootView.getPaddingRight();
        int originalBottom = rootView.getPaddingBottom();

        ViewCompat.setOnApplyWindowInsetsListener(rootView, (view, insets) -> {
            Insets systemBars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            view.setPadding(originalLeft + systemBars.left, originalTop + systemBars.top,
                    originalRight + systemBars.right, originalBottom + systemBars.bottom);
            return insets;
        });

        // Initialize instance variables
        database = LogBoardDatabase.getInstance(this);

        int roundID = getIntent().getIntExtra(GameScreens.EXTRA_ROUND_ID, -1);
        RoundWithRoundStats roundWithStats = database.roundWithRoundStatsDAO().getRoundWithStats(roundID);

        // Check if round exists
        if(roundWithStats == null){
            finish();
            return;
        }

        // Set instance variables
        round = roundWithStats.round;
        roundStats = roundWithStats.roundStats;
        roundStats.sort(Comparator.comparingInt(roundStat -> roundStat.seat));

        // Initialize players and strokes
        strokes = new int[roundStats.size()][HOLE_COUNT];
        for(int playerIndex = 0; playerIndex < roundStats.size(); playerIndex++){
            RoundStat roundStat = roundStats.get(playerIndex);
            players.add(database.playerDAO().getPlayer(roundStat.playerID));
            loadStrokes(playerIndex, roundStat.details);
        }

        // Initialize UI elements
        currentHole = savedInstanceState != null ? savedInstanceState.getInt(KEY_CURRENT_HOLE) : findFirstIncompleteHole();

        tvHole = findViewById(R.id.tvHole);
        btnPreviousHole = findViewById(R.id.btnPreviousHole);
        btnNextHole = findViewById(R.id.btnNextHole);

        RecyclerView rvPlayers = findViewById(R.id.rvPlayers);
        rvPlayers.setLayoutManager(new LinearLayoutManager(this));
        adapter = new MiniGolfAdapter(players, strokes, this::changeStrokes);
        rvPlayers.setAdapter(adapter);

        // Set click listeners
        btnPreviousHole.setOnClickListener(clickedView -> {
            if(currentHole > 0){
                currentHole--;
                showHole();
            }
        });
        btnNextHole.setOnClickListener(clickedView -> goToNextHole());

        // Set up back button
        findViewById(R.id.btnPause).setOnClickListener(clickedView -> PauseMenu.show(this, round));
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                PauseMenu.show(MiniGolfGameActivity.this, round);
            }
        });

        showHole();
    }

    // Loads strokes from database
    private void loadStrokes(int playerIndex, String details) {
        if(details == null || details.isEmpty()) return;

        String[] holeValues = details.split(",");
        for(int hole = 0; hole < Math.min(holeValues.length, HOLE_COUNT); hole++){
            strokes[playerIndex][hole] = Integer.parseInt(holeValues[hole]);
        }
    }

    // Saves strokes to database
    private void saveStrokes(int playerIndex) {
        StringBuilder details = new StringBuilder();
        for(int hole = 0; hole < HOLE_COUNT; hole++){

            if(hole > 0) details.append(",");

            details.append(strokes[playerIndex][hole]);
        }

        RoundStat roundStat = roundStats.get(playerIndex);
        roundStat.details = details.toString();
        roundStat.score = MiniGolfAdapter.totalStrokes(strokes[playerIndex]);
        database.roundStatDAO().updateRoundStats(Collections.singletonList(roundStat));
    }

    // Finds the first incomplete hole
    private int findFirstIncompleteHole(){
        for(int hole = 0; hole < HOLE_COUNT; hole++){
            for(int[] playerStrokes : strokes){
                if (playerStrokes[hole] == 0) return hole;
            }
        }
        return HOLE_COUNT - 1;
    }

    // Updates strokes
    private void changeStrokes(int playerIndex, int amount){
        int newStrokes = strokes[playerIndex][currentHole] + amount;

        if(newStrokes < 0) return;

        // Check for maximum strokes
        if(newStrokes > MAX_STROKES){
            Toast.makeText(this, "Maximum " + MAX_STROKES + " strokes per hole", Toast.LENGTH_SHORT).show();
            return;
        }

        strokes[playerIndex][currentHole] = newStrokes;
        saveStrokes(playerIndex);
        adapter.notifyItemChanged(playerIndex);
    }

    // Goes to the next hole
    private void goToNextHole(){
        for(int playerIndex = 0; playerIndex < players.size(); playerIndex++){
            // Check for missing strokes
            if(strokes[playerIndex][currentHole] == 0){
                Toast.makeText(this, "Enter strokes for " + players.get(playerIndex).name, Toast.LENGTH_SHORT).show();
                return;
            }
        }

        if(currentHole < HOLE_COUNT - 1){ // Not the last hole
            currentHole++;
            showHole();
        }
        else{
            showFinalResults();
        }
    }

    // Updates the hole text
    private void showHole(){
        tvHole.setText("Hole " + (currentHole + 1) + " of " + HOLE_COUNT);
        btnNextHole.setText(currentHole == HOLE_COUNT - 1 ? "Finish" : "Next →");
        btnPreviousHole.setAlpha(currentHole == 0 ? 0.4f : 1f);
        adapter.setCurrentHole(currentHole);
    }

    // Saves the current hole when the activity is destroyed
    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState){
        super.onSaveInstanceState(outState);
        outState.putInt(KEY_CURRENT_HOLE, currentHole);
    }

    // Shows the final results
    private void showFinalResults() {
        List<Integer> playerOrder = new ArrayList<>();
        for(int playerIndex = 0; playerIndex < players.size(); playerIndex++){
            playerOrder.add(playerIndex);
        }

        // Sort players by total strokes
        playerOrder.sort(Comparator.comparingInt(playerIndex -> MiniGolfAdapter.totalStrokes(strokes[playerIndex])));

        int lowestTotal = MiniGolfAdapter.totalStrokes(strokes[playerOrder.get(0)]);

        // Build results string
        StringBuilder results = new StringBuilder();
        List<String> winnerNames = new ArrayList<>();

        for(int playerIndex : playerOrder){
            int total = MiniGolfAdapter.totalStrokes(strokes[playerIndex]);

            String name = players.get(playerIndex).name;
            results.append(name).append(" — ").append(total).append(" strokes\n");

            // Check for lowest total
            if(total == lowestTotal)winnerNames.add(name);
        }

        // Show dialog with results
        String title = winnerNames.size() == 1 ? winnerNames.get(0) + " wins!" : "Tie: " + String.join(" & ", winnerNames);

        // Show dialog with results and option to finish game
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(results.toString().trim())
                .setPositiveButton("Finish Game", (dialog, which) -> finishGame(lowestTotal))
                .setNegativeButton("Keep Editing", null)
                .setCancelable(false)
                .show();
    }

    // Finishes the game and saves the results
    private void finishGame(int lowestTotal){
        for(int playerIndex = 0; playerIndex < roundStats.size(); playerIndex++){
            roundStats.get(playerIndex).won = MiniGolfAdapter.totalStrokes(strokes[playerIndex]) == lowestTotal;
        }

        database.roundStatDAO().updateRoundStats(roundStats);

        round.completed = true;
        database.roundDAO().updateRound(round);

        Toast.makeText(this, "Result saved", Toast.LENGTH_SHORT).show();
        finish();
    }
}