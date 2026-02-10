package com.example.amsegundoparcial.repository;

import com.example.amsegundoparcial.model.Book;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.CollectionReference;
import com.google.android.gms.tasks.Task;

public class BookRepository {

    private final CollectionReference booksRef;

    public BookRepository() {
        booksRef = FirebaseFirestore.getInstance().collection("books");
    }

    public Task<Void> addBook(Book book) {
        return booksRef.document(book.getId()).set(book);
    }

    public CollectionReference getBooks() {
        return booksRef;
    }

    public Task<Void> updateBook(Book book) {
        return booksRef.document(book.getId()).set(book);
    }

    public Task<Void> deleteBook(String id) {
        return booksRef.document(id).delete();
    }
}
