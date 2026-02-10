package com.example.amsegundoparcial.repository;

import com.example.amsegundoparcial.model.User;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.android.gms.tasks.Task;

public class UserRepository {

    private final CollectionReference usersRef;

    public UserRepository() {
        usersRef = FirebaseFirestore.getInstance().collection("users");
    }

    public Task<Void> addUser(User user) {
        return usersRef.document(user.getUid()).set(user);
    }

    public CollectionReference getUsers() {
        return usersRef;
    }

    public Task<Void> deleteUser(String uid) {
        return usersRef.document(uid).delete();
    }

    public Task<Void> updateUser(User user) {
        return usersRef.document(user.getUid()).set(user);
    }
}
