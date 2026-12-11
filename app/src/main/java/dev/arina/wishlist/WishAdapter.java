package dev.arina.wishlist;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;

import java.io.File;
import java.util.ArrayList;
import java.util.Locale;

public class WishAdapter extends ArrayAdapter<Wish> {

    private final DatabaseHelper database;
    private final Runnable onChanged;

    public WishAdapter(Context context,
                       ArrayList<Wish> wishes,
                       DatabaseHelper database,
                       Runnable onChanged) {

        super(context, 0, wishes);

        this.database = database;
        this.onChanged = onChanged;
    }

    @Override
    public View getView(int position,
                        View convertView,
                        ViewGroup parent) {

        Wish wish = getItem(position);

        if (convertView == null) {
            convertView = LayoutInflater.from(getContext())
                    .inflate(R.layout.item_wish, parent, false);
        }

        ImageView ivWish =
                convertView.findViewById(R.id.ivWish);

        TextView tvName =
                convertView.findViewById(R.id.tvName);

        TextView tvDescription =
                convertView.findViewById(R.id.tvDescription);

        TextView tvOccasion =
                convertView.findViewById(R.id.tvOccasion);

        TextView tvPrice =
                convertView.findViewById(R.id.tvPrice);

        ImageButton btnDelete =
                convertView.findViewById(R.id.btnDelete);

        if (wish == null) {
            return convertView;
        }

        tvName.setText(wish.getName());
        tvDescription.setText(wish.getDescription());
        tvOccasion.setText(wish.getOccasion());

        tvPrice.setText(String.format(
                Locale.US,
                "%.2f ₴",
                wish.getPrice() / 100.0
        ));

        // Default image
        ivWish.setImageResource(
                android.R.drawable.ic_menu_gallery
        );

        // Load saved image
        String imagePath = wish.getImagePath();

        if (imagePath != null && !imagePath.isEmpty()) {

            File file = new File(imagePath);

            if (file.exists()) {

                BitmapFactory.Options options =
                        new BitmapFactory.Options();

                options.inSampleSize = 4;

                Bitmap bitmap = BitmapFactory.decodeFile(
                        imagePath, options
                );

                if (bitmap != null) {
                    ivWish.setImageBitmap(bitmap);
                }
            }
        }

        // Delete wish
        btnDelete.setOnClickListener(v -> {

            new AlertDialog.Builder(getContext())
                    .setTitle("Delete wish?")
                    .setMessage(
                            "Do you want to delete "
                                    + wish.getName() + "?"
                    )
                    .setNegativeButton("Cancel", null)
                    .setPositiveButton("Delete", (dialog, which) -> {

                        database.deleteWish(wish.getId());

                        if (imagePath != null
                                && !imagePath.isEmpty()) {

                            new File(imagePath).delete();
                        }

                        onChanged.run();
                    })
                    .show();
        });

        return convertView;
    }
}