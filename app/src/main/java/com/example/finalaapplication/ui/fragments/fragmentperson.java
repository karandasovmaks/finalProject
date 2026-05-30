package com.example.finalaapplication.ui.fragments;

import android.database.Cursor;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.example.finalaapplication.R;
import com.example.finalaapplication.dbsql.dbHelper.DbHelper;
import com.example.finalaapplication.dbsql.dbHelper.DbManager;


public class fragmentperson extends Fragment {

    private TextView tvlog;
    private TextView tvteach;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        DbHelper db = DbManager.getInstance(getContext()).getDbHelper();
        //tvlog =

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_fragmentperson, container, false);
    }
}