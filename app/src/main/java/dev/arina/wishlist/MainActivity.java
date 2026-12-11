package dev.arina.wishlist;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.Locale;
import android.content.Intent;
import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

public class MainActivity extends AppCompatActivity {

    private DatabaseHelper database;

    private ListView listWishes;
    private TextView tvTotalPrice;
    private TextView tvWishCount;
    private TextView tvEmpty;
    private Button btnAddWish;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main);

        int padding = (int) (
                20 * getResources().getDisplayMetrics().density
        );

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main),
                (v, insets) -> {

                    Insets bars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );

                    v.setPadding(
                            padding + bars.left,
                            padding + bars.top,
                            padding + bars.right,
                            padding + bars.bottom
                    );

                    return insets;
                }
        );

        database = new DatabaseHelper(this);

        listWishes = findViewById(R.id.listWishes);
        tvTotalPrice = findViewById(R.id.tvTotalPrice);
        tvWishCount = findViewById(R.id.tvWishCount);
        tvEmpty = findViewById(R.id.tvEmpty);
        btnAddWish = findViewById(R.id.btnAddWish);

        listWishes.setEmptyView(tvEmpty);

        btnAddWish.setOnClickListener(v -> {

            Intent intent = new Intent(
                    MainActivity.this,
                    AddWishActivity.class
            );

            startActivity(intent);
        });
        Button btnReminder = findViewById(R.id.btnReminder);

        btnReminder.setOnClickListener(v -> {

            if (Build.VERSION.SDK_INT >= 33 &&
                    checkSelfPermission(
                            Manifest.permission.POST_NOTIFICATIONS
                    ) != PackageManager.PERMISSION_GRANTED) {

                requestPermissions(
                        new String[]{
                                Manifest.permission.POST_NOTIFICATIONS
                        },
                        101
                );

                return;
            }

            Intent intent = new Intent(
                    MainActivity.this,
                    ReminderService.class
            );

            startForegroundService(intent);

            Toast.makeText(
                    this,
                    "Reminder in 15 seconds",
                    Toast.LENGTH_SHORT
            ).show();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();

        loadWishes();
    }

    private void loadWishes() {

        ArrayList<Wish> wishes = database.getAllWishes();

        WishAdapter adapter = new WishAdapter(
                this,
                wishes,
                database,
                this::loadWishes
        );

        listWishes.setAdapter(adapter);

        tvWishCount.setText(wishes.size() + " wishes");

        long totalPrice = database.getTotalPrice();

        tvTotalPrice.setText(String.format(
                Locale.US,
                "%.2f ₴",
                totalPrice / 100.0
        ));
    }

    @Override
    protected void onDestroy() {
        database.close();
        super.onDestroy();
    }
}