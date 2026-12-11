package dev.arina.wishlist;

import android.net.Uri;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.UUID;

public class AddWishActivity extends AppCompatActivity {

    private EditText etName;
    private EditText etDescription;
    private EditText etPrice;

    private ImageView ivPreview;
    private Spinner spinnerOccasion;

    private Uri selectedImageUri;

    private DatabaseHelper database;

    private final ActivityResultLauncher<String> imagePicker =
            registerForActivityResult(
                    new ActivityResultContracts.GetContent(),
                    uri -> {

                        if (uri != null) {
                            selectedImageUri = uri;
                            ivPreview.setImageURI(uri);
                        }
                    }
            );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_add_wish);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.addWishRoot),
                (v, insets) -> {

                    Insets bars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );

                    v.setPadding(
                            bars.left,
                            bars.top,
                            bars.right,
                            bars.bottom
                    );

                    return insets;
                }
        );

        database = new DatabaseHelper(this);

        etName = findViewById(R.id.etName);
        etDescription = findViewById(R.id.etDescription);
        etPrice = findViewById(R.id.etPrice);

        ivPreview = findViewById(R.id.ivPreview);
        spinnerOccasion = findViewById(R.id.spinnerOccasion);

        Button btnSelectImage =
                findViewById(R.id.btnSelectImage);

        Button btnSave =
                findViewById(R.id.btnSave);

        Button btnCancel =
                findViewById(R.id.btnCancel);

        String[] occasions = {
                "Birthday",
                "New Year",
                "Christmas",
                "Valentine's Day",
                "Other"
        };

        ArrayAdapter<String> occasionAdapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        occasions
                );

        occasionAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerOccasion.setAdapter(occasionAdapter);

        btnSelectImage.setOnClickListener(v -> {
            imagePicker.launch("image/*");
        });

        btnSave.setOnClickListener(v -> {
            saveWish();
        });

        btnCancel.setOnClickListener(v -> {
            finish();
        });
    }

    private void saveWish() {

        String name = etName.getText()
                .toString().trim();

        String description = etDescription.getText()
                .toString().trim();

        String priceText = etPrice.getText()
                .toString().trim().replace(",", ".");

        String occasion = spinnerOccasion
                .getSelectedItem().toString();

        if (name.isEmpty()) {
            etName.setError("Enter wish name");
            return;
        }

        if (priceText.isEmpty()) {
            etPrice.setError("Enter price");
            return;
        }

        long price;

        try {

            price = new BigDecimal(priceText)
                    .movePointRight(2)
                    .longValueExact();

            if (price < 0) {
                etPrice.setError("Invalid price");
                return;
            }

        } catch (NumberFormatException | ArithmeticException e) {

            etPrice.setError("Invalid price");
            return;
        }

        String imagePath = "";

        if (selectedImageUri != null) {

            try {
                imagePath = saveImage(selectedImageUri);

            } catch (IOException e) {

                Toast.makeText(
                        this,
                        "Failed to save image",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }
        }

        Wish wish = new Wish(
                0,
                name,
                description,
                price,
                imagePath,
                occasion
        );

        long result = database.addWish(wish);

        if (result != -1) {

            Toast.makeText(
                    this,
                    "Wish added!",
                    Toast.LENGTH_SHORT
            ).show();

            finish();

        } else {

            if (!imagePath.isEmpty()) {
                new File(imagePath).delete();
            }

            Toast.makeText(
                    this,
                    "Failed to save wish",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    private String saveImage(Uri uri) throws IOException {

        File directory = new File(
                getFilesDir(),
                "wish_images"
        );

        if (!directory.exists() && !directory.mkdirs()) {
            throw new IOException("Cannot create directory");
        }

        File file = new File(
                directory,
                UUID.randomUUID().toString() + ".img"
        );

        try (
                InputStream inputStream =
                        getContentResolver().openInputStream(uri);

                FileOutputStream outputStream =
                        new FileOutputStream(file)
        ) {

            if (inputStream == null) {
                throw new IOException("Cannot open image");
            }

            byte[] buffer = new byte[4096];

            int length;

            while ((length = inputStream.read(buffer)) != -1) {

                outputStream.write(buffer, 0, length);
            }

        } catch (IOException e) {

            file.delete();
            throw e;
        }

        return file.getAbsolutePath();
    }

    @Override
    protected void onDestroy() {

        database.close();

        super.onDestroy();
    }
}