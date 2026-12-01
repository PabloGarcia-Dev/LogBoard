package com.example.logboard;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ScorePlayerAdapter extends RecyclerView.Adapter<ScorePlayerAdapter.ViewHolder> {

    // Interface for handling player taps
    public interface OnPlayerTapped{
        void onPlayerTapped(int playerIndex);
    }

    private final List<Player> players;
    private final List<RoundStat> roundStats;
    private final int targetScore;
    private final OnPlayerTapped onPlayerTapped;

    // Scrabble
    private int highlightedIndex = -1;

    // Constructor
    public ScorePlayerAdapter(List<Player> players, List<RoundStat> roundStats, int targetScore, OnPlayerTapped onPlayerTapped){
        this.players = players;
        this.roundStats = roundStats;
        this.targetScore = targetScore;
        this.onPlayerTapped = onPlayerTapped;
    }

    // ViewHolder class
    public static class ViewHolder extends RecyclerView.ViewHolder{
        View viewPlayerColor;
        TextView tvPlayerName, tvTotal;
        ProgressBar progressTarget;

        // Constructor
        public ViewHolder(@NonNull View itemView){
            super(itemView);
            viewPlayerColor = itemView.findViewById(R.id.viewPlayerColor);
            tvPlayerName = itemView.findViewById(R.id.tvPlayerName);
            tvTotal = itemView.findViewById(R.id.tvTotal);
            progressTarget = itemView.findViewById(R.id.progressTarget);
        }
    }

    // Adapter methods
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType){
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_score_player, parent, false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position){
        Player player = players.get(position);
        int total = roundStats.get(position).score;
        ColorStateList playerColor = ColorStateList.valueOf(player.playerColor);

        // Set text
        holder.tvPlayerName.setText(player.name);
        holder.viewPlayerColor.setBackgroundTintList(playerColor);
        holder.tvTotal.setText(String.valueOf(total));

        // Set progress bar visibility and progress bar values
        if(targetScore > 0){
            holder.progressTarget.setVisibility(View.VISIBLE);
            holder.progressTarget.setMax(targetScore);
            holder.progressTarget.setProgress(Math.min(total, targetScore));
            holder.progressTarget.setProgressTintList(playerColor);
        }
        else{
            holder.progressTarget.setVisibility(View.GONE);
        }

        holder.itemView.setBackgroundColor(
                position == highlightedIndex ? 0x2298C1D9 : Color.TRANSPARENT);

        // Set click listener
        holder.itemView.setOnClickListener(clickedView -> onPlayerTapped.onPlayerTapped(holder.getBindingAdapterPosition()));
    }

    // Adapter methods
    @Override
    public int getItemCount() {
        return players.size();
    }

    public void setHighlightedIndex(int playerIndex){
        highlightedIndex = playerIndex;
        notifyDataSetChanged();
    }
}
