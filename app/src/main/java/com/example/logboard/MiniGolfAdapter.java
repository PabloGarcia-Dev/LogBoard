package com.example.logboard;

import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class MiniGolfAdapter extends RecyclerView.Adapter<MiniGolfAdapter.ViewHolder> {
    // Interface for handling stroke changes
    public interface OnStrokeChange{
        void onStrokeChange(int playerIndex, int amount);
    }

    // Data members
    private final List<Player> players;
    private final int[][] strokes;
    private final OnStrokeChange onStrokeChange;
    private int currentHole;

    // Constructor
    public MiniGolfAdapter(List<Player> players, int[][] strokes, OnStrokeChange onStrokeChange){
        this.players = players;
        this.strokes = strokes;
        this.onStrokeChange = onStrokeChange;
    }

    // Methods to update data
    public void setCurrentHole(int hole){
        currentHole = hole;
        notifyDataSetChanged();
    }

    public static int totalStrokes(int[] holeStrokes){
        int total = 0;
        for(int holeScore : holeStrokes){
            total += holeScore;
        }
        return total;
    }

    // ViewHolder class for holding views
    public static class ViewHolder extends RecyclerView.ViewHolder{
        View viewPlayerColor;
        TextView tvPlayerName, tvTotal, tvStrokes, btnDecrease, btnIncrease;

        // Constructor for ViewHolder class
        public ViewHolder(@NonNull View itemView){
            super(itemView);
            viewPlayerColor = itemView.findViewById(R.id.viewPlayerColor);
            tvPlayerName = itemView.findViewById(R.id.tvPlayerName);
            tvTotal = itemView.findViewById(R.id.tvTotal);
            tvStrokes = itemView.findViewById(R.id.tvStrokes);
            btnDecrease = itemView.findViewById(R.id.btnDecrease);
            btnIncrease = itemView.findViewById(R.id.btnIncrease);
        }
    }

    // Methods for RecyclerView adapter
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType){
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_minigolf_player, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position){
        // Set data for each player
        Player player = players.get(position);
        holder.tvPlayerName.setText(player.name);
        holder.viewPlayerColor.setBackgroundTintList(ColorStateList.valueOf(player.playerColor));
        holder.tvTotal.setText("Total: " + totalStrokes(strokes[position]));
        holder.tvStrokes.setText(String.valueOf(strokes[position][currentHole]));

        // Set click listeners for buttons
        holder.btnDecrease.setOnClickListener(clickedView -> onStrokeChange.onStrokeChange(holder.getBindingAdapterPosition(), -1));
        holder.btnIncrease.setOnClickListener(clickedView -> onStrokeChange.onStrokeChange(holder.getBindingAdapterPosition(), 1));
    }

    // Methods for RecyclerView adapter
    @Override
    public int getItemCount() {
        return players.size();
    }
}