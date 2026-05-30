package com.example.finalaapplication.dbsql.dbHelper;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class DbHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "OnlineTests.db";
    private static final int DATABASE_VERSION = 1;

    private final Context context;

    // ==================== TABLE USERS ====================
    public static final String TABLE_USERS = "users";
    public static final String COLUMN_USER_ID = "id";
    public static final String COLUMN_USERNAME = "username";
    public static final String COLUMN_PASSWORD_HASH = "password_hash";
    public static final String COLUMN_CREATED_AT = "created_at";

    // ==================== TABLE TESTS ====================
    public static final String TABLE_TESTS = "tests";
    public static final String COLUMN_TEST_ID = "id";
    public static final String COLUMN_TEST_NAME = "name";
    public static final String COLUMN_TEST_DESC = "description";
    public static final String COLUMN_TEST_IMAGE = "image_link";
    public static final String COLUMN_TEST_CREATED_BY = "created_by";
    public static final String COLUMN_TEST_CREATED_AT = "created_at";

    // ==================== TABLE TASKS ====================
    public static final String TABLE_TASKS = "tasks";
    public static final String COLUMN_TASK_ID = "id";
    public static final String COLUMN_TASK_TEST_ID = "test_id";
    public static final String COLUMN_TASK_TEXT = "task_text";
    public static final String COLUMN_TASK_ANSWER = "answer";
    public static final String COLUMN_TASK_ORDER = "order_num";

    // ==================== TABLE TEST RESULTS ====================
    public static final String TABLE_RESULTS = "test_results";
    public static final String COLUMN_RESULT_ID = "id";
    public static final String COLUMN_RESULT_USER_ID = "user_id";
    public static final String COLUMN_RESULT_TEST_ID = "test_id";
    public static final String COLUMN_RESULT_SCORE = "score";
    public static final String COLUMN_RESULT_TOTAL = "total";
    public static final String COLUMN_RESULT_PERCENTAGE = "percentage";
    public static final String COLUMN_RESULT_COMPLETED_AT = "completed_at";

    public DbHelper(@Nullable Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
        this.context = context;
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Таблица пользователей
        db.execSQL("CREATE TABLE " + TABLE_USERS + " (" +
                COLUMN_USER_ID + " TEXT PRIMARY KEY, " +
                COLUMN_USERNAME + " TEXT UNIQUE NOT NULL, " +
                COLUMN_PASSWORD_HASH + " TEXT NOT NULL, " +
                COLUMN_CREATED_AT + " DATETIME DEFAULT CURRENT_TIMESTAMP)");

        // Таблица тестов
        db.execSQL("CREATE TABLE " + TABLE_TESTS + " (" +
                COLUMN_TEST_ID + " TEXT PRIMARY KEY, " +
                COLUMN_TEST_NAME + " TEXT NOT NULL, " +
                COLUMN_TEST_DESC + " TEXT, " +
                COLUMN_TEST_IMAGE + " INTEGER DEFAULT 0, " +
                COLUMN_TEST_CREATED_BY + " TEXT, " +
                COLUMN_TEST_CREATED_AT + " DATETIME DEFAULT CURRENT_TIMESTAMP, " +
                "FOREIGN KEY (" + COLUMN_TEST_CREATED_BY + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_USER_ID + ") ON DELETE SET NULL)");

        // Таблица заданий (вопросов) теста
        db.execSQL("CREATE TABLE " + TABLE_TASKS + " (" +
                COLUMN_TASK_ID + " TEXT PRIMARY KEY, " +
                COLUMN_TASK_TEST_ID + " TEXT NOT NULL, " +
                COLUMN_TASK_TEXT + " TEXT NOT NULL, " +
                COLUMN_TASK_ANSWER + " TEXT NOT NULL, " +
                COLUMN_TASK_ORDER + " INTEGER DEFAULT 0, " +
                "FOREIGN KEY (" + COLUMN_TASK_TEST_ID + ") REFERENCES " + TABLE_TESTS + "(" + COLUMN_TEST_ID + ") ON DELETE CASCADE)");

        // Таблица результатов прохождения тестов
        db.execSQL("CREATE TABLE " + TABLE_RESULTS + " (" +
                COLUMN_RESULT_ID + " TEXT PRIMARY KEY, " +
                COLUMN_RESULT_USER_ID + " TEXT NOT NULL, " +
                COLUMN_RESULT_TEST_ID + " TEXT NOT NULL, " +
                COLUMN_RESULT_SCORE + " INTEGER NOT NULL, " +
                COLUMN_RESULT_TOTAL + " INTEGER NOT NULL, " +
                COLUMN_RESULT_PERCENTAGE + " REAL NOT NULL, " +
                COLUMN_RESULT_COMPLETED_AT + " DATETIME DEFAULT CURRENT_TIMESTAMP, " +
                "FOREIGN KEY (" + COLUMN_RESULT_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_USER_ID + ") ON DELETE CASCADE, " +
                "FOREIGN KEY (" + COLUMN_RESULT_TEST_ID + ") REFERENCES " + TABLE_TESTS + "(" + COLUMN_TEST_ID + ") ON DELETE CASCADE)");

        // Индексы
        db.execSQL("CREATE INDEX idx_tasks_test_id ON " + TABLE_TASKS + "(" + COLUMN_TASK_TEST_ID + ")");
        db.execSQL("CREATE INDEX idx_results_user_id ON " + TABLE_RESULTS + "(" + COLUMN_RESULT_USER_ID + ")");
        db.execSQL("CREATE INDEX idx_results_test_id ON " + TABLE_RESULTS + "(" + COLUMN_RESULT_TEST_ID + ")");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_RESULTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TASKS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TESTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    // ==================== CRUD: USERS ====================


    public long addUser(String username, String passwordHash) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USER_ID, UUID.randomUUID().toString());
        values.put(COLUMN_USERNAME, username);
        values.put(COLUMN_PASSWORD_HASH, passwordHash);
        return db.insertWithOnConflict(TABLE_USERS, null, values, SQLiteDatabase.CONFLICT_IGNORE);
    }

    public boolean userExists(String username) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, new String[]{COLUMN_USER_ID},
                COLUMN_USERNAME + " = ?", new String[]{username},
                null, null, null);
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    public String getUserId(String username) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, new String[]{COLUMN_USER_ID},
                COLUMN_USERNAME + " = ?", new String[]{username},
                null, null, null);
        String id = null;
        if (cursor.moveToFirst()) {
            id = cursor.getString(0);
        }
        cursor.close();
        return id;
    }

    public String getUserPasswordHash(String username) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, new String[]{COLUMN_PASSWORD_HASH},
                COLUMN_USERNAME + " = ?", new String[]{username},
                null, null, null);
        String hash = null;
        if (cursor.moveToFirst()) {
            hash = cursor.getString(0);
        }
        cursor.close();
        return hash;
    }

    // ==================== CRUD: TESTS ====================

    public long addTest(String name, String description, int imageLink, String createdByUserId) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_TEST_ID, UUID.randomUUID().toString());
        values.put(COLUMN_TEST_NAME, name);
        values.put(COLUMN_TEST_DESC, description);
        values.put(COLUMN_TEST_IMAGE, imageLink);
        values.put(COLUMN_TEST_CREATED_BY, createdByUserId);
        return db.insert(TABLE_TESTS, null, values);
    }

    public long addTestWithId(String id, String name, String description, int imageLink) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_TEST_ID, id);
        values.put(COLUMN_TEST_NAME, name);
        values.put(COLUMN_TEST_DESC, description);
        values.put(COLUMN_TEST_IMAGE, imageLink);
        return db.insertWithOnConflict(TABLE_TESTS, null, values, SQLiteDatabase.CONFLICT_IGNORE);
    }

    public Cursor getAllTests() {
        SQLiteDatabase db = getReadableDatabase();
        return db.query(TABLE_TESTS, null, null, null, null, null, COLUMN_TEST_CREATED_AT + " DESC");
    }

    public Cursor getTestById(String testId) {
        SQLiteDatabase db = getReadableDatabase();
        return db.query(TABLE_TESTS, null, COLUMN_TEST_ID + " = ?", new String[]{testId}, null, null, null);
    }

    public String getTestIdByName(String testName) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE_TESTS, new String[]{COLUMN_TEST_ID},
                COLUMN_TEST_NAME + " = ?", new String[]{testName}, null, null, null);
        String id = null;
        if (c.moveToFirst()) id = c.getString(0);
        c.close();
        return id;
    }

    // ==================== CRUD: TASKS ====================

    public long addTask(String testId, String taskText, String answer, int orderNum) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_TASK_ID, UUID.randomUUID().toString());
        values.put(COLUMN_TASK_TEST_ID, testId);
        values.put(COLUMN_TASK_TEXT, taskText);
        values.put(COLUMN_TASK_ANSWER, answer);
        values.put(COLUMN_TASK_ORDER, orderNum);
        return db.insert(TABLE_TASKS, null, values);
    }

    public Cursor getTasksByTestId(String testId) {
        SQLiteDatabase db = getReadableDatabase();
        return db.query(TABLE_TASKS, null,
                COLUMN_TASK_TEST_ID + " = ?", new String[]{testId},
                null, null, COLUMN_TASK_ORDER + " ASC");
    }

    public List<String> getTaskAnswersByTestId(String testId) {
        List<String> answers = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE_TASKS, new String[]{COLUMN_TASK_ANSWER},
                COLUMN_TASK_TEST_ID + " = ?", new String[]{testId},
                null, null, COLUMN_TASK_ORDER + " ASC");
        while (c.moveToNext()) {
            answers.add(c.getString(0));
        }
        c.close();
        return answers;
    }

    public int getTaskCountByTestId(String testId) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_TASKS + " WHERE " + COLUMN_TASK_TEST_ID + " = ?",
                new String[]{testId});
        int count = 0;
        if (c.moveToFirst()) count = c.getInt(0);
        c.close();
        return count;
    }

    // ==================== CRUD: TEST RESULTS ====================

    public long addTestResult(String userId, String testId, int score, int total) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_RESULT_ID, UUID.randomUUID().toString());
        values.put(COLUMN_RESULT_USER_ID, userId);
        values.put(COLUMN_RESULT_TEST_ID, testId);
        values.put(COLUMN_RESULT_SCORE, score);
        values.put(COLUMN_RESULT_TOTAL, total);
        values.put(COLUMN_RESULT_PERCENTAGE, total > 0 ? (double) score / total * 100 : 0);
        return db.insert(TABLE_RESULTS, null, values);
    }

    public Cursor getResultsByUserId(String userId) {
        SQLiteDatabase db = getReadableDatabase();
        return db.rawQuery(
                "SELECT r.id, r.score, r.total, r.percentage, r.completed_at, " +
                "t.name AS test_name, t.description AS test_description " +
                "FROM " + TABLE_RESULTS + " r " +
                "JOIN " + TABLE_TESTS + " t ON r.test_id = t.id " +
                "WHERE r.user_id = ? " +
                "ORDER BY r.completed_at DESC",
                new String[]{userId});
    }

    public Cursor getResultsByTestId(String testId) {
        SQLiteDatabase db = getReadableDatabase();
        return db.rawQuery(
                "SELECT r.id, r.score, r.total, r.percentage, r.completed_at, " +
                "u.username " +
                "FROM " + TABLE_RESULTS + " r " +
                "JOIN " + TABLE_USERS + " u ON r.user_id = u.id " +
                "WHERE r.test_id = ? " +
                "ORDER BY r.percentage DESC",
                new String[]{testId});
    }

    public double getAveragePercentageForTest(String testId) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT AVG(percentage) FROM " + TABLE_RESULTS + " WHERE " + COLUMN_RESULT_TEST_ID + " = ?",
                new String[]{testId});
        double avg = 0;
        if (c.moveToFirst()) avg = c.getDouble(0);
        c.close();
        return avg;
    }

    public int getResultsCountByUserId(String userId) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_RESULTS + " WHERE " + COLUMN_RESULT_USER_ID + " = ?",
                new String[]{userId});
        int count = 0;
        if (c.moveToFirst()) count = c.getInt(0);
        c.close();
        return count;
    }



    public void clearAllData() {
        SQLiteDatabase db = getWritableDatabase();
        db.execSQL("DELETE FROM " + TABLE_RESULTS);
        db.execSQL("DELETE FROM " + TABLE_TASKS);
        db.execSQL("DELETE FROM " + TABLE_TESTS);
        db.execSQL("DELETE FROM " + TABLE_USERS);
    }
}
