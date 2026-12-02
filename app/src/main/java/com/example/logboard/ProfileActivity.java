package com.example.logboard;

import androidx.appcompat.app.AlertDialog;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ProfileActivity extends AppCompatActivity {
    public static final String EXTRA_PLAYER_ID = "playerID";

    private LogBoardDatabase database;
    private Player player;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState); // should always be the first line (kept crashing)
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.players_profile);

        // Used for dynamic color background
        View rootView = findViewById(R.id.main);
        View header = findViewById(R.id.llProfileHeader);
        int headerTopPadding = header.getPaddingTop();
        int headerLeftPadding = header.getPaddingLeft();

        // Set padding based on system bars
        ViewCompat.setOnApplyWindowInsetsListener(rootView, (view, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());

            view.setPadding(0, 0, systemBars.right, systemBars.bottom);
            header.setPadding(headerLeftPadding + systemBars.left, headerTopPadding + systemBars.top, header.getPaddingRight(), header.getPaddingBottom());

            return insets;
        });

        database = LogBoardDatabase.getInstance(this);

        player = database.playerDAO().getPlayer(getIntent().getIntExtra(EXTRA_PLAYER_ID, -1));

        // If player doesn't exist, finish
        if(player == null){
            finish();
            return;
        }

        TextView tvPlayerName = findViewById(R.id.tvPlayerName);
        tvPlayerName.setText(player.name);

        // Set header background for the player with their color
        GradientDrawable headerBackground = new GradientDrawable();
        headerBackground.setColor(player.playerColor);
        float cornerRadius = 32 * getResources().getDisplayMetrics().density;

        // Set the corners of the header background
        boolean isLandscape = getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE;

        if(isLandscape){
            headerBackground.setCornerRadii(new float[]{0, 0, cornerRadius, cornerRadius, cornerRadius, cornerRadius, 0, 0});
        }
        else{
            headerBackground.setCornerRadii(new float[]{0, 0, 0, 0, cornerRadius, cornerRadius, cornerRadius, cornerRadius});
        }

        header.setBackground(headerBackground);

        // Get game records
        List<GameRecord> gameRecords = database.playerDAO().getGameRecords(player.playerID);
        int totalWins = 0;
        int totalPlayed = 0;
        for(GameRecord gameRecord : gameRecords){
            totalWins += gameRecord.wins;
            totalPlayed += gameRecord.played;
        }

        ImageView ivAvatar = findViewById(R.id.ivAvatar);
        ivAvatar.setImageTintList(ColorStateList.valueOf(player.playerColor));

        int winRate = totalPlayed == 0 ? 0 : Math.round(100f * totalWins / totalPlayed);
        setStat(R.id.statWins, String.valueOf(totalWins), totalWins == 1 ? "Win" : "Wins");
        setStat(R.id.statGames, String.valueOf(totalPlayed), totalPlayed == 1 ? "Game" : "Games");
        setStat(R.id.statWinRate, totalPlayed == 0 ? "—" : winRate + "%", "Win Rate");

        RecyclerView rvGameRecords = findViewById(R.id.rvGameRecords);
        rvGameRecords.setLayoutManager(new LinearLayoutManager(this));
        rvGameRecords.setAdapter(new GameRecordAdapter(gameRecords, player.playerColor));
        findViewById(R.id.tvNoGames).setVisibility(gameRecords.isEmpty() ? View.VISIBLE : View.GONE);

        findViewById(R.id.btnBack).setOnClickListener(clickedView -> finish());
        findViewById(R.id.btnDeletePlayer).setOnClickListener(clickedView -> confirmDelete());
    }

    // Delete player
    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Delete " + player.name + "?")
                .setMessage("Their stats will be removed, along with any unfinished games they're in. " + "This can't be undone.")
                .setPositiveButton("Delete", (dialog, which) -> {
                    database.roundDAO().deleteUnfinishedRoundsWithPlayer(player.playerID);
                    database.playerDAO().deletePlayer(player);
                    Toast.makeText(this, player.name + " deleted", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // Set stat block values
    private void setStat(int statBlockId, String value, String label) {
        View statBlock = findViewById(statBlockId);
        TextView tvStatValue = statBlock.findViewById(R.id.tvStatValue);
        TextView tvStatLabel = statBlock.findViewById(R.id.tvStatLabel);
        tvStatValue.setText(value);
        tvStatLabel.setText(label);
    }
}