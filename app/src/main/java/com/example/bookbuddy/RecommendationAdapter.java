package com.example.bookbuddy;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.bookbuddy.R;
import java.util.List;

public class RecommendationAdapter extends RecyclerView.Adapter<RecommendationAdapter.ViewHolder> {

    private Context context;
    private List<GoogleBooksResponse.BookItem> bookList;

    public RecommendationAdapter(Context context, List<GoogleBooksResponse.BookItem> bookList) {
        this.context = context;
        this.bookList = bookList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_recommendation, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        GoogleBooksResponse.BookItem bookItem = bookList.get(position);
        GoogleBooksResponse.VolumeInfo info = bookItem.getVolumeInfo();

        if (info != null) {
            holder.tvTitle.setText(info.getTitle());
            holder.tvAuthor.setText(info.getAuthorsString());

            String description = info.getDescription();
            if (description != null && !description.isEmpty()) {
                // Limiter la description à 150 caractères
                if (description.length() > 150) {
                    description = description.substring(0, 150) + "...";
                }
                holder.tvDescription.setText(description);
            } else {
                holder.tvDescription.setText("Aucune description disponible");
            }

            // Charger l'image avec Glide
            if (info.getImageLinks() != null && info.getImageLinks().getThumbnail() != null) {
                Glide.with(context)
                        .load(info.getImageLinks().getThumbnail())
                        .placeholder(R.drawable.book_placeholder)
                        .into(holder.ivCover);
            }
        }
    }

    @Override
    public int getItemCount() {
        return bookList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivCover;
        TextView tvTitle, tvAuthor, tvDescription;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivCover = itemView.findViewById(R.id.ivBookCover);
            tvTitle = itemView.findViewById(R.id.tvRecommendTitle);
            tvAuthor = itemView.findViewById(R.id.tvRecommendAuthor);
            tvDescription = itemView.findViewById(R.id.tvRecommendDescription);
        }
    }
}