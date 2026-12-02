package com.example.logboard;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class GameRecordAdapter extends RecyclerView.Adapter<GameRecordAdapter.ViewHolder>{

    private final List<GameRecord> gameRecords;
    private final int playerColor;

    // Constructor for GameRecordAdapter
    public GameRecordAdapter(List<GameRecord> gameRecords, int playerColor){
        this.gameRecords = gameRecords;
        this.playerColor = playerColor;
    }

    // ViewHolder class for GameRecordAdapter
    public static class ViewHolder extends RecyclerView.ViewHolder{
        ImageView ivGameIcon;
        TextView tvGameName, tvGameRecord, tvGameWinRate;
        ProgressBar progressWinRate;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivGameIcon = itemView.findViewById(R.id.ivGameIcon);
            tvGameName = itemView.findViewById(R.id.tvGameName);
            tvGameRecord = itemView.findViewById(R.id.tvGameRecord);
            tvGameWinRate = itemView.findViewById(R.id.tvGameWinRate);
            progressWinRate = itemView.findViewById(R.id.progressWinRate);
        }
    }

    // Methods for GameRecordAdapter
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType){
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_game_record, parent, false); // Inflate the layout for each item in the RecyclerView

        return new ViewHolder(view);
    }

    // Bind data to the ViewHolder for each item in the RecyclerView
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        GameRecord gameRecord = gameRecords.get(position);
        Context context = holder.itemView.getContext();

        int iconId = context.getResources().getIdentifier(
                gameRecord.iconName, "drawable", context.getPackageName());
        holder.ivGameIcon.setImageResource(iconId != 0 ? iconId : R.drawable.ic_mtg_logo);

        holder.tvGameName.setText(gameRecord.gameName);
        holder.tvGameRecord.setText(gameRecord.wins + " / " + gameRecord.played);
        holder.tvGameWinRate.setText(Math.round(100f * gameRecord.wins / gameRecord.played) + "% won");

        holder.progressWinRate.setMax(gameRecord.played);
        holder.progressWinRate.setProgress(gameRecord.wins);
        holder.progressWinRate.setProgressTintList(ColorStateList.valueOf(playerColor));
    }

    // Get the number of items in the RecyclerView
    @Override
    public int getItemCount() {
        return gameRecords.size();
    }
}
