package com.example.logboard;

import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

// AddPlayerDialog.java
public class AddPlayerDialog{

    // Interface for handling player addition
    public interface OnPlayerAdded {
        void onPlayerAdded(Player newPlayer);
    }

    // Show the add player dialog
    public static void show(Context context, OnPlayerAdded onPlayerAdded) {
        LogBoardDatabase database = LogBoardDatabase.getInstance(context);
        View dialogView = LayoutInflater.from(context).inflate(R.layout.players_dialog_add, null);
        EditText etPlayerName = dialogView.findViewById(R.id.etPlayerName);

        // Set up the dialog (super long chain)
        AlertDialog dialog = new AlertDialog.Builder(context).setTitle("Add Player").setView(dialogView).setPositiveButton("Add", null).setNegativeButton("Cancel", null).create();

        // Handle the positive button click
        dialog.setOnShowListener(shownDialog ->
                dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(clickedView -> {
                    String name = etPlayerName.getText().toString().trim();

                    // Validate the name
                    if(name.isEmpty()){
                        etPlayerName.setError("Please enter a name");
                        return;
                    }
                    if(database.playerDAO().countPlayersNamed(name) > 0){
                        etPlayerName.setError(name + " already exists");
                        return;
                    }

                    // Add the player to the database
                    Player newPlayer = new Player(name, Player.pickUnusedColor(database.playerDAO().getAllPlayerColors()));
                    newPlayer.playerID = (int) database.playerDAO().insertPlayer(newPlayer);

                    // Show a toast and notify the listener
                    Toast.makeText(context, name + " added", Toast.LENGTH_SHORT).show();
                    onPlayerAdded.onPlayerAdded(newPlayer);
                    dialog.dismiss();
                }));

        dialog.show();
    }
}