package com.example.amsegundoparcial;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.util.Patterns;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.amsegundoparcial.databinding.ActivityRegisterBinding;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {

    private ActivityRegisterBinding binding;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Inicializar view binding
        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Botón Registrarse
        binding.btnRegister.setOnClickListener(view -> registerUser());

        // Botón Ir a Login
        binding.btnGoLogin.setOnClickListener(view -> {
            startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
            finish();
        });
    }

    private void registerUser() {
        String email = binding.etEmail.getText().toString().trim();
        String password = binding.etPassword.getText().toString().trim();
        String repeatPassword = binding.etRepeatPassword.getText().toString().trim();

        // Validaciones
        if (email.isEmpty()) {
            binding.etEmail.setError("Email requerido");
            binding.etEmail.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.etEmail.setError("Ingrese un email válido");
            binding.etEmail.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            binding.etPassword.setError("Contraseña requerida");
            binding.etPassword.requestFocus();
            return;
        }

        if (password.length() < 6) {
            binding.etPassword.setError("La contraseña debe tener al menos 6 caracteres");
            binding.etPassword.requestFocus();
            return;
        }

        if (!password.equals(repeatPassword)) {
            binding.etRepeatPassword.setError("Las contraseñas no coinciden");
            binding.etRepeatPassword.requestFocus();
            return;
        }

        binding.progressBar.setVisibility(View.VISIBLE);

        // Crear usuario en Firebase Authentication
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    binding.progressBar.setVisibility(View.GONE);

                    if (task.isSuccessful()) {

                        // UID recién creado
                        String uid = mAuth.getCurrentUser().getUid();

                        // Crear documento del usuario en Firestore
                        Map<String, Object> user = new HashMap<>();
                        user.put("uid", uid);
                        user.put("email", email);
                        user.put("name", "Sin nombre");
                        user.put("role", "Usuario");

                        db.collection("users")
                                .document(uid)
                                .set(user)
                                .addOnSuccessListener(aVoid -> Log.d("Firestore", "Usuario agregado correctamente"))
                                .addOnFailureListener(e -> Log.d("Firestore", "Error al agregar usuario", e));

                        Toast.makeText(RegisterActivity.this, "Registro exitoso", Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
                        finish();

                    } else {
                        Toast.makeText(RegisterActivity.this, "Error: " + task.getException().getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }
}
