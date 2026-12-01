package com.example.logboard;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class GameRecordAdapter extends RecyclerView.Adapter<GameRecordAdapter.ViewHolder>{

    private final List<GameRecord> gameRecords;

    // Constructor for GameRecordAdapter
    public GameRecordAdapter(List<GameRecord> gameRecords){
        this.gameRecords = gameRecords;
    }

    // ViewHolder class for GameRecordAdapter
    public static class ViewHolder extends RecyclerView.ViewHolder{
        TextView tvGameName, tvGameRecord;

        // Constructor for ViewHolder
        public ViewHolder(@NonNull View itemView){
            super(itemView);
            tvGameName = itemView.findViewById(R.id.tvGameName);
            tvGameRecord = itemView.findViewById(R.id.tvGameRecord);
        }
    }

    // Methods for GameRecordAdapter
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType){
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_game_record, parent, false); // Inflate the layout for each item in the RecyclerView

        return new ViewHolder(view);
    }

    // Bind data to the ViewHolder
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        GameRecord gameRecord = gameRecords.get(position);
        holder.tvGameName.setText(gameRecord.gameName);
        holder.tvGameRecord.setText(gameRecord.wins + " wins / " + gameRecord.played + " played");
    }

    // Get the number of items in the RecyclerView
    @Override
    public int getItemCount() {
        return gameRecords.size();
    }
}
