
package com.example.betterme;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "BetterMe.db";
    private static final int DATABASE_VERSION = 6;

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS users (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL, " +
                "email TEXT NOT NULL UNIQUE, " +
                "password TEXT NOT NULL)");

        createHabitsTable(db);
        createHistoryTable(db);
    }

    private void createHabitsTable(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS habits (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "user_email TEXT NOT NULL, " +
                "name TEXT NOT NULL, " +
                "category TEXT NOT NULL, " +
                "completed INTEGER DEFAULT 0, " +
                "reminder_time TEXT DEFAULT NULL, " +
                "target_value REAL DEFAULT 0, " +
                "target_unit TEXT DEFAULT NULL)");
    }

    private void createHistoryTable(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS habit_history (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "habit_id INTEGER NOT NULL, " +
                "completion_date TEXT NOT NULL, " +
                "UNIQUE(habit_id, completion_date))");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db,
                          int oldVersion, int newVersion) {

        if (oldVersion < 5) {
            addColumnIfMissing(
                    db, "reminder_time", "TEXT DEFAULT NULL");
        }

        if (oldVersion < 6) {
            addColumnIfMissing(
                    db, "target_value", "REAL DEFAULT 0");

            addColumnIfMissing(
                    db, "target_unit", "TEXT DEFAULT NULL");
        }

        createHabitsTable(db);
        createHistoryTable(db);
    }

    private void addColumnIfMissing(
            SQLiteDatabase db, String column, String type) {

        Cursor cursor = db.rawQuery(
                "PRAGMA table_info(habits)", null);

        boolean exists = false;

        while (cursor.moveToNext()) {
            if (column.equals(cursor.getString(1))) {
                exists = true;
                break;
            }
        }

        cursor.close();

        if (!exists) {
            db.execSQL("ALTER TABLE habits ADD COLUMN "
                    + column + " " + type);
        }
    }

    private String today() {
        return new SimpleDateFormat(
                "yyyy-MM-dd", Locale.ROOT).format(new Date());
    }

    private String hashPassword(String password) {
        try {
            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    password.getBytes(StandardCharsets.UTF_8));

            StringBuilder result = new StringBuilder();

            for (byte b : hash) {
                result.append(String.format("%02x", b & 0xff));
            }

            return result.toString();

        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    public boolean registerUser(String name, String email,
                                String password) {
        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("name", name.trim());
        values.put("email",
                email.trim().toLowerCase(Locale.ROOT));
        values.put("password", hashPassword(password));

        return db.insert("users", null, values) != -1;
    }

    public boolean checkUser(String email, String password) {
        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.query(
                "users",
                new String[]{"id"},
                "email = ? AND password = ?",
                new String[]{
                        email.trim().toLowerCase(Locale.ROOT),
                        hashPassword(password)
                },
                null, null, null);

        boolean exists = cursor.moveToFirst();
        cursor.close();

        return exists;
    }

    public String getUserName(String email) {
        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.query(
                "users",
                new String[]{"name"},
                "email = ?",
                new String[]{
                        email.trim().toLowerCase(Locale.ROOT)
                },
                null, null, null);

        String name = "";

        if (cursor.moveToFirst()) {
            name = cursor.getString(0);
        }

        cursor.close();
        return name;
    }

    public Cursor getHabits(String email) {
        SQLiteDatabase db = getReadableDatabase();

        String sql = "SELECT h.id, h.name, h.category, " +
                "CASE WHEN EXISTS (" +
                "SELECT 1 FROM habit_history hh " +
                "WHERE hh.habit_id = h.id " +
                "AND hh.completion_date = ?) " +
                "THEN 1 ELSE 0 END " +
                "FROM habits h WHERE h.user_email = ? " +
                "ORDER BY h.id DESC";

        return db.rawQuery(sql, new String[]{
                today(),
                email.trim().toLowerCase(Locale.ROOT)
        });
    }

    public boolean addHabit(String email, String name,
                            String category) {
        return addHabit(email, name, category, null);
    }

    public boolean addHabit(String email, String name,
                            String category, String reminderTime) {
        return addHabitAndGetId(
                email, name, category, reminderTime) != -1;
    }

    public long addHabitAndGetId(
            String email,
            String name,
            String category,
            String reminderTime) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("user_email",
                email.trim().toLowerCase(Locale.ROOT));
        values.put("name", name.trim());
        values.put("category", category);
        values.put("completed", 0);

        if (reminderTime == null || reminderTime.trim().isEmpty()) {
            values.putNull("reminder_time");
        } else {
            values.put("reminder_time", reminderTime);
        }

        values.put("target_value", 0);
        values.putNull("target_unit");

        return db.insert("habits", null, values);
    }

    // Save or update a habit target
    public boolean updateHabitTarget(
            int habitId, double targetValue, String targetUnit) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("target_value", targetValue);

        if (targetUnit == null || targetUnit.trim().isEmpty()) {
            values.putNull("target_unit");
        } else {
            values.put("target_unit", targetUnit.trim());
        }

        return db.update(
                "habits", values, "id = ?",
                new String[]{String.valueOf(habitId)}) > 0;
    }

    // Get target details of one habit
    public Cursor getHabitTarget(int habitId) {
        SQLiteDatabase db = getReadableDatabase();

        return db.rawQuery(
                "SELECT target_value, target_unit FROM habits " +
                        "WHERE id = ?",
                new String[]{String.valueOf(habitId)});
    }

    // Get all habits and targets of a user
    public Cursor getHabitsWithTargets(String email) {
        SQLiteDatabase db = getReadableDatabase();

        return db.rawQuery(
                "SELECT id, name, category, target_value, target_unit " +
                        "FROM habits WHERE user_email = ? " +
                        "ORDER BY id DESC",
                new String[]{
                        email.trim().toLowerCase(Locale.ROOT)
                });
    }

    public boolean updateHabitStatus(int habitId, int status) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();

        try {
            ContentValues values = new ContentValues();
            values.put("completed", status);

            db.update("habits", values, "id = ?",
                    new String[]{String.valueOf(habitId)});

            if (status == 1) {
                ContentValues history = new ContentValues();
                history.put("habit_id", habitId);
                history.put("completion_date", today());

                db.insertWithOnConflict(
                        "habit_history", null, history,
                        SQLiteDatabase.CONFLICT_IGNORE);
            } else {
                db.delete("habit_history",
                        "habit_id = ? AND completion_date = ?",
                        new String[]{
                                String.valueOf(habitId), today()
                        });
            }

            db.setTransactionSuccessful();
            return true;

        } finally {
            db.endTransaction();
        }
    }

    public int getHabitStreak(int habitId) {
        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT completion_date FROM habit_history " +
                        "WHERE habit_id = ? ORDER BY completion_date DESC",
                new String[]{String.valueOf(habitId)});

        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);

        SimpleDateFormat format =
                new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT);

        String expected = format.format(calendar.getTime());
        int streak = 0;

        if (cursor.moveToFirst()) {
            String latest = cursor.getString(0);

            if (!latest.equals(expected)) {
                calendar.add(Calendar.DAY_OF_YEAR, -1);
                expected = format.format(calendar.getTime());
            }

            do {
                String recorded = cursor.getString(0);

                if (!recorded.equals(expected)) {
                    break;
                }

                streak++;
                calendar.add(Calendar.DAY_OF_YEAR, -1);
                expected = format.format(calendar.getTime());

            } while (cursor.moveToNext());
        }

        cursor.close();
        return streak;
    }

    public Cursor getHabitHistory(int habitId) {
        SQLiteDatabase db = getReadableDatabase();

        return db.rawQuery(
                "SELECT completion_date FROM habit_history " +
                        "WHERE habit_id = ? ORDER BY completion_date DESC",
                new String[]{String.valueOf(habitId)});
    }

    public int getCompletedHabitsForDate(String date, String email) {
        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM habit_history hh " +
                        "INNER JOIN habits h ON h.id = hh.habit_id " +
                        "WHERE hh.completion_date = ? AND h.user_email = ?",
                new String[]{
                        date,
                        email.trim().toLowerCase(Locale.ROOT)
                });

        int count = 0;

        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }

        cursor.close();
        return count;
    }

    public boolean updateHabit(int habitId, String name,
                               String category) {
        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("name", name.trim());
        values.put("category", category);

        return db.update("habits", values, "id = ?",
                new String[]{String.valueOf(habitId)}) > 0;
    }

    public boolean deleteHabit(int habitId) {
        SQLiteDatabase db = getWritableDatabase();

        db.delete("habit_history", "habit_id = ?",
                new String[]{String.valueOf(habitId)});

        return db.delete("habits", "id = ?",
                new String[]{String.valueOf(habitId)}) > 0;
    }
}
