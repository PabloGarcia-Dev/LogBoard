package com.example.logboard;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class GamesFragment extends Fragment {

    private LogBoardDatabase database;
    private RecyclerView rvFavorites, rvResume, rvAllGames;
    private TextView tvNoFavorites, tvNoResume;

    public GamesFragment() {
        super(R.layout.games_tab);
    }

    // Load all sections of the games tab (favorites, resume, all games)
    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialize views and RecyclerView adapters
        database = LogBoardDatabase.getInstance(requireContext());
        rvFavorites = view.findViewById(R.id.rvFavorites);
        rvResume = view.findViewById(R.id.rvResume);
        rvAllGames = view.findViewById(R.id.rvAllGames);
        tvNoFavorites = view.findViewById(R.id.tvNoFavorites);
        tvNoResume = view.findViewById(R.id.tvNoResume);
        rvFavorites.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        rvResume.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));

        // Better Column looks
        int columnCount = getResources().getInteger(R.integer.games_grid_columns);
        rvAllGames.setLayoutManager(new GridLayoutManager(requireContext(), columnCount));
    }

    // Load all sections of the games tab (favorites, resume, all games)
    @Override
    public void onResume() {
        super.onResume();
        loadAllSections();
    }

    // Load all sections of the games tab
    private void loadAllSections(){
        // Load favorite games
        List<Tile> favoriteTiles = new ArrayList<>();
        for(Game game : database.gameDAO().getFavoriteGames()){
            favoriteTiles.add(createGameTile(game));
        }
        rvFavorites.setAdapter(new TileAdapter(favoriteTiles));
        tvNoFavorites.setVisibility(favoriteTiles.isEmpty() ? View.VISIBLE : View.GONE);

        // Load resume games
        List<Tile> resumeTiles = new ArrayList<>();
        for (Round round : database.roundDAO().getUnfinishedRounds()) {
            Game game = database.gameDAO().getGame(round.gameID);
            resumeTiles.add(new Tile(round.roundName, game.iconName, () -> resumeRound(round), null));
        }

        // Set the adapter for the RecyclerView
        rvResume.setAdapter(new TileAdapter(resumeTiles));
        tvNoResume.setVisibility(resumeTiles.isEmpty() ? View.VISIBLE : View.GONE);

        // Load all games
        List<Tile> allGameTiles = new ArrayList<>();
        for(Game game : database.gameDAO().getAllGames()){
            allGameTiles.add(createGameTile(game));
        }
        rvAllGames.setAdapter(new TileAdapter(allGameTiles));
    }

    // Create a tile for a game
    private Tile createGameTile(Game game){
        return new Tile(game.gameName, game.iconName, () -> startNewGame(game), () -> toggleFavorite(game));
    }

    // Toggle the favorite status of a game
    private void toggleFavorite(Game game){
        game.favorite = !game.favorite;
        database.gameDAO().updateGame(game);

        // Show a toast message indicating the action
        String message = game.favorite ? game.gameName + " added to favorites" : game.gameName + " removed from favorites";
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();

        loadAllSections();
    }

    // Start a new game
    private void startNewGame(Game game){
        Intent intent = new Intent(requireContext(), PlayerSelectActivity.class);
        intent.putExtra(PlayerSelectActivity.EXTRA_GAME_ID, game.gameID);
        startActivity(intent);
    }

    // Resume a round
    private void resumeRound(Round round) {
        Game game = database.gameDAO().getGame(round.gameID);
        Intent gameIntent = GameScreens.createIntent(requireContext(), game.gameType, round.roundID);

        if(gameIntent != null){
            startActivity(gameIntent);
        }
        else{
            Toast.makeText(requireContext(), game.gameName + " screen coming soon", Toast.LENGTH_SHORT).show(); // Placeholder for coming soon screen
        }
    }
}