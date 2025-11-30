package com.example.bookbuddy;


import android.os.Bundle;
import android.widget.Button;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;

public class BookDetailsActivity extends AppCompatActivity {

    private TextView tvTitle, tvAuthor, tvStatus, tvComment;
    private RatingBar ratingBar;
    private Button btnDelete, btnBack;
    private FirebaseFirestore db;
    private String bookId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_book_details);

        db = FirebaseFirestore.getInstance();

        initViews();
        loadBookDetails();
        setupListeners();
    }

    private void initViews() {
        tvTitle = findViewById(R.id.tvDetailTitle);
        tvAuthor = findViewById(R.id.tvDetailAuthor);
        tvStatus = findViewById(R.id.tvDetailStatus);
        tvComment = findViewById(R.id.tvDetailComment);
        ratingBar = findViewById(R.id.ratingBarDetail);
        btnDelete = findViewById(R.id.btnDelete);
        btnBack = findViewById(R.id.btnBack);
    }

    private void loadBookDetails() {
        // Récupérer les données passées depuis l'Intent
        bookId = getIntent().getStringExtra("bookId");
        String title = getIntent().getStringExtra("title");
        String author = getIntent().getStringExtra("author");
        String status = getIntent().getStringExtra("status");
        float rating = getIntent().getFloatExtra("rating", 0f);
        String comment = getIntent().getStringExtra("comment");

        // Afficher les données
        tvTitle.setText(title);
        tvAuthor.setText("Par: " + author);
        tvStatus.setText("Statut: " + status);
        ratingBar.setRating(rating);

        if (comment != null && !comment.isEmpty()) {
            tvComment.setText(comment);
        } else {
            tvComment.setText("Aucun commentaire");
        }
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());

        btnDelete.setOnClickListener(v -> showDeleteConfirmation());
    }

    private void showDeleteConfirmation() {
        new AlertDialog.Builder(this)
                .setTitle("Supprimer le livre")
                .setMessage("Êtes-vous sûr de vouloir supprimer ce livre?")
                .setPositiveButton("Supprimer", (dialog, which) -> deleteBook())
                .setNegativeButton("Annuler", null)
                .show();
    }

    private void deleteBook() {
        if (bookId == null) {
            Toast.makeText(this, "Erreur: ID du livre manquant", Toast.LENGTH_SHORT).show();
            return;
        }

        db.collection("books")
                .document(bookId)
                .delete()
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(BookDetailsActivity.this, "Livre supprimé", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(BookDetailsActivity.this, "Erreur: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}