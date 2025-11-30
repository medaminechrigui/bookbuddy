package com.example.bookbuddy;


import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.RatingBar;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class AddBookActivity extends AppCompatActivity {

    private EditText etTitle, etAuthor, etComment;
    private Spinner spinnerStatus;
    private RatingBar ratingBar;
    private Button btnSave, btnCancel;
    private ProgressBar progressBar;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_book);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        initViews();
        setupSpinner();
        setupListeners();
    }

    private void initViews() {
        etTitle = findViewById(R.id.etTitle);
        etAuthor = findViewById(R.id.etAuthor);
        etComment = findViewById(R.id.etComment);
        spinnerStatus = findViewById(R.id.spinnerStatus);
        ratingBar = findViewById(R.id.ratingBar);
        btnSave = findViewById(R.id.btnSave);
        btnCancel = findViewById(R.id.btnCancel);
        progressBar = findViewById(R.id.progressBar);
    }

    private void setupSpinner() {
        // Créer les options de statut
        String[] statusOptions = {"À lire", "En cours", "Terminé"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                statusOptions
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerStatus.setAdapter(adapter);
    }

    private void setupListeners() {
        btnSave.setOnClickListener(v -> saveBook());

        btnCancel.setOnClickListener(v -> finish());
    }

    private void saveBook() {
        String title = etTitle.getText().toString().trim();
        String author = etAuthor.getText().toString().trim();
        String status = spinnerStatus.getSelectedItem().toString();
        float rating = ratingBar.getRating();
        String comment = etComment.getText().toString().trim();

        // Validation
        if (TextUtils.isEmpty(title)) {
            etTitle.setError("Le titre est requis");
            etTitle.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(author)) {
            etAuthor.setError("L'auteur est requis");
            etAuthor.requestFocus();
            return;
        }

        // Afficher le progressBar
        progressBar.setVisibility(View.VISIBLE);
        btnSave.setEnabled(false);

        // Obtenir l'ID de l'utilisateur
        String userId = mAuth.getCurrentUser().getUid();

        // Créer l'objet Book
        Book book = new Book(title, author, status, rating, comment, userId);

        // Sauvegarder dans Firestore
        db.collection("books")
                .add(book)
                .addOnSuccessListener(documentReference -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(AddBookActivity.this, "Livre ajouté avec succès!", Toast.LENGTH_SHORT).show();
                    finish(); // Retourner à l'activité précédente
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    btnSave.setEnabled(true);
                    Toast.makeText(AddBookActivity.this, "Erreur: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }
}