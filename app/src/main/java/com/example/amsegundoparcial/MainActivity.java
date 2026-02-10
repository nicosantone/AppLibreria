package com.example.amsegundoparcial;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import com.example.amsegundoparcial.databinding.ActivityMainBinding;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        mAuth = FirebaseAuth.getInstance();
        FirebaseUser currentUser = mAuth.getCurrentUser();

        if (currentUser != null) {

            binding.tvWelcome.setText("Bienvenido, " + currentUser.getEmail());
            binding.btnLogout.setText("Cerrar sesión");

            binding.btnLogout.setOnClickListener(view -> {
                mAuth.signOut();
                startActivity(new Intent(MainActivity.this, LoginActivity.class));
                finish();
            });

            binding.btnGoBooks.setVisibility(View.VISIBLE);
            binding.btnGoUsers.setVisibility(View.VISIBLE);

            binding.btnGoBooks.setOnClickListener(v ->
                    startActivity(new Intent(MainActivity.this, BookActivity.class))
            );

            binding.btnGoUsers.setOnClickListener(v ->
                    startActivity(new Intent(MainActivity.this, UserActivity.class))
            );

        } else {

            binding.tvWelcome.setText("Bienvenido a la librería");

            binding.btnLogout.setText("Ingresar");
            binding.btnLogout.setOnClickListener(v -> {
                startActivity(new Intent(MainActivity.this, LoginActivity.class));
                finish();
            });

            binding.btnGoBooks.setVisibility(View.GONE);
            binding.btnGoUsers.setVisibility(View.GONE);
        }
    }
}
