package com.example.bookbuddy;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;


import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RecommendationsActivity extends AppCompatActivity {

    private EditText etSearch;
    private Button btnSearch;
    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private RecommendationAdapter adapter;
    private List<GoogleBooksResponse.BookItem> bookList;
    private GoogleBooksAPI api;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recommendations);

        initViews();
        setupRetrofit();
        setupRecyclerView();
        setupListeners();
    }

    private void initViews() {
        etSearch = findViewById(R.id.etSearch);
        btnSearch = findViewById(R.id.btnSearch);
        recyclerView = findViewById(R.id.recyclerViewRecommendations);
        progressBar = findViewById(R.id.progressBar);
    }

    private void setupRetrofit() {
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://www.googleapis.com/books/v1/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        api = retrofit.create(GoogleBooksAPI.class);
    }

    private void setupRecyclerView() {
        bookList = new ArrayList<>();
        adapter = new RecommendationAdapter(this, bookList);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }

    private void setupListeners() {
        btnSearch.setOnClickListener(v -> searchBooks());
    }

    private void searchBooks() {
        String query = etSearch.getText().toString().trim();

        if (query.isEmpty()) {
            etSearch.setError("Entrez un terme de recherche");
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        btnSearch.setEnabled(false);

        Call<GoogleBooksResponse> call = api.searchBooks(query, 20);
        call.enqueue(new Callback<GoogleBooksResponse>() {
            @Override
            public void onResponse(Call<GoogleBooksResponse> call, Response<GoogleBooksResponse> response) {
                progressBar.setVisibility(View.GONE);
                btnSearch.setEnabled(true);

                if (response.isSuccessful() && response.body() != null) {
                    GoogleBooksResponse booksResponse = response.body();
                    if (booksResponse.getItems() != null && !booksResponse.getItems().isEmpty()) {
                        bookList.clear();
                        bookList.addAll(booksResponse.getItems());
                        adapter.notifyDataSetChanged();
                    } else {
                        Toast.makeText(RecommendationsActivity.this, "Aucun résultat trouvé", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(RecommendationsActivity.this, "Erreur de recherche", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<GoogleBooksResponse> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                btnSearch.setEnabled(true);
                Toast.makeText(RecommendationsActivity.this, "Erreur: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}