package com.example.logboard;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class PlayersFragment extends Fragment{

    private LogBoardDatabase database;
    private RecyclerView rvLeaderboard;
    private TextView tvNoPlayers;
    private View llPodium;

    public PlayersFragment(){
        super(R.layout.players_tab);
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState){
        super.onViewCreated(view, savedInstanceState);
        database = LogBoardDatabase.getInstance(requireContext());

        rvLeaderboard = view.findViewById(R.id.rvLeaderboard);
        rvLeaderboard.setLayoutManager(new LinearLayoutManager(requireContext()));
        tvNoPlayers = view.findViewById(R.id.tvNoPlayers);
        llPodium = view.findViewById(R.id.llPodium);

        // Load the players and update the UI
        view.findViewById(R.id.btnAddPlayer).setOnClickListener(clickedView -> AddPlayerDialog.show(requireContext(), newPlayer -> loadPlayers()));
    }

    @Override
    public void onResume(){
        super.onResume();
        loadPlayers();
    }

    private void loadPlayers(){
        View root = requireView();
        List<PlayerWithWins> leaderboard = database.playerDAO().getLeaderboard();

        rvLeaderboard.setAdapter(new LeaderboardAdapter(leaderboard, this::openProfile));
        tvNoPlayers.setVisibility(leaderboard.isEmpty() ? View.VISIBLE : View.GONE);

        boolean anyoneHasWins = !leaderboard.isEmpty() && leaderboard.get(0).wins > 0;
        llPodium.setVisibility(anyoneHasWins ? View.VISIBLE : View.GONE);

        // Fill the podium with the top 3 players
        fillPodiumSpot(root.findViewById(R.id.llFirstPlace), root.findViewById(R.id.tvFirstName), leaderboard, 0);
        fillPodiumSpot(root.findViewById(R.id.llSecondPlace), root.findViewById(R.id.tvSecondName), leaderboard, 1);
        fillPodiumSpot(root.findViewById(R.id.llThirdPlace), root.findViewById(R.id.tvThirdName), leaderboard, 2);
    }

    private void fillPodiumSpot(View column, TextView tvName, List<PlayerWithWins> leaderboard, int index){
        if(index < leaderboard.size() && leaderboard.get(index).wins > 0){
            PlayerWithWins entry = leaderboard.get(index);
            column.setVisibility(View.VISIBLE);

            // Set the player's name and wins
            tvName.setText(entry.player.name + "\n" + entry.wins + (entry.wins == 1 ? " win" : " wins"));

            column.setOnClickListener(clickedView -> openProfile(entry.player));
        }
        else{ // Else, make the column invisible
            column.setVisibility(View.INVISIBLE);
        }
    }

    private void openProfile(Player player){
        Intent intent = new Intent(requireContext(), ProfileActivity.class);
        intent.putExtra(ProfileActivity.EXTRA_PLAYER_ID, player.playerID);
        startActivity(intent);
    }
}
