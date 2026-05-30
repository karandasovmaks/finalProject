package com.example.finalaapplication.ui.fragments;

import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.appcompat.widget.AppCompatButton;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import com.example.finalaapplication.R;
import com.example.finalaapplication.dbsql.dbHelper.DbManager;

public class Test_Result extends Fragment {

    private AppCompatButton appCompatButton;
    private TextView tv;
    private String percentage;
    private String testId;
    private int score;
    private int total;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            percentage = getArguments().getString("score");
            testId = getArguments().getString("test_id");
            score = getArguments().getInt("score_raw", 0);
            total = getArguments().getInt("total_raw", 0);
            percentage += "%";
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_test__result, container, false);
        tv = view.findViewById(R.id.textView6);
        appCompatButton = view.findViewById(R.id.exit_testbutton);
        tv.setText(percentage);

        saveTestResult();

        appCompatButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Navigation.findNavController(v).navigate(R.id.action_test_Result_to_popularTests2);
            }
        });
        return view;
    }

    private void saveTestResult() {
        SharedPreferences prefs = getContext().getSharedPreferences("user_prefs", getContext().MODE_PRIVATE);
        String userId = prefs.getString("user_id", null);

        if (userId == null || testId == null) return;

        long result = DbManager.getInstance(getContext()).getDbHelper()
                .addTestResult(userId, testId, score, total);

        if (result != -1) {
            Toast.makeText(getContext(), "Результат сохранён!", Toast.LENGTH_SHORT).show();
        }
    }
}
