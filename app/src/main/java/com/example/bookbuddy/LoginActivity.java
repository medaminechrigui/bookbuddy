package com.example.bookbuddy;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private Button btnLogin, btnRegister;
    private TextView tvSwitchToRegister;
    private ProgressBar progressBar;
    private FirebaseAuth mAuth;
    private boolean isLoginMode = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Initialiser Firebase Auth
        mAuth = FirebaseAuth.getInstance();

        // Vérifier si l'utilisateur est déjà connecté
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            navigateToDashboard();
            return;
        }

        // Initialiser les vues
        initViews();
        setupListeners();
    }

    private void initViews() {
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnRegister = findViewById(R.id.btnRegister);
        tvSwitchToRegister = findViewById(R.id.tvSwitchToRegister);
        progressBar = findViewById(R.id.progressBar);

        // Par défaut, afficher le mode connexion
        btnLogin.setVisibility(View.VISIBLE);
        btnRegister.setVisibility(View.GONE);
    }

    private void setupListeners() {
        // Bouton Connexion
        btnLogin.setOnClickListener(v -> loginUser());

        // Bouton Inscription
        btnRegister.setOnClickListener(v -> registerUser());

        // Texte pour basculer entre connexion et inscription
        tvSwitchToRegister.setOnClickListener(v -> {
            if (isLoginMode) {
                switchToRegisterMode();
            } else {
                switchToLoginMode();
            }
        });
    }

    private void loginUser() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (!validateInputs(email, password)) {
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        btnLogin.setEnabled(false);

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    progressBar.setVisibility(View.GONE);
                    btnLogin.setEnabled(true);

                    if (task.isSuccessful()) {
                        Toast.makeText(LoginActivity.this, "Connexion réussie!", Toast.LENGTH_SHORT).show();
                        navigateToDashboard();
                    } else {
                        String errorMessage = task.getException() != null ?
                                task.getException().getMessage() : "Erreur de connexion";
                        Toast.makeText(LoginActivity.this, "Erreur: " + errorMessage, Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void registerUser() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (!validateInputs(email, password)) {
            return;
        }

        if (password.length() < 6) {
            Toast.makeText(this, "Le mot de passe doit contenir au moins 6 caractères", Toast.LENGTH_SHORT).show();
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        btnRegister.setEnabled(false);

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    progressBar.setVisibility(View.GONE);
                    btnRegister.setEnabled(true);

                    if (task.isSuccessful()) {
                        Toast.makeText(LoginActivity.this, "Inscription réussie! Bienvenue!", Toast.LENGTH_SHORT).show();
                        navigateToDashboard();
                    } else {
                        String errorMessage = task.getException() != null ?
                                task.getException().getMessage() : "Erreur d'inscription";
                        Toast.makeText(LoginActivity.this, "Erreur: " + errorMessage, Toast.LENGTH_LONG).show();
                    }
                });
    }

    private boolean validateInputs(String email, String password) {
        if (TextUtils.isEmpty(email)) {
            etEmail.setError("L'email est requis");
            etEmail.requestFocus();
            return false;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Email invalide");
            etEmail.requestFocus();
            return false;
        }

        if (TextUtils.isEmpty(password)) {
            etPassword.setError("Le mot de passe est requis");
            etPassword.requestFocus();
            return false;
        }

        return true;
    }

    private void switchToRegisterMode() {
        isLoginMode = false;

        // Cacher le bouton connexion, afficher le bouton inscription
        btnLogin.setVisibility(View.GONE);
        btnRegister.setVisibility(View.VISIBLE);

        // Changer le texte du lien
        tvSwitchToRegister.setText("Déjà un compte? Connectez-vous");

        // Vider les champs
        etEmail.setText("");
        etPassword.setText("");
        etEmail.setError(null);
        etPassword.setError(null);
    }

    private void switchToLoginMode() {
        isLoginMode = true;

        // Afficher le bouton connexion, cacher le bouton inscription
        btnLogin.setVisibility(View.VISIBLE);
        btnRegister.setVisibility(View.GONE);

        // Changer le texte du lien
        tvSwitchToRegister.setText("Pas de compte? Inscrivez-vous");

        // Vider les champs
        etEmail.setText("");
        etPassword.setText("");
        etEmail.setError(null);
        etPassword.setError(null);
    }

    private void navigateToDashboard() {
        Intent intent = new Intent(LoginActivity.this, DashboardActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}