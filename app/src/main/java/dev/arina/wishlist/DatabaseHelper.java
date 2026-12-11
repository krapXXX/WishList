package dev.arina.wishlist;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "wishlist.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_NAME = "wishes";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        String sql = "CREATE TABLE " + TABLE_NAME + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL, " +
                "description TEXT, " +
                "price INTEGER NOT NULL, " +
                "image_path TEXT, " +
                "occasion TEXT)";

        db.execSQL(sql);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db,
                          int oldVersion, int newVersion) {
        // Міграції додамо при зміні структури БД.
    }

    public long addWish(Wish wish) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("name", wish.getName());
        values.put("description", wish.getDescription());
        values.put("price", wish.getPrice());
        values.put("image_path", wish.getImagePath());
        values.put("occasion", wish.getOccasion());

        return db.insert(TABLE_NAME, null, values);
    }

    public ArrayList<Wish> getAllWishes() {

        ArrayList<Wish> wishes = new ArrayList<>();

        SQLiteDatabase db = getReadableDatabase();

        try (Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_NAME +
                        " ORDER BY id DESC", null)) {

            while (cursor.moveToNext()) {

                Wish wish = new Wish(
                        cursor.getInt(
                                cursor.getColumnIndexOrThrow("id")),
                        cursor.getString(
                                cursor.getColumnIndexOrThrow("name")),
                        cursor.getString(
                                cursor.getColumnIndexOrThrow("description")),
                        cursor.getLong(
                                cursor.getColumnIndexOrThrow("price")),
                        cursor.getString(
                                cursor.getColumnIndexOrThrow("image_path")),
                        cursor.getString(
                                cursor.getColumnIndexOrThrow("occasion"))
                );

                wishes.add(wish);
            }
        }

        return wishes;
    }

    public void deleteWish(int id) {

        SQLiteDatabase db = getWritableDatabase();

        db.delete(
                TABLE_NAME,
                "id = ?",
                new String[]{String.valueOf(id)}
        );
    }

    public long getTotalPrice() {

        SQLiteDatabase db = getReadableDatabase();

        try (Cursor cursor = db.rawQuery(
                "SELECT SUM(price) FROM " + TABLE_NAME,
                null)) {

            if (cursor.moveToFirst()) {
                return cursor.getLong(0);
            }
        }

        return 0;
    }
}