package com.example.finalaapplication.ui.fragments;

import android.database.Cursor;
import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.example.finalaapplication.R;
import com.example.finalaapplication.dbsql.dbHelper.DbHelper;
import com.example.finalaapplication.dbsql.dbHelper.DbManager;
import com.example.finalaapplication.ui.Adapters.Popular_tests_Adapter;
import com.example.finalaapplication.ui.view_part_example.Task;
import com.example.finalaapplication.ui.view_part_example.Test_example;

import java.util.ArrayList;
import java.util.List;

public class PopularTests extends Fragment {
    private RecyclerView recyclerView;
    private Fragment fragment;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_popular_tests, container, false);
        recyclerView = view.findViewById(R.id.recyclerView1);

        DbHelper db = DbManager.getInstance(getContext()).getDbHelper();
        db.seedTestData();

        List<Test_example> list = new ArrayList<>();
        Cursor cursor = db.getAllTests();
        while (cursor.moveToNext()) {
            String testId = cursor.getString(cursor.getColumnIndexOrThrow(DbHelper.COLUMN_TEST_ID));
            String name = cursor.getString(cursor.getColumnIndexOrThrow(DbHelper.COLUMN_TEST_NAME));
            String desc = cursor.getString(cursor.getColumnIndexOrThrow(DbHelper.COLUMN_TEST_DESC));
            int image = cursor.getInt(cursor.getColumnIndexOrThrow(DbHelper.COLUMN_TEST_IMAGE));

            List<Task> tasks = new ArrayList<>();
            Cursor taskCursor = db.getTasksByTestId(testId);
            while (taskCursor.moveToNext()) {
                String taskText = taskCursor.getString(taskCursor.getColumnIndexOrThrow(DbHelper.COLUMN_TASK_TEXT));
                String answer = taskCursor.getString(taskCursor.getColumnIndexOrThrow(DbHelper.COLUMN_TASK_ANSWER));
                tasks.add(new Task(taskText, answer));
            }
            taskCursor.close();

            list.add(new Test_example(testId, name, desc, image, tasks));
        }
        cursor.close();

        Popular_tests_Adapter adapter = new Popular_tests_Adapter(getContext(), this, list);
        recyclerView.setAdapter(adapter);
        return view;
    }
}
