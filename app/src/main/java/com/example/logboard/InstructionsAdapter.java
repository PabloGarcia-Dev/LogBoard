package com.example.logboard;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Set;

public class InstructionsAdapter extends RecyclerView.Adapter<InstructionsAdapter.ViewHolder> {

    private final List<Game> games;
    private final Set<Integer> expandedGameIds;

    // Constructor
    public InstructionsAdapter(List<Game> games, Set<Integer> expandedGameIds){
        this.games = games;
        this.expandedGameIds = expandedGameIds;
    }

    // ViewHolder class
    public static class ViewHolder extends RecyclerView.ViewHolder{
        View llHeader, llBody;
        ImageView ivGameIcon;
        TextView tvGameName, tvArrow, tvDescription, tvFullInstructions;

        // Constructor
        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            llHeader = itemView.findViewById(R.id.llHeader);
            llBody = itemView.findViewById(R.id.llBody);
            ivGameIcon = itemView.findViewById(R.id.ivGameIcon);
            tvGameName = itemView.findViewById(R.id.tvGameName);
            tvArrow = itemView.findViewById(R.id.tvArrow);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            tvFullInstructions = itemView.findViewById(R.id.tvFullInstructions);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType){
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_instruction, parent, false); // Replace with item layout

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position){
        Game game = games.get(position);
        Context context = holder.itemView.getContext();
        boolean isExpanded = expandedGameIds.contains(game.gameID);

        // Set game name and description
        holder.tvGameName.setText(game.gameName);
        holder.tvDescription.setText(game.gameDescription);
        holder.tvFullInstructions.setText(game.fullInstructions);

        // Set game icon
        int iconId = context.getResources().getIdentifier(game.iconName, "drawable", context.getPackageName());
        holder.ivGameIcon.setImageResource(iconId != 0 ? iconId : R.drawable.ic_mtg_logo);

        holder.llBody.setVisibility(isExpanded ? View.VISIBLE : View.GONE);
        holder.tvArrow.setRotation(isExpanded ? 180 : 0);

        // Set click listener for the header
        holder.llHeader.setOnClickListener(clickedView -> {
            if(expandedGameIds.contains(game.gameID)) {
                expandedGameIds.remove(game.gameID);
            }
            else{
                expandedGameIds.add(game.gameID);
            }

            notifyItemChanged(holder.getBindingAdapterPosition());
        });
    }

    // Get item count
    @Override
    public int getItemCount() {
        return games.size();
    }
}
