package com.example.logboard;

import android.app.Activity;
import android.app.AlertDialog;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

public class PauseMenu {

    // Show the pause menu
    public static void show(Activity activity, Round round){
        LogBoardDatabase database = LogBoardDatabase.getInstance(activity);
        String[] options = {"Resume", "Save and Quit", "Leave Game"};

        // Show the pause menu with the options and listeners
        new AlertDialog.Builder(activity).setTitle("Game Paused").setItems(options, (dialog, selectedIndex) -> {
                    if(selectedIndex == 1){
                        showSaveDialog(activity, database, round);
                    }
                    else if(selectedIndex == 2){
                        confirmLeave(activity, database, round);
                    }
                }).show();
    }

    // Show the save dialog and save the game
    private static void showSaveDialog(Activity activity, LogBoardDatabase database, Round round){
        View dialogView = LayoutInflater.from(activity).inflate(R.layout.games_dialog_name, null);
        EditText etGameName = dialogView.findViewById(R.id.etGameName);
        etGameName.setText(round.roundName);
        etGameName.setSelection(etGameName.getText().length());

        // Show the dialog and set the listener for the positive button
        AlertDialog dialog = new AlertDialog.Builder(activity).setTitle("Save Game").setView(dialogView)
                .setPositiveButton("Save", null).setNegativeButton("Cancel", null).create();

        // Set the listener for the positive button
        dialog.setOnShowListener(shownDialog ->
                dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(clickedView -> {
                    String name = etGameName.getText().toString().trim();

                    if(name.isEmpty()){
                        etGameName.setError("Please enter a name");
                        return;
                    }

                    // Save the game and dismiss the dialog
                    round.roundName = name;
                    database.roundDAO().updateRound(round);
                    Toast.makeText(activity, "\"" + name + "\" saved", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                    activity.finish();
                }));

        dialog.show();
    }

    // Confirm leaving the game
    private static void confirmLeave(Activity activity, LogBoardDatabase database, Round round){
        // Show the dialog and set the listener for the positive button
        new AlertDialog.Builder(activity).setTitle("Leave game?").setMessage("This game will be deleted and won't count toward anyone's stats.")
                .setPositiveButton("Leave", (dialog, which) -> {
                    database.roundDAO().deleteRound(round);
                    Toast.makeText(activity, "Game deleted", Toast.LENGTH_SHORT).show();
                    activity.finish();
                }).setNegativeButton("Cancel", null).show();
    }
}
