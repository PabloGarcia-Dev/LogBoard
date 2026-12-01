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

// Tile.java
public class TileAdapter extends RecyclerView.Adapter<TileAdapter.ViewHolder>{

    private final List<Tile> tiles;

    // Constructor
    public TileAdapter(List<Tile> tiles){
        this.tiles = tiles;
    }

    // ViewHolder class for tile items
    public static class ViewHolder extends RecyclerView.ViewHolder{
        ImageView ivTileIcon;
        TextView tvTileName;

        // Constructor for ViewHolder
        public ViewHolder(@NonNull View itemView){
            super(itemView);
            ivTileIcon = itemView.findViewById(R.id.ivTileIcon);
            tvTileName = itemView.findViewById(R.id.tvTileName);
        }
    }

    // Adapter methods for RecyclerView
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType){
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_game_tile, parent, false);
        return new ViewHolder(view);
    }

    // Bind tile data to the ViewHolder view
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position){
        Tile tile = tiles.get(position);
        Context context = holder.itemView.getContext();

        holder.tvTileName.setText(tile.title);

        // Set the icon for the tile
        int iconId = context.getResources().getIdentifier(tile.iconName, "drawable", context.getPackageName());
        holder.ivTileIcon.setImageResource(iconId != 0 ? iconId : R.drawable.ic_mtg_logo);

        holder.itemView.setOnClickListener(clickedView -> tile.onClick.run());

        // Set the long click listener for the tile
        if(tile.onLongClick != null){
            holder.itemView.setOnLongClickListener(clickedView -> {
                tile.onLongClick.run();
                return true;
            });
        }
        else{
            holder.itemView.setOnLongClickListener(null);
        }
    }

    // Return the number of items in the list of tiles
    @Override
    public int getItemCount() {
        return tiles.size();
    }
}