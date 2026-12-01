package com.example.logboard;

import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class LeaderboardAdapter extends RecyclerView.Adapter<LeaderboardAdapter.ViewHolder> {

    // Interface to handle player taps
    public interface OnPlayerTapped{
        void onPlayerTapped(Player player);
    }

    private final List<PlayerWithWins> leaderboard;
    private final OnPlayerTapped onPlayerTapped;

    // Constructor
    public LeaderboardAdapter(List<PlayerWithWins> leaderboard, OnPlayerTapped onPlayerTapped){
        this.leaderboard = leaderboard;
        this.onPlayerTapped = onPlayerTapped;
    }

    // ViewHolder class to hold the views for each item in the RecyclerView
    public static class ViewHolder extends RecyclerView.ViewHolder{
        TextView tvRank, tvPlayerName, tvWins;
        View viewPlayerColor;

        // Constructor
        public ViewHolder(@NonNull View itemView){
            super(itemView);
            tvRank = itemView.findViewById(R.id.tvRank);
            tvPlayerName = itemView.findViewById(R.id.tvPlayerName);
            tvWins = itemView.findViewById(R.id.tvWins);
            viewPlayerColor = itemView.findViewById(R.id.viewPlayerColor);
        }
    }

    // Inflate the layout for each item in the RecyclerView
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_leaderboard_player, parent, false);
        return new ViewHolder(view);
    }

    // Bind the data to the views in each item
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position){
        PlayerWithWins entry = leaderboard.get(position);

        // Set the rank, name, wins, and color of the player
        holder.tvRank.setText((position + 1) + ".");
        holder.tvPlayerName.setText(entry.player.name);
        holder.tvWins.setText(entry.wins + (entry.wins == 1 ? " win" : " wins"));
        holder.viewPlayerColor.setBackgroundTintList(ColorStateList.valueOf(entry.player.playerColor));

        holder.itemView.setOnClickListener(clickedView -> onPlayerTapped.onPlayerTapped(entry.player));
    }

    // Return the number of items in the RecyclerView
    @Override
    public int getItemCount() {
        return leaderboard.size();
    }
}