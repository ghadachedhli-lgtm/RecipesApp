package com.example.cookbookapp.adapters;

import android.content.Context;
import android.net.Uri;
import android.text.TextUtils;
import android.widget.ImageView;

import com.example.cookbookapp.R;

/**
 * Shared helper for loading recipe photos from drawable URIs or user-picked document URIs,
 * falling back to the bistro cloche illustration when unavailable.
 */
public final class RecipeImageLoader {

    private static final String DRAWABLE_URI_PREFIX = "android.resource://com.example.cookbookapp/drawable/";

    private RecipeImageLoader() {}

    public static void load(ImageView imageView, String imageUri) {
        if (imageView == null) return;
        if (TextUtils.isEmpty(imageUri)) {
            imageView.setImageResource(R.drawable.cloche);
            return;
        }
        try {
            if (imageUri.startsWith(DRAWABLE_URI_PREFIX)) {
                Context context = imageView.getContext();
                String imageName = imageUri.substring(DRAWABLE_URI_PREFIX.length());
                int imageId = context.getResources().getIdentifier(
                        imageName, "drawable", context.getPackageName());
                imageView.setImageResource(imageId != 0 ? imageId : R.drawable.cloche);
            } else {
                imageView.setImageURI(Uri.parse(imageUri));
                if (imageView.getDrawable() == null) {
                    imageView.setImageResource(R.drawable.cloche);
                }
            }
        } catch (Exception e) {
            imageView.setImageResource(R.drawable.cloche);
        }
    }
}
