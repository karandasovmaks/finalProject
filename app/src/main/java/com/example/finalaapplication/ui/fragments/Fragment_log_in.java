package com.example.finalaapplication.ui.fragments;

import android.content.Intent;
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
import com.example.finalaapplication.ui.screens.Activity_second;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;

public class Fragment_log_in extends Fragment {

    private MaterialAutoCompleteTextView loginInput, passwordInput;
    private AppCompatButton loginButton;
    private TextView noAccountText;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_log_in, container, false);

        loginInput = view.findViewById(R.id.loginInput);
        passwordInput = view.findViewById(R.id.passwordInput);
        loginButton = view.findViewById(R.id.loginButton);
        noAccountText = view.findViewById(R.id.noAccountText);

        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String username = loginInput.getText().toString().trim();
                String password = passwordInput.getText().toString().trim();

                if (username.isEmpty() || password.isEmpty()) {
                    Toast.makeText(getContext(), "Заполните все поля", Toast.LENGTH_SHORT).show();
                    return;
                }

                DbManager dbManager = DbManager.getInstance(getContext());
                if (!dbManager.getDbHelper().userExists(username)) {
                    Toast.makeText(getContext(), "Пользователь не найден", Toast.LENGTH_SHORT).show();
                    return;
                }

                String passwordHash = dbManager.getDbHelper().getUserPasswordHash(username);
                if (passwordHash != null && passwordHash.equals(password)) {
                    String userId = dbManager.getDbHelper().getUserId(username);
                    saveCurrentUser(userId, username);
                    Toast.makeText(getContext(), "Вход выполнен!", Toast.LENGTH_SHORT).show();
                    Bundle bundle =new Bundle();
                    bundle.putSerializable("userid", userId);
                    Intent intent = new Intent(getActivity(), Activity_second.class);
                    startActivity(intent,bundle);
                } else {
                    Toast.makeText(getContext(), "Неверный пароль", Toast.LENGTH_SHORT).show();
                }
            }
        });

        noAccountText.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Navigation.findNavController(v).navigate(R.id.action_fragment_log_in_to_enterfragment);
            }
        });

        return view;
    }

    private void saveCurrentUser(String userId, String username) {
        SharedPreferences prefs = getContext().getSharedPreferences("user_prefs", getContext().MODE_PRIVATE);
        prefs.edit()
                .putString("user_id", userId)
                .putString("username", username)
                .apply();
    }
}
