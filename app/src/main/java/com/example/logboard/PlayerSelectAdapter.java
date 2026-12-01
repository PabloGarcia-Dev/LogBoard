package com.example.logboard;

import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Set;

// Adapter for the player selection screen
public class PlayerSelectAdapter extends RecyclerView.Adapter<PlayerSelectAdapter.ViewHolder>{
    private List<Player> players;
    private final Set<Integer> selectedPlayerIds;
    private final int maxSelectable;
    private final Runnable onSelectionChanged;

    // Constructor for the adapter
    public PlayerSelectAdapter(List<Player> players, Set<Integer> selectedPlayerIds, int maxSelectable, Runnable onSelectionChanged) {
        this.players = players;
        this.selectedPlayerIds = selectedPlayerIds;
        this.maxSelectable = maxSelectable;
        this.onSelectionChanged = onSelectionChanged;
    }

    // Updates the list of players
    public void setPlayers(List<Player> newPlayers){
        players = newPlayers;
        notifyDataSetChanged();
    }

    // ViewHolder for the adapter
    public static class ViewHolder extends RecyclerView.ViewHolder{
        View viewPlayerColor;
        TextView tvPlayerName;
        CheckBox cbSelected;

        // Constructor for the ViewHolder
        public ViewHolder(@NonNull View itemView){
            super(itemView);
            viewPlayerColor = itemView.findViewById(R.id.viewPlayerColor);
            tvPlayerName = itemView.findViewById(R.id.tvPlayerName);
            cbSelected = itemView.findViewById(R.id.cbSelected);
        }
    }

    // Creates a new ViewHolder for the adapter
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType){
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_player_select, parent, false);
        return new ViewHolder(view);
    }

    // Binds the data to the ViewHolder
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position){
        Player player = players.get(position);

        holder.tvPlayerName.setText(player.name);
        holder.viewPlayerColor.setBackgroundTintList(ColorStateList.valueOf(player.playerColor));
        holder.cbSelected.setChecked(selectedPlayerIds.contains(player.playerID));

        // Sets the click listener for the checkbox
        holder.itemView.setOnClickListener(clickedView -> {
            if(selectedPlayerIds.contains(player.playerID)){
                selectedPlayerIds.remove(player.playerID); // Unselects the player
            }
            else if(selectedPlayerIds.size() >= maxSelectable){
                Toast.makeText(clickedView.getContext(), "This game allows up to " + maxSelectable + " players", Toast.LENGTH_SHORT).show(); // Shows a toast if the player limit is reached
                return;
            }
            else{
                selectedPlayerIds.add(player.playerID); // Selects the player
            }
            notifyItemChanged(holder.getBindingAdapterPosition());
            onSelectionChanged.run();
        });
    }

    // Returns the number of items in the adapter
    @Override
    public int getItemCount() {
        return players.size();
    }
}