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
import android.widget.Toast;

import com.example.amsegundoparcial.adapter.BookAdapter;
import com.example.amsegundoparcial.model.Book;
import com.google.firebase.firestore.DocumentChange;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;

public class BookActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private ListenerRegistration booksListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_book);

        db = FirebaseFirestore.getInstance();

        RecyclerView recyclerBooks = findViewById(R.id.recyclerBooks);
        Button btnAddBook = findViewById(R.id.btnAddBook);
        Button btnBack = findViewById(R.id.btnBack);

        recyclerBooks.setLayoutManager(new LinearLayoutManager(this));

        ArrayList<Book> bookList = new ArrayList<>();
        BookAdapter adapter = new BookAdapter(bookList, new BookAdapter.OnBookClickListener() {
            @Override
            public void onEdit(Book book) {
                openBookDialog(book);
            }

            @Override
            public void onDelete(Book book) {
                deleteBook(book);
            }
        });

        recyclerBooks.setAdapter(adapter);

        booksListener = loadBooks(bookList, adapter);

        btnAddBook.setOnClickListener(v -> openBookDialog(null));
        btnBack.setOnClickListener(v -> finish());
    }

    private ListenerRegistration loadBooks(ArrayList<Book> bookList, BookAdapter adapter) {
        return db.collection("books")
                .orderBy("title", Query.Direction.ASCENDING)
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        Toast.makeText(this, "Error loading books", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (value != null) { // <-- proteccion NullPointerException
                        bookList.clear();

                        for (DocumentChange dc : value.getDocumentChanges()) {
                            if (dc.getType() == DocumentChange.Type.ADDED ||
                                    dc.getType() == DocumentChange.Type.MODIFIED) {
                                Book book = dc.getDocument().toObject(Book.class);
                                bookList.add(book);
                            }
                        }

                        adapter.notifyDataSetChanged();
                    }
                });
    }

    private void openBookDialog(@Nullable Book bookToEdit) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this)
                .inflate(R.layout.dialog_book, null);

        EditText etTitle = view.findViewById(R.id.etTitle);
        EditText etAuthor = view.findViewById(R.id.etAuthor);
        EditText etYear = view.findViewById(R.id.etYear);
        EditText etCategory = view.findViewById(R.id.etCategory);

        if (bookToEdit != null) {
            etTitle.setText(bookToEdit.getTitle());
            etAuthor.setText(bookToEdit.getAuthor());
            etYear.setText(String.valueOf(bookToEdit.getYear()));
            etCategory.setText(bookToEdit.getCategory());
        }

        builder.setView(view);
        AlertDialog dialog = builder.create();

        view.findViewById(R.id.btnSave).setOnClickListener(v -> {
            String title = etTitle.getText().toString().trim();
            String author = etAuthor.getText().toString().trim();
            String yearStr = etYear.getText().toString().trim();
            String category = etCategory.getText().toString().trim();

            if (title.isEmpty() || author.isEmpty() || yearStr.isEmpty() || category.isEmpty()) {
                Toast.makeText(this, "Complete all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            int year = Integer.parseInt(yearStr);

            String id = (bookToEdit == null)
                    ? db.collection("books").document().getId()
                    : bookToEdit.getId();

            Book book = new Book(id, title, author, year, category);

            db.collection("books")
                    .document(id)
                    .set(book)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "Saved!", Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                    })
                    .addOnFailureListener(e -> Toast.makeText(this, "Error saving", Toast.LENGTH_SHORT).show());
        });

        dialog.show();
    }

    private void deleteBook(Book book) {
        db.collection("books")
                .document(book.getId())
                .delete()
                .addOnSuccessListener(aVoid ->
                        Toast.makeText(this, "Deleted", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error deleting", Toast.LENGTH_SHORT).show());
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (booksListener != null) {
            booksListener.remove();
        }
    }
}
