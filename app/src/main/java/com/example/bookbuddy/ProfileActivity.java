package com.example.bookbuddy;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

public class ProfileActivity extends AppCompatActivity {

    private TextView tvEmail, tvTotalBooks, tvFavoriteGenre, tvMemberSince;
    private Button btnLogout, btnDeleteAccount;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        initViews();
        loadProfileData();
        setupListeners();
    }

    private void initViews() {
        tvEmail = findViewById(R.id.tvProfileEmail);
        tvTotalBooks = findViewById(R.id.tvTotalBooks);
        tvFavoriteGenre = findViewById(R.id.tvFavoriteGenre);
        tvMemberSince = findViewById(R.id.tvMemberSince);
        btnLogout = findViewById(R.id.btnLogout);
        btnDeleteAccount = findViewById(R.id.btnDeleteAccount);
    }

    private void loadProfileData() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null) {
            tvEmail.setText(user.getEmail());

            // Format de la date d'inscription
            long creationTimestamp = user.getMetadata().getCreationTimestamp();
            String memberSince = new java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.FRANCE)
                    .format(new java.util.Date(creationTimestamp));
            tvMemberSince.setText("Membre depuis: " + memberSince);

            // Charger les statistiques des livres
            loadBookStatistics(user.getUid());
        }
    }

    private void loadBookStatistics(String userId) {
        db.collection("books")
                .whereEqualTo("userId", userId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    int totalBooks = queryDocumentSnapshots.size();
                    tvTotalBooks.setText("Total de livres: " + totalBooks);

                    // Calculer le statut le plus fréquent
                    int toRead = 0, reading = 0, completed = 0;
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        String status = document.getString("status");
                        if ("À lire".equals(status)) toRead++;
                        else if ("En cours".equals(status)) reading++;
                        else if ("Terminé".equals(status)) completed++;
                    }

                    String favoriteStatus = "N/A";
                    int maxCount = Math.max(toRead, Math.max(reading, completed));
                    if (maxCount > 0) {
                        if (maxCount == completed) favoriteStatus = "Terminé (" + completed + ")";
                        else if (maxCount == reading) favoriteStatus = "En cours (" + reading + ")";
                        else favoriteStatus = "À lire (" + toRead + ")";
                    }
                    tvFavoriteGenre.setText("Statut favori: " + favoriteStatus);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Erreur de chargement des statistiques", Toast.LENGTH_SHORT).show();
                });
    }

    private void setupListeners() {
        btnLogout.setOnClickListener(v -> logout());
        btnDeleteAccount.setOnClickListener(v -> showDeleteAccountConfirmation());
    }

    private void logout() {
        new AlertDialog.Builder(this)
                .setTitle("Déconnexion")
                .setMessage("Voulez-vous vous déconnecter?")
                .setPositiveButton("Oui", (dialog, which) -> {
                    mAuth.signOut();
                    Toast.makeText(ProfileActivity.this, "Déconnecté", Toast.LENGTH_SHORT).show();
                    navigateToLogin();
                })
                .setNegativeButton("Non", null)
                .show();
    }

    private void showDeleteAccountConfirmation() {
        new AlertDialog.Builder(this)
                .setTitle("Supprimer le compte")
                .setMessage("ATTENTION: Cette action est irréversible. Tous vos livres seront supprimés.")
                .setPositiveButton("Supprimer", (dialog, which) -> deleteAccount())
                .setNegativeButton("Annuler", null)
                .show();
    }

    private void deleteAccount() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) return;

        String userId = user.getUid();

        // Supprimer tous les livres de l'utilisateur
        db.collection("books")
                .whereEqualTo("userId", userId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        document.getReference().delete();
                    }

                    // Supprimer le compte Firebase Auth
                    user.delete()
                            .addOnSuccessListener(aVoid -> {
                                Toast.makeText(ProfileActivity.this, "Compte supprimé", Toast.LENGTH_SHORT).show();
                                navigateToLogin();
                            })
                            .addOnFailureListener(e -> {
                                Toast.makeText(ProfileActivity.this, "Erreur: " + e.getMessage(), Toast.LENGTH_LONG).show();
                            });
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Erreur lors de la suppression des données", Toast.LENGTH_SHORT).show();
                });
    }

    private void navigateToLogin() {
        Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}