package com.example.cookbookapp.adapters;

import android.net.Uri;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cookbookapp.R;
import com.example.cookbookapp.models.Recipe;

import java.util.List;

public class MyRecipesAdapter extends RecyclerView.Adapter<MyRecipesAdapter.ViewHolder> {

    public interface OnRecipeClickListener { void onRecipeClick(Recipe recipe); }
    public interface OnEditClickListener { void onEditClick(Recipe recipe); }
    public interface OnDeleteClickListener { void onDeleteClick(Recipe recipe, int position); }

    private final List<Recipe> recipeList;
    private final OnRecipeClickListener clickListener;
    private final OnEditClickListener editListener;
    private final OnDeleteClickListener deleteListener;

    public MyRecipesAdapter(List<Recipe> recipeList,
                            OnRecipeClickListener clickListener,
                            OnEditClickListener editListener,
                            OnDeleteClickListener deleteListener) {
        this.recipeList = recipeList;
        this.clickListener = clickListener;
        this.editListener = editListener;
        this.deleteListener = deleteListener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_recipe, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        Recipe recipe = recipeList.get(position);

        h.tvTitle.setText(recipe.getTitle());
        h.tvOwner.setText("par " + recipe.getOwnerUsername());
        h.tvPrepTime.setText(recipe.getPrepTime() + " min");

        if (TextUtils.isEmpty(recipe.getCategory())) {
            h.tvCategory.setVisibility(View.GONE);
        } else {
            h.tvCategory.setText(recipe.getCategory());
            h.tvCategory.setVisibility(View.VISIBLE);
        }

        h.ratingBar.setRating(recipe.getRating());
        h.ratingBar.setIsIndicator(true);

        // Image loading
        String imageUri = recipe.getImageUri();
        if (imageUri != null && !imageUri.isEmpty()) {
            try {
                if (imageUri.startsWith("android.resource://")) {
                    String imageName = imageUri.replace("android.resource://com.example.cookbookapp/drawable/", "");
                    int imageId = h.itemView.getContext().getResources().getIdentifier(imageName, "drawable", h.itemView.getContext().getPackageName());
                    h.ivImage.setImageResource(imageId != 0 ? imageId : R.drawable.cloche);
                } else {
                    h.ivImage.setImageURI(Uri.parse(imageUri));
                }
            } catch (Exception e) {
                h.ivImage.setImageResource(R.drawable.cloche);
            }
        } else {
            h.ivImage.setImageResource(R.drawable.cloche);
        }

        // --- My Recipes Specific Icons ---
        h.ivEdit.setVisibility(View.VISIBLE);
        h.ivDelete.setVisibility(View.VISIBLE);
        h.ivFavorite.setVisibility(View.GONE); // Usually not needed in "My Recipes" screen as main action

        h.itemView.setOnClickListener(v -> clickListener.onRecipeClick(recipe));
        h.ivEdit.setOnClickListener(v -> editListener.onEditClick(recipe));
        h.ivDelete.setOnClickListener(v -> {
            int pos = h.getBindingAdapterPosition();
            if (pos != RecyclerView.NO_POSITION) {
                deleteListener.onDeleteClick(recipe, pos);
            }
        });
    }

    @Override
    public int getItemCount() {
        return recipeList.size();
    }

    public void removeAt(int position) {
        if (position >= 0 && position < recipeList.size()) {
            recipeList.remove(position);
            notifyItemRemoved(position);
            notifyItemRangeChanged(position, recipeList.size());
        }
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        public ImageView ivImage, ivEdit, ivDelete, ivFavorite;
        public TextView tvTitle, tvOwner, tvCategory, tvPrepTime;
        public RatingBar ratingBar;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivImage    = itemView.findViewById(R.id.imgRecipe);
            tvTitle    = itemView.findViewById(R.id.tvTitle);
            tvOwner    = itemView.findViewById(R.id.tvOwner);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvPrepTime = itemView.findViewById(R.id.tvPrepTime);
            ratingBar  = itemView.findViewById(R.id.ratingBar);
            ivEdit     = itemView.findViewById(R.id.ivEdit);
            ivDelete   = itemView.findViewById(R.id.ivDelete);
            ivFavorite = itemView.findViewById(R.id.ivFavorite);
        }
    }
}
