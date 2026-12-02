package com.example.cookbookapp.models;

public class Recipe {
    private int id;
    private String title;
    private String category;
    private String ingredients;
    private String steps;
    private int prepTime;
    private float rating;
    private int isFavorite;
    private String imageUri;
    private String ownerUsername;

    public Recipe(int id, String title, String category, String ingredients,
                  String steps, int prepTime, float rating, int isFavorite,
                  String imageUri, String ownerUsername) {
        this.id = id;
        this.title = title;
        this.category = category;
        this.ingredients = ingredients;
        this.steps = steps;
        this.prepTime = prepTime;
        this.rating = rating;
        this.isFavorite = isFavorite;
        this.imageUri = imageUri;
        this.ownerUsername = ownerUsername;
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getCategory() { return category; }
    public String getIngredients() { return ingredients; }
    public String getSteps() { return steps; }
    public int getPrepTime() { return prepTime; }
    public float getRating() { return rating; }
    public int isFavorite() { return isFavorite; }
    public String getImageUri() { return imageUri; }
    public String getOwnerUsername() { return ownerUsername; }

    public void setFavorite(int favorite) { isFavorite = favorite; }
    public void setRating(float rating) { this.rating = rating; }
}
