package com.example.databasedemo;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

public class DatabaseHelper extends SQLiteOpenHelper {

    // Название бд для памяти телефона
    private static final String DATABASE_NAME = "KeyValueDB.db";
    private static final int DATABASE_VERSION = 1;
    private static final String TABLE_NAME = "key_value_store";
    private static final String COLUMN_KEY = "key";
    private static final String COLUMN_VALUE = "value";

    private static final String CREATE_TABLE =
            "CREATE TABLE " + TABLE_NAME + " (" +
                    COLUMN_KEY + " TEXT PRIMARY KEY, " +
                    COLUMN_VALUE + " TEXT NOT NULL);";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }

    public boolean insertData(String key, String value) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues contentValues = new ContentValues();
        contentValues.put(COLUMN_KEY, key);
        contentValues.put(COLUMN_VALUE, value);

        long result = db.insert(TABLE_NAME, null, contentValues);
        db.close();
        return result != -1;
    }

    public String getValue(String key) {
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT " + COLUMN_VALUE +
                " FROM " + TABLE_NAME +
                " WHERE " + COLUMN_KEY + " = ?";

        Cursor cursor = db.rawQuery(query, new String[]{key});

        String value = null;
        if (cursor.moveToFirst()) {
            value = cursor.getString(0);
        }

        cursor.close();
        db.close();

        return value;
    }

    public boolean isKeyExists(String key) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT COUNT(*) FROM " + TABLE_NAME +
                " WHERE " + COLUMN_KEY + " = ?";

        Cursor cursor = db.rawQuery(query, new String[]{key});

        boolean exists = false;
        if (cursor.moveToFirst()) {
            int count = cursor.getInt(0);
            exists = count > 0;
        }

        cursor.close();
        db.close();

        return exists;
    }

    public boolean updateData(String key, String newValue) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues contentValues = new ContentValues();
        contentValues.put(COLUMN_VALUE, newValue);

        int rowsAffected = db.update(TABLE_NAME, contentValues,
                COLUMN_KEY + " = ?", new String[]{key});

        db.close();

        return rowsAffected > 0;
    }


    public boolean deleteData(String key) {
        SQLiteDatabase db = this.getWritableDatabase();

        int rowsDeleted = db.delete(TABLE_NAME,
                COLUMN_KEY + " = ?", new String[]{key});

        db.close();

        return rowsDeleted > 0;
    }
}