package com.example.finalaapplication.dbsql.dbHelper;

import android.content.Context;

public class DbManager {
    private static DbHelper dbHelper;
    private static DbManager instance;

    private DbManager(Context context) {
        dbHelper = new DbHelper(context.getApplicationContext());
    }

    public static synchronized DbManager getInstance(Context context) {
        if (instance == null) {
            instance = new DbManager(context);
        }
        return instance;
    }

    public static DbHelper getDbHelper() {
        return dbHelper;
    }
}
