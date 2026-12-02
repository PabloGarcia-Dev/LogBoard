package com.example.logboard;

import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.navigation.NavigationBarView;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // Helps with the bars going all the way down
        View rootView = findViewById(R.id.main);
        View headerBand = findViewById(R.id.viewHeaderBand);
        View fragmentContainer = findViewById(R.id.fragment_container);
        View navigationBar = findViewById(R.id.navigation_bar);
        View sideBand = findViewById(R.id.viewSideBand);   // only exists in the landscape layout

        int bandHeight = getResources().getDimensionPixelSize(R.dimen.header_band_height);

        ViewCompat.setOnApplyWindowInsetsListener(rootView, (view, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());

            if(headerBand != null){
                ViewGroup.LayoutParams bandParams = headerBand.getLayoutParams();
                bandParams.height = bandHeight + systemBars.top;
                headerBand.setLayoutParams(bandParams);
            }

            if (sideBand != null) {
                int minimumBandWidth = (int) (80 * getResources().getDisplayMetrics().density);
                ViewGroup.LayoutParams sideBandParams = sideBand.getLayoutParams();
                sideBandParams.width = Math.max(systemBars.right, minimumBandWidth);
                sideBand.setLayoutParams(sideBandParams);
                fragmentContainer.setPadding(0, systemBars.top, 0, 0);
            }
            else{
                fragmentContainer.setPadding(systemBars.left, 0, systemBars.right, 0);
            }

            navigationBar.setPadding(systemBars.left, navigationBar.getPaddingTop(), navigationBar.getPaddingRight(), navigationBar.getPaddingBottom());

            return insets;
        });

        LogBoardDatabase.getInstance(this);   // opens the database and seeds games on first launch

        // set up navigation (bottom bar in portrait, side rail in landscape)
        if (savedInstanceState == null) showFragment(new GamesFragment());

        NavigationBarView navigationBarView = findViewById(R.id.navigation_bar);
        navigationBarView.setOnItemSelectedListener(menuItem -> {
            int itemId = menuItem.getItemId();
            if(itemId == R.id.nav_games){
                showFragment(new GamesFragment());
            }
            else if(itemId == R.id.nav_players){
                showFragment(new PlayersFragment());
            }
            else if(itemId == R.id.nav_instructions){
                showFragment(new InstructionsFragment());
            }

            return true;
        });
    }

    // helper function to show a fragment in the container
    private void showFragment(Fragment fragment) {
        getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container, fragment).commit();
    }
}