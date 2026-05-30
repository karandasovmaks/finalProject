package com.example.finalaapplication.ui.screens;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.finalaapplication.R;

public class Activity_second extends AppCompatActivity {

    Intent intent = getIntent();
    public final String userid = intent.getStringExtra("userid");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_second);

    }
}

