package com.example.logboard;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class PlayerSelectActivity extends AppCompatActivity{

    public static final String EXTRA_GAME_ID = "gameID";
    private static final String KEY_SELECTED_IDS = "selectedPlayerIds";
    private LogBoardDatabase database;
    private Game game;
    private final Set<Integer> selectedPlayerIds = new LinkedHashSet<>();
    private PlayerSelectAdapter playerAdapter;
    private TextView tvSelectionCount;
    private EditText etSearch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.games_player_select);
        View rootView = findViewById(R.id.main);
        int originalLeft = rootView.getPaddingLeft();
        int originalTop = rootView.getPaddingTop();
        int originalRight = rootView.getPaddingRight();
        int originalBottom = rootView.getPaddingBottom();

        ViewCompat.setOnApplyWindowInsetsListener(rootView, (view, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(originalLeft + systemBars.left,
                    originalTop + systemBars.top,
                    originalRight + systemBars.right,
                    originalBottom + systemBars.bottom);
            return insets;
        });

        database = LogBoardDatabase.getInstance(this);
        game = database.gameDAO().getGame(getIntent().getIntExtra(EXTRA_GAME_ID, -1));
        if(game == null){
            finish(); // Finish the activity if the game doesn't exist
            return;
        }

        // Restore the selected player IDs from the saved state
        if(savedInstanceState != null){
            ArrayList<Integer> savedIds = savedInstanceState.getIntegerArrayList(KEY_SELECTED_IDS);
            if(savedIds != null) selectedPlayerIds.addAll(savedIds);
        }

        TextView tvGameName = findViewById(R.id.tvGameName);
        tvGameName.setText(game.gameName);
        tvSelectionCount = findViewById(R.id.tvSelectionCount);

        findViewById(R.id.btnBack).setOnClickListener(clickedView -> finish());

        // Set up the RecyclerView and adapter
        RecyclerView rvPlayers = findViewById(R.id.rvPlayers);
        rvPlayers.setLayoutManager(new LinearLayoutManager(this));
        playerAdapter = new PlayerSelectAdapter(new ArrayList<>(),
                selectedPlayerIds, game.getMaxPlayers(), this::updateSelectionCount);
        rvPlayers.setAdapter(playerAdapter);

        etSearch = findViewById(R.id.etSearch);
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence text, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence text, int start, int before, int count) { }
            @Override public void afterTextChanged(Editable editable) {
                refreshPlayerList();
            }
        });

        // Set up the "Add Player" button
        findViewById(R.id.btnAddPlayer).setOnClickListener(clickedView ->
                AddPlayerDialog.show(this, newPlayer -> {
                    if(selectedPlayerIds.size() < game.getMaxPlayers()){
                        selectedPlayerIds.add(newPlayer.playerID);
                    }
                    etSearch.setText("");
                    refreshPlayerList();
                    updateSelectionCount();
                }));

        refreshPlayerList();
        updateSelectionCount(); // Update the selection count

        findViewById(R.id.btnPlay).setOnClickListener(clickedView -> startGame());
    }

    // Updates the selection count
    private void updateSelectionCount(){
        tvSelectionCount.setText("Select Players (" + selectedPlayerIds.size() + " selected, " + game.getMinPlayers() + "–" + game.getMaxPlayers() + " allowed)");
    }

    // Saves the selected player IDs to the saved state
    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putIntegerArrayList(KEY_SELECTED_IDS, new ArrayList<>(selectedPlayerIds)); // Save the selected player IDs
    }

    // Refreshes the player list based on the search query
    private void refreshPlayerList() {
        String query = etSearch.getText().toString().trim().toLowerCase();
        List<Player> matchingPlayers = new ArrayList<>();
        for(Player player : database.playerDAO().getAllPlayers()){
            if(player.name.toLowerCase().contains(query)){
                matchingPlayers.add(player);
            }
        }
        playerAdapter.setPlayers(matchingPlayers);
    }

    // Starts the selected game
    private void startGame() {
        if(selectedPlayerIds.size() < game.getMinPlayers()){
            Toast.makeText(this, "Select at least " + game.getMinPlayers() + " player(s)", Toast.LENGTH_SHORT).show();
            return;
        }

        // Create a new round
        String dateLabel = new SimpleDateFormat("MMM d", Locale.getDefault()).format(new Date());

        Round round = new Round(game.gameID, game.gameName + " · " + dateLabel, System.currentTimeMillis(), false);

        int roundID = (int) database.roundDAO().insertRound(round);
        int startingHealth = game.gameType.equals(Game.TYPE_MTG) ? 40 : 0;
        List<RoundStat> roundStats = new ArrayList<>();
        int seat = 0;
        for(int playerID : selectedPlayerIds){
            roundStats.add(new RoundStat(roundID, playerID, seat, 0, startingHealth));
            seat++;
        }
        database.roundStatDAO().insertRoundStats(roundStats);

        Intent gameIntent = GameScreens.createIntent(this, game.gameType, roundID);
        if(gameIntent != null){
            startActivity(gameIntent);
        }
        else{
            Toast.makeText(this, game.gameName + " screen coming soon", Toast.LENGTH_SHORT).show();
        }
        finish();
    }
}