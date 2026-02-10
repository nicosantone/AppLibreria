package com.example.amsegundoparcial;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.example.amsegundoparcial.adapter.UserAdapter;
import com.example.amsegundoparcial.model.User;
import com.example.amsegundoparcial.repository.UserRepository;
import com.google.firebase.firestore.DocumentChange;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.CollectionReference;

import java.util.ArrayList;

public class UserActivity extends AppCompatActivity {

    private UserRepository userRepository;
    private ListenerRegistration userListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user);

        userRepository = new UserRepository();

        RecyclerView recyclerUsers = findViewById(R.id.recyclerUsers);
        Button btnBack = findViewById(R.id.btnBack);
        View btnAddUser = findViewById(R.id.btnAddUser);

        recyclerUsers.setLayoutManager(new LinearLayoutManager(this));

        ArrayList<User> userList = new ArrayList<>();
        UserAdapter adapter = new UserAdapter(userList, new UserAdapter.OnUserClickListener() {
            @Override
            public void onEdit(User user) {
                openUserDialog(user);
            }

            @Override
            public void onDelete(User user) {
                deleteUser(user);
            }
        });

        recyclerUsers.setAdapter(adapter);

        loadUsers(userList, adapter);

        btnAddUser.setOnClickListener(v -> openUserDialog(null));
        btnBack.setOnClickListener(v -> finish());
    }

    private void loadUsers(ArrayList<User> userList, UserAdapter adapter) {
        CollectionReference usersRef = userRepository.getUsers();

        userListener = usersRef.orderBy("name", Query.Direction.ASCENDING)
                .addSnapshotListener((value, error) -> {
                    if (isFinishing() || isDestroyed()) return;

                    if (error != null) {
                        Toast.makeText(this, "Error loading users", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (value != null) {
                        userList.clear();

                        for (DocumentChange dc : value.getDocumentChanges()) {
                            if (dc.getType() == DocumentChange.Type.ADDED ||
                                    dc.getType() == DocumentChange.Type.MODIFIED) {
                                User user = dc.getDocument().toObject(User.class);
                                userList.add(user);
                            }
                        }

                        adapter.notifyDataSetChanged();
                    }
                });
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (userListener != null) {
            userListener.remove();
            userListener = null;
        }
    }

    private void openUserDialog(@Nullable User userToEdit) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_user, null);

        EditText etName = view.findViewById(R.id.etName);
        TextView tvEmail = view.findViewById(R.id.tvEmail); // <-- CAMBIO
        EditText etRole = view.findViewById(R.id.etRole);

        if (userToEdit != null) {
            etName.setText(userToEdit.getName());
            tvEmail.setText(userToEdit.getEmail()); // <-- CAMBIO
            etRole.setText(userToEdit.getRole());
        }

        builder.setView(view);
        AlertDialog dialog = builder.create();

        view.findViewById(R.id.btnSaveUser).setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String email = (userToEdit != null) ? tvEmail.getText().toString().trim() : ""; // <-- email solo lectura
            String role = etRole.getText().toString().trim();

            if (name.isEmpty() || role.isEmpty()) {
                Toast.makeText(this, "Complete all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            String uid = (userToEdit == null)
                    ? userRepository.getUsers().document().getId()
                    : userToEdit.getUid();

            User user = new User(uid, name, email, role);

            userRepository.addUser(user)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "Saved!", Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this, "Error saving", Toast.LENGTH_SHORT).show());
        });

        dialog.show();
    }

    private void deleteUser(User user) {
        userRepository.deleteUser(user.getUid())
                .addOnSuccessListener(aVoid ->
                        Toast.makeText(this, "Deleted", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error deleting", Toast.LENGTH_SHORT).show());
    }
}
