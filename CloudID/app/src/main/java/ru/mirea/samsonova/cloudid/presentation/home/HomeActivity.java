package ru.mirea.samsonova.cloudid.presentation.home;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.navigation.NavController;
import androidx.navigation.NavDestination;
import androidx.navigation.NavOptions;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import ru.mirea.samsonova.cloudid.R;

public class HomeActivity extends AppCompatActivity {
    private BottomNavigationView bottomNav;
    private NavController navController;
    private boolean cardOpen;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home);
        bottomNav = findViewById(R.id.bottomNav);

        View container = findViewById(R.id.fragmentContainer);
        // Отключаем встроенный bottom-inset padding у Material BottomNavigationView,
        // т.к. отступ от системной панели уже задаётся через bottomMargin.
        ViewCompat.setOnApplyWindowInsetsListener(bottomNav, (view, insets) -> {
            view.setPadding(0, 0, 0, 0);
            return insets;
        });
        ViewCompat.setOnApplyWindowInsetsListener(container, (view, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(0, cardOpen ? 0 : bars.top, 0, 0);
            bottomNav.setVisibility(cardOpen ? View.GONE : View.VISIBLE);
            ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) bottomNav.getLayoutParams();
            params.bottomMargin = bars.bottom + dp(14);
            bottomNav.setLayoutParams(params);
            return insets;
        });

        NavHostFragment host = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.fragmentContainer);
        navController = host.getNavController();
        NavigationUI.setupWithNavController(bottomNav, navController);
        bottomNav.setOnItemSelectedListener(this::onTabSelected);
        navController.addOnDestinationChangedListener((controller, destination, arguments) -> {
            int id = destination.getId();
            cardOpen = id == R.id.detailsFragment;
            applyChrome();
            MenuItem item = bottomNav.getMenu().findItem(id);
            if (item != null) {
                item.setChecked(true);
            }
        });
    }

    private boolean onTabSelected(MenuItem item) {
        int destination = item.getItemId();
        NavDestination current = navController.getCurrentDestination();
        if (current != null && current.getId() == destination) {
            return true;
        }
        NavOptions options = new NavOptions.Builder()
                .setLaunchSingleTop(true)
                .setRestoreState(true)
                .setPopUpTo(navController.getGraph().getStartDestinationId(), false, true)
                .setEnterAnim(R.anim.screen_in)
                .setExitAnim(R.anim.screen_out)
                .setPopEnterAnim(R.anim.screen_in)
                .setPopExitAnim(R.anim.screen_out)
                .build();
        navController.navigate(destination, null, options);
        return true;
    }

    private void applyChrome() {
        View container = findViewById(R.id.fragmentContainer);
        bottomNav.setVisibility(cardOpen ? View.GONE : View.VISIBLE);
        if (cardOpen) {
            container.setPadding(0, 0, 0, 0);
        } else {
            ViewCompat.requestApplyInsets(container);
        }
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
