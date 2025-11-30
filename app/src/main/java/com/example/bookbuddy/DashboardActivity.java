package com.example.bookbuddy;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

public class DashboardActivity extends AppCompatActivity {

    private TextView tvWelcome, tvBookCount, tvReadingCount, tvCompletedCount;
    private View btnAddBook, btnMyLibrary, btnRecommendations, btnProfile;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private String userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            navigateToLogin();
            return;
        }

        userId = currentUser.getUid();
        initViews();
        setupListeners();
        loadStatistics();
    }

    private void initViews() {
        tvWelcome = findViewById(R.id.tvWelcome);
        tvBookCount = findViewById(R.id.tvBookCount);
        tvReadingCount = findViewById(R.id.tvReadingCount);
        tvCompletedCount = findViewById(R.id.tvCompletedCount);

        // Utiliser View au lieu de Button car ce sont des LinearLayout
        btnAddBook = findViewById(R.id.btnAddBook);
        btnMyLibrary = findViewById(R.id.btnMyLibrary);
        btnRecommendations = findViewById(R.id.btnRecommendations);
        btnProfile = findViewById(R.id.btnProfile);

        // Afficher l'email de l'utilisateur
        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null) {
            String email = user.getEmail();
            if (email != null) {
                // Extraire le nom avant le @
                String displayName = email.split("@")[0];
                tvWelcome.setText("Bienvenue, " + displayName + " !");
            } else {
                tvWelcome.setText("Bienvenue !");
            }
        }
    }

    private void setupListeners() {
        btnAddBook.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, AddBookActivity.class);
            startActivity(intent);
        });

        btnMyLibrary.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, LibraryActivity.class);
            startActivity(intent);
        });

        btnRecommendations.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, RecommendationsActivity.class);
            startActivity(intent);
        });

        btnProfile.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, ProfileActivity.class);
            startActivity(intent);
        });
    }

    private void loadStatistics() {
        db.collection("books")
                .whereEqualTo("userId", userId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    int totalBooks = queryDocumentSnapshots.size();
                    int readingCount = 0;
                    int completedCount = 0;

                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        String status = document.getString("status");
                        if ("En cours".equals(status)) {
                            readingCount++;
                        } else if ("Terminé".equals(status)) {
                            completedCount++;
                        }
                    }

                    tvBookCount.setText("Total: " + totalBooks + " livre" + (totalBooks > 1 ? "s" : ""));
                    tvReadingCount.setText("En cours: " + readingCount);
                    tvCompletedCount.setText("Terminés: " + completedCount);
                })
                .addOnFailureListener(e -> {
                    tvBookCount.setText("Total: 0 livre");
                    tvReadingCount.setText("En cours: 0");
                    tvCompletedCount.setText("Terminés: 0");
                });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Recharger les statistiques quand on revient sur cette activité
        loadStatistics();
    }

    private void navigateToLogin() {
        Intent intent = new Intent(DashboardActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}