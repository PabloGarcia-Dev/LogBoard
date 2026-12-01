package com.example.logboard;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class InstructionsFragment extends Fragment {

    private static final String KEY_EXPANDED_IDS = "expandedGameIds";
    private final Set<Integer> expandedGameIds = new HashSet<>();

    public InstructionsFragment() {
        super(R.layout.instructions_tab);
    }

    // Fragment lifecycle methods
    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if(savedInstanceState != null){
            ArrayList<Integer> savedIds = savedInstanceState.getIntegerArrayList(KEY_EXPANDED_IDS);

            if(savedIds != null) expandedGameIds.addAll(savedIds); // Restore expanded game IDs
        }

        List<Game> games = LogBoardDatabase.getInstance(requireContext()).gameDAO().getAllGames();
        RecyclerView rvInstructions = view.findViewById(R.id.rvInstructions);

        // Set up RecyclerView
        rvInstructions.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvInstructions.setAdapter(new InstructionsAdapter(games, expandedGameIds));
    }

    // Save expanded game IDs
    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putIntegerArrayList(KEY_EXPANDED_IDS, new ArrayList<>(expandedGameIds));
    }
}