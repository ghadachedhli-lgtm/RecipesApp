package com.example.cookbookapp.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteConstraintException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.cookbookapp.models.Recipe;
import com.example.cookbookapp.models.User;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "cookbook.db";
    private static final int DATABASE_VERSION = 5;

    // Users table
    public static final String TABLE_USERS = "users";
    public static final String COL_USER_ID = "id";
    public static final String COL_USERNAME = "username";
    public static final String COL_EMAIL = "email";
    public static final String COL_PASSWORD = "password";

    // Recipes table
    public static final String TABLE_RECIPES = "recipes";
    public static final String COL_ID = "id";
    public static final String COL_TITLE = "title";
    public static final String COL_CATEGORY = "category";
    public static final String COL_INGREDIENTS = "ingredients";
    public static final String COL_STEPS = "steps";
    public static final String COL_PREP_TIME = "prepTime";
    public static final String COL_RATING = "rating";
    public static final String COL_IS_FAVORITE = "isFavorite";
    public static final String COL_IMAGE_URI = "imageUri";
    public static final String COL_OWNER = "ownerUsername";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_USERS + " ("
                + COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_USERNAME + " TEXT UNIQUE NOT NULL, "
                + COL_EMAIL + " TEXT UNIQUE NOT NULL, "
                + COL_PASSWORD + " TEXT NOT NULL)");

        db.execSQL("CREATE TABLE " + TABLE_RECIPES + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_TITLE + " TEXT NOT NULL, "
                + COL_CATEGORY + " TEXT, "
                + COL_INGREDIENTS + " TEXT, "
                + COL_STEPS + " TEXT, "
                + COL_PREP_TIME + " INTEGER DEFAULT 0, "
                + COL_RATING + " REAL DEFAULT 0, "
                + COL_IS_FAVORITE + " INTEGER DEFAULT 0, "
                + COL_IMAGE_URI + " TEXT, "
                + COL_OWNER + " TEXT)");

        // Demo user
        ContentValues demo = new ContentValues();
        demo.put(COL_USERNAME, "demo");
        demo.put(COL_EMAIL, "demo@cookbook.com");
        demo.put(COL_PASSWORD, "demo123");
        db.insert(TABLE_USERS, null, demo);

        // Main Course Recipes (10)
        insertSample(db, "Grilled Salmon", "Main course",
                "Salmon fillet, lemon, garlic, olive oil, fresh herbs, salt, pepper",
                "1. Season salmon with salt and pepper\n2. Heat olive oil in pan\n3. Grill salmon 4-5 minutes per side\n4. Add lemon and herbs before serving",
                15, 4.8f, "demo");
        insertSample(db, "Beef Wellington", "Main course",
                "Beef tenderloin, puff pastry, mushrooms, prosciutto, liver pâté, herbs",
                "1. Sear beef tenderloin\n2. Layer with prosciutto and pâté\n3. Wrap in puff pastry\n4. Bake at 425°F for 25 minutes",
                90, 4.9f, "demo");
        insertSample(db, "Chicken Parmesan", "Main course",
                "Chicken breasts, breadcrumbs, parmesan, mozzarella, marinara sauce, eggs",
                "1. Bread chicken with egg and breadcrumbs\n2. Fry until golden\n3. Top with sauce and cheese\n4. Bake at 375°F for 20 minutes",
                35, 4.7f, "demo");
        insertSample(db, "Lamb Chops", "Main course",
                "Lamb chops, rosemary, garlic, olive oil, salt, pepper, potatoes",
                "1. Marinate lamb with herbs and garlic\n2. Grill or pan-sear 3-4 minutes per side\n3. Rest for 5 minutes\n4. Serve with roasted potatoes",
                25, 4.6f, "demo");
        insertSample(db, "Duck Confit", "Main course",
                "Duck legs, duck fat, garlic, thyme, bay leaves, salt, pepper",
                "1. Cure duck with salt and herbs\n2. Cook slowly in duck fat\n3. Render skin until crispy\n4. Serve with confit potatoes",
                240, 4.9f, "demo");
        insertSample(db, "Ribeye Steak", "Main course",
                "Ribeye steak, butter, garlic, rosemary, salt, pepper, vegetables",
                "1. Bring steak to room temperature\n2. Season generously\n3. Sear in hot pan\n4. Add butter, garlic, and herbs\n5. Baste and rest before serving",
                20, 4.8f, "demo");
        insertSample(db, "Mediterranean Pasta", "Main course",
                "Pasta, cherry tomatoes, garlic, olive oil, basil, parmesan, pine nuts, olives",
                "1. Cook pasta al dente\n2. Sauté garlic in olive oil\n3. Add cherry tomatoes and olives\n4. Toss with pasta\n5. Top with parmesan and basil",
                25, 4.6f, "demo");
        insertSample(db, "Veal Marsala", "Main course",
                "Veal cutlets, Marsala wine, mushrooms, butter, flour, parsley",
                "1. Pound veal thin\n2. Dredge in flour\n3. Sauté until golden\n4. Add mushrooms and Marsala\n5. Simmer and serve",
                30, 4.6f, "demo");
        insertSample(db, "Seafood Paella", "Main course",
                "Rice, saffron, shrimp, mussels, clams, chicken, chorizo, vegetables",
                "1. Sauté chorizo and chicken\n2. Add vegetables and rice\n3. Add broth and saffron\n4. Arrange seafood\n5. Cook until rice is tender",
                45, 4.8f, "demo");
        insertSample(db, "Osso Buco", "Main course",
                "Veal shanks, vegetables, white wine, tomatoes, broth, herbs, gremolata",
                "1. Brown veal shanks\n2. Sauté vegetables\n3. Add wine and tomatoes\n4. Braise for 2 hours\n5. Top with gremolata",
                150, 4.7f, "demo");

        // Breakfast Recipes (10)
        insertSample(db, "French Toast", "Breakfast",
                "Bread, eggs, milk, cinnamon, vanilla, butter, maple syrup",
                "1. Mix eggs, milk, cinnamon, and vanilla\n2. Dip bread slices in mixture\n3. Fry in butter until golden\n4. Serve with maple syrup",
                15, 4.6f, "demo");
        insertSample(db, "Eggs Benedict", "Breakfast",
                "Eggs, English muffins, Canadian bacon, hollandaise sauce, lemon, butter",
                "1. Toast English muffins\n2. Cook Canadian bacon\n3. Poach eggs\n4. Make hollandaise sauce\n5. Assemble and serve",
                25, 4.8f, "demo");
        insertSample(db, "Pancakes", "Breakfast",
                "Flour, eggs, milk, baking powder, sugar, butter, maple syrup",
                "1. Mix dry ingredients\n2. Add wet ingredients\n3. Cook on griddle\n4. Flip when bubbles form\n5. Serve with syrup",
                20, 4.5f, "demo");
        insertSample(db, "Omelette", "Breakfast",
                "Eggs, cheese, ham, vegetables, butter, herbs, salt, pepper",
                "1. Beat eggs with seasonings\n2. Heat butter in pan\n3. Add eggs and cook\n4. Add fillings\n5. Fold and serve",
                10, 4.4f, "demo");
        insertSample(db, "Breakfast Burrito", "Breakfast",
                "Tortillas, eggs, potatoes, cheese, sausage, salsa, avocado",
                "1. Cook potatoes and sausage\n2. Scramble eggs\n3. Warm tortillas\n4. Fill with ingredients\n5. Roll and serve with salsa",
                20, 4.6f, "demo");
        insertSample(db, "Waffles", "Breakfast",
                "Flour, eggs, milk, butter, sugar, baking powder, vanilla, berries",
                "1. Mix all ingredients\n2. Pour into waffle iron\n3. Cook until golden\n4. Serve with berries and syrup",
                15, 4.7f, "demo");
        insertSample(db, "Breakfast Casserole", "Breakfast",
                "Eggs, bread, cheese, sausage, milk, mustard, vegetables",
                "1. Layer bread and sausage\n2. Mix eggs and milk\n3. Pour over layers\n4. Top with cheese\n5. Bake at 350°F for 45 minutes",
                50, 4.5f, "demo");
        insertSample(db, "Quiche Lorraine", "Breakfast",
                "Pie crust, eggs, cream, bacon, cheese, nutmeg, salt, pepper",
                "1. Bake pie crust\n2. Cook bacon\n3. Mix eggs and cream\n4. Add bacon and cheese\n5. Bake at 375°F for 35 minutes",
                60, 4.7f, "demo");
        insertSample(db, "Smoothie Bowl", "Breakfast",
                "Frozen fruits, yogurt, granola, honey, nuts, seeds, coconut",
                "1. Blend frozen fruits and yogurt\n2. Pour into bowl\n3. Top with granola, nuts, seeds\n4. Drizzle with honey\n5. Add coconut flakes",
                10, 4.4f, "demo");
        insertSample(db, "Shakshuka", "Breakfast",
                "Eggs, tomatoes, peppers, onions, garlic, cumin, paprika, feta, parsley",
                "1. Sauté vegetables\n2. Add tomatoes and spices\n3. Simmer until thick\n4. Make wells and crack eggs\n5. Bake until eggs set\n6. Top with feta and parsley",
                30, 4.8f, "demo");

        // Dessert Recipes (10)
        insertSample(db, "Tiramisu", "Dessert",
                "Ladyfingers, espresso, mascarpone, eggs, sugar, cocoa powder, rum",
                "1. Brew espresso and let cool\n2. Beat egg yolks with sugar\n3. Fold in mascarpone\n4. Layer ladyfingers and cream\n5. Dust with cocoa",
                30, 4.9f, "demo");
        insertSample(db, "Crème Brûlée", "Dessert",
                "Heavy cream, egg yolks, sugar, vanilla, torch for caramelizing",
                "1. Heat cream with vanilla\n2. Beat yolks with sugar\n3. Combine and strain\n4. Bake in ramekins\n5. Cool and torch sugar top",
                60, 4.8f, "demo");
        insertSample(db, "Cheesecake", "Dessert",
                "Cream cheese, sugar, eggs, sour cream, graham crackers, butter, vanilla",
                "1. Make graham cracker crust\n2. Beat cream cheese and sugar\n3. Add eggs and sour cream\n4. Bake at 325°F for 1 hour\n5. Cool and chill",
                90, 4.7f, "demo");
        insertSample(db, "Chocolate Mousse", "Dessert",
                "Dark chocolate, eggs, butter, sugar, cream, vanilla",
                "1. Melt chocolate and butter\n2. Beat egg yolks with sugar\n3. Fold in chocolate\n4. Whip cream and fold in\n5. Chill for 2 hours",
                30, 4.6f, "demo");
        insertSample(db, "Panna Cotta", "Dessert",
                "Heavy cream, sugar, gelatin, vanilla, berries for topping",
                "1. Heat cream with sugar\n2. Add gelatin\n3. Pour into molds\n4. Chill until set\n5. Top with berries",
                20, 4.5f, "demo");
        insertSample(db, "Baklava", "Dessert",
                "Phyllo dough, nuts, butter, honey, cinnamon, lemon juice",
                "1. Layer phyllo with nuts and butter\n2. Cut into diamonds\n3. Bake until golden\n4. Pour honey syrup\n5. Cool completely",
                90, 4.7f, "demo");
        insertSample(db, "Lava Cake", "Dessert",
                "Dark chocolate, butter, eggs, sugar, flour, vanilla, ice cream",
                "1. Melt chocolate and butter\n2. Whisk eggs and sugar\n3. Combine all ingredients\n4. Pour into ramekins\n5. Bake at 425°F for 12 minutes",
                20, 4.8f, "demo");
        insertSample(db, "Fruit Tart", "Dessert",
                "Tart dough, pastry cream, mixed fruits, apricot glaze, mint",
                "1. Bake tart shell\n2. Fill with pastry cream\n3. Arrange fruits on top\n4. Brush with glaze\n5. Garnish with mint",
                45, 4.6f, "demo");
        insertSample(db, "Ice Cream Sundae", "Dessert",
                "Vanilla ice cream, chocolate sauce, whipped cream, nuts, cherries, sprinkles",
                "1. Scoop ice cream into bowl\n2. Drizzle with chocolate sauce\n3. Add whipped cream\n4. Top with nuts and cherry\n5. Sprinkle with toppings",
                10, 4.4f, "demo");
        insertSample(db, "Rice Pudding", "Dessert",
                "Rice, milk, sugar, cinnamon, vanilla, raisins, nutmeg",
                "1. Cook rice in milk\n2. Add sugar and spices\n3. Simmer until thick\n4. Add vanilla and raisins\n5. Serve warm or chilled",
                45, 4.3f, "demo");

        // Tunisian Recipes (10)
        insertSample(db, "Couscous Royal", "Tunisian",
                "Couscous, lamb, chicken, vegetables, chickpeas, raisins, harissa, spices",
                "1. Steam couscous twice\n2. Cook meat and vegetables\n3. Prepare harissa sauce\n4. Arrange ingredients on platter\n5. Serve with broth",
                90, 4.9f, "demo");
        insertSample(db, "Brik", "Tunisian",
                "Brik pastry, egg, tuna, parsley, onion, harissa, olive oil",
                "1. Fill brik pastry with egg and tuna\n2. Add parsley and harissa\n3. Fold into triangle\n4. Fry until golden\n5. Serve with lemon",
                20, 4.8f, "demo");
        insertSample(db, "Lablabi", "Tunisian",
                "Chickpeas, bread, cumin, garlic, olive oil, harissa, eggs",
                "1. Cook chickpeas until tender\n2. Mash garlic with cumin\n3. Add to chickpea soup\n4. Poach eggs in soup\n5. Serve with bread and harissa",
                40, 4.6f, "demo");
        insertSample(db, "Mechouia Salad", "Tunisian",
                "Roasted peppers, tomatoes, onions, garlic, olive oil, tuna, eggs",
                "1. Roast vegetables until charred\n2. Peel and chop\n3. Mix with garlic and olive oil\n4. Top with tuna and eggs\n5. Serve with bread",
                30, 4.5f, "demo");
        insertSample(db, "Makroudh", "Tunisian",
                "Semolina, dates, honey, butter, orange blossom water, nuts",
                "1. Make semolina dough\n2. Fill with date paste\n3. Shape into diamonds\n4. Fry until golden\n5. Dip in honey",
                60, 4.7f, "demo");
        insertSample(db, "Ojja", "Tunisian",
                "Eggs, merguez sausage, tomatoes, peppers, harissa, spices, bread",
                "1. Cook merguez sausage\n2. Add tomatoes and peppers\n3. Season with harissa\n4. Crack eggs and cook\n5. Serve with bread",
                25, 4.6f, "demo");
        insertSample(db, "Kamounia", "Tunisian",
                "Liver, cumin, garlic, olive oil, peppers, tomatoes, spices",
                "1. Sauté liver with garlic\n2. Add cumin and spices\n3. Add tomatoes and peppers\n4. Simmer until tender\n5. Serve with bread",
                35, 4.4f, "demo");
        insertSample(db, "zgougou", "Tunisian",
                "Flaky pastry, almond paste, sesame seeds, honey, butter, orange blossom",
                "1. Make flaky pastry layers\n2. Fill with almond paste\n3. Shape into squares\n4. Bake until golden\n5. Top with sesame and honey",
                45, 4.8f, "demo");
        insertSample(db, "Chakchouka", "Tunisian",
                "Tomatoes, peppers, onions, eggs, garlic, spices, harissa, olive oil",
                "1. Sauté vegetables\n2. Add spices and harissa\n3. Simmer until thick\n4. Make wells and add eggs\n5. Cook until set",
                30, 4.7f, "demo");
        insertSample(db, "Sfaxienne Pizza", "Tunisian",
                "Pizza dough, tuna, harissa, olives, cheese, tomatoes, onions, capers",
                "1. Spread harissa on dough\n2. Add tuna and vegetables\n3. Top with cheese\n4. Bake until crispy\n5. Serve with lemon",
                25, 4.5f, "demo");

        // Healthy Recipes (10)
        insertSample(db, "Quinoa Bowl", "Healthy",
                "Quinoa, avocado, chickpeas, spinach, lemon, olive oil, vegetables",
                "1. Cook quinoa\n2. Roast vegetables\n3. Prepare chickpeas\n4. Assemble bowl with spinach\n5. Top with avocado and dressing",
                30, 4.6f, "demo");
        insertSample(db, "Grilled Chicken Salad", "Healthy",
                "Chicken breast, mixed greens, vegetables, olive oil, lemon, herbs",
                "1. Grill chicken breast\n2. Wash and chop vegetables\n3. Make vinaigrette\n4. Assemble salad\n5. Top with grilled chicken",
                25, 4.5f, "demo");
        insertSample(db, "Green Smoothie", "Healthy",
                "Spinach, banana, mango, almond milk, chia seeds, honey, protein powder",
                "1. Add spinach to blender\n2. Add fruits and seeds\n3. Pour in almond milk\n4. Add protein powder\n5. Blend until smooth",
                10, 4.4f, "demo");
        insertSample(db, "Baked Salmon with Vegetables", "Healthy",
                "Salmon, broccoli, carrots, zucchini, olive oil, lemon, herbs",
                "1. Season salmon and vegetables\n2. Arrange on baking sheet\n3. Drizzle with olive oil\n4. Bake at 400°F for 20 minutes\n5. Serve with lemon",
                25, 4.7f, "demo");
        insertSample(db, "Buddha Bowl", "Healthy",
                "Brown rice, sweet potato, kale, tofu, tahini, seeds, avocado",
                "1. Cook brown rice\n2. Roast sweet potato\n3. Massage kale\n4. Bake tofu\n5. Assemble with tahini dressing",
                40, 4.6f, "demo");
        insertSample(db, "Lentil Soup", "Healthy",
                "Lentils, carrots, celery, onions, garlic, vegetable broth, herbs",
                "1. Sauté vegetables\n2. Add lentils and broth\n3. Simmer until tender\n4. Season with herbs\n5. Serve with crusty bread",
                45, 4.5f, "demo");
        insertSample(db, "Zucchini Noodles", "Healthy",
                "Zucchini, cherry tomatoes, garlic, olive oil, parmesan, basil",
                "1. Spiralize zucchini\n2. Sauté garlic\n3. Add zucchini noodles\n4. Toss with tomatoes\n5. Top with parmesan and basil",
                15, 4.4f, "demo");
        insertSample(db, "Chia Seed Pudding", "Healthy",
                "Chia seeds, almond milk, vanilla, maple syrup, berries, nuts",
                "1. Mix chia seeds and milk\n2. Add vanilla and sweetener\n3. Refrigerate overnight\n4. Top with berries and nuts\n5. Serve chilled",
                10, 4.3f, "demo");
        insertSample(db, "Stuffed Bell Peppers", "Healthy",
                "Bell peppers, quinoa, black beans, corn, tomatoes, cheese, herbs",
                "1. Cook quinoa\n2. Mix with beans and corn\n3. Stuff bell peppers\n4. Top with cheese\n5. Bake at 375°F for 30 minutes",
                35, 4.6f, "demo");
        insertSample(db, "Greek Yogurt Parfait", "Healthy",
                "Greek yogurt, granola, berries, honey, nuts, seeds",
                "1. Layer yogurt in glass\n2. Add berries\n3. Sprinkle granola\n4. Add nuts and seeds\n5. Drizzle with honey",
                10, 4.5f, "demo");

        // Asian Recipes (10)
        insertSample(db, "Pad Thai", "Asian",
                "Rice noodles, shrimp, tofu, peanuts, bean sprouts, tamarind, fish sauce",
                "1. Soak rice noodles\n2. Make tamarind sauce\n3. Stir-fry shrimp and tofu\n4. Add noodles and sauce\n5. Top with peanuts and sprouts",
                30, 4.8f, "demo");
        insertSample(db, "Sushi Rolls", "Asian",
                "Sushi rice, nori, fish, avocado, cucumber, wasabi, soy sauce",
                "1. Prepare sushi rice\n2. Place nori on bamboo mat\n3. Add rice and fillings\n4. Roll tightly\n5. Cut into pieces",
                45, 4.9f, "demo");
        insertSample(db, "Chicken Tikka Masala", "Asian",
                "Chicken, yogurt, tomatoes, cream, garam masala, ginger, garlic, rice",
                "1. Marinate chicken in yogurt\n2. Grill until charred\n3. Make creamy tomato sauce\n4. Add chicken to sauce\n5. Serve with rice",
                40, 4.7f, "demo");
        insertSample(db, "Pho Soup", "Asian",
                "Rice noodles, beef broth, beef slices, herbs, bean sprouts, lime, hoisin",
                "1. Prepare beef broth\n2. Cook rice noodles\n3. Add beef slices\n4. Garnish with herbs\n5. Serve with lime and hoisin",
                60, 4.6f, "demo");
        insertSample(db, "Kung Pao Chicken", "Asian",
                "Chicken, peanuts, chili peppers, vegetables, soy sauce, rice, ginger",
                "1. Cut chicken into cubes\n2. Stir-fry with vegetables\n3. Add chili and peanuts\n4. Season with soy sauce\n5. Serve over rice",
                25, 4.7f, "demo");
        insertSample(db, "Dim Sum", "Asian",
                "Dumpling wrappers, pork, shrimp, vegetables, soy sauce, ginger, sesame oil",
                "1. Prepare dumpling filling\n2. Fill wrappers\n3. Fold into dumplings\n4. Steam until cooked\n5. Serve with dipping sauce",
                35, 4.8f, "demo");
        insertSample(db, "Thai Green Curry", "Asian",
                "Coconut milk, green curry paste, chicken, vegetables, basil, rice, fish sauce",
                "1. Heat coconut milk\n2. Add curry paste\n3. Cook chicken and vegetables\n4. Simmer until tender\n5. Garnish with basil",
                30, 4.6f, "demo");
        insertSample(db, "Bibimbap", "Asian",
                "Rice, beef, vegetables, egg, gochujang, sesame oil, seaweed, kimchi",
                "1. Cook rice and beef\n2. Prepare vegetables\n3. Fry egg\n4. Arrange in bowl\n5. Top with gochujang",
                35, 4.7f, "demo");
        insertSample(db, "Ramen", "Asian",
                "Ramen noodles, pork broth, pork belly, egg, nori, green onions, bamboo shoots",
                "1. Prepare pork broth\n2. Cook ramen noodles\n3. Prepare toppings\n4. Assemble in bowl\n5. Add broth and garnish",
                45, 4.8f, "demo");
        insertSample(db, "Spring Rolls", "Asian",
                "Rice paper, vegetables, shrimp, herbs, peanut sauce, lime, mint",
                "1. Prepare vegetables and herbs\n2. Soak rice paper\n3. Fill with ingredients\n4. Roll tightly\n5. Serve with peanut sauce",
                20, 4.5f, "demo");
    }

    private void insertSample(SQLiteDatabase db, String title, String cat,
                               String ingr, String steps, int prep, float rating, String owner) {
        ContentValues v = new ContentValues();
        v.put(COL_TITLE, title);
        v.put(COL_CATEGORY, cat);
        v.put(COL_INGREDIENTS, ingr);
        v.put(COL_STEPS, steps);
        v.put(COL_PREP_TIME, prep);
        v.put(COL_RATING, rating);
        v.put(COL_IS_FAVORITE, 0);
        // Assign real recipe images based on recipe title
        String imageName = "";
        switch(title) {
            case "Grilled Salmon":
                imageName = "grilled_salmon";
                break;
            case "Beef Wellington":
                imageName = "beef_wellington";
                break;
            case "Chicken Parmesan":
                imageName = "chicken_parmesan";
                break;
            case "Lamb Chops":
                imageName = "lamb_chops";
                break;
            case "Duck Confit":
                imageName = "duck_confit";
                break;
            case "Ribeye Steak":
                imageName = "ribeye_steak";
                break;
            case "Mediterranean Pasta":
                imageName = "seafood_paella";
                break;
            case "Veal Marsala":
                imageName = "veal_marsala";
                break;
            case "Seafood Paella":
                imageName = "seafood_paella";
                break;
            case "Osso Buco":
                imageName = "osso_buco";
                break;
            case "French Toast":
                imageName = "french_toast";
                break;
            case "Eggs Benedict":
                imageName = "eggs_benedict";
                break;
            case "Pancakes":
                imageName = "pancakes";
                break;
            case "Omelette":
                imageName = "omelette";
                break;
            case "Breakfast Burrito":
                imageName = "breakfast_burrito";
                break;
            case "Waffles":
                imageName = "waffles";
                break;
            case "Breakfast Casserole":
                imageName = "breakfast_casserole";
                break;
            case "Quiche Lorraine":
                imageName = "quiche_lorraine";
                break;
            case "Smoothie Bowl":
                imageName = "smoothie_bowl";
                break;
            case "Shakshuka":
                imageName = "shakshuka";
                break;
            case "Tiramisu":
                imageName = "tiramisu";
                break;
            case "Crème Brûlée":
                imageName = "creme_brulee";
                break;
            case "Cheesecake":
                imageName = "cheesecake";
                break;
            case "Chocolate Mousse":
                imageName = "chocolate_mousse";
                break;
            case "Panna Cotta":
                imageName = "panna_cotta";
                break;
            case "Baklava":
                imageName = "baklava";
                break;
            case "Lava Cake":
                imageName = "lava_cake";
                break;
            case "Fruit Tart":
                imageName = "fruit_tart";
                break;
            case "Ice Cream Sundae":
                imageName = "ice_cream_sundae";
                break;
            case "Rice Pudding":
                imageName = "rice_pudding";
                break;
            case "Couscous Royal":
                imageName = "couscous_royal";
                break;
            case "Brik":
                imageName = "brik";
                break;
            case "Lablabi":
                imageName = "lablabi";
                break;
            case "Mechouia Salad":
                imageName = "mechouia_salad";
                break;
            case "Makroudh":
                imageName = "makroudh";
                break;
            case "Ojja":
                imageName = "ojja";
                break;
            case "Kamounia":
                imageName = "kamounia";
                break;
            case "zgougou":
                imageName = "zgougou_msemmen";
                break;
            case "Chakchouka":
                imageName = "chakchouka";
                break;
            case "Sfaxienne Pizza":
                imageName = "sfaxienne_pizza";
                break;
            case "Quinoa Bowl":
                imageName = "quinoa_bowl";
                break;
            case "Grilled Chicken Salad":
                imageName = "grilled_chicken_salad";
                break;
            case "Green Smoothie":
                imageName = "green_smoothie";
                break;
            case "Baked Salmon with Vegetables":
                imageName = "baked_salmon_vegetables";
                break;
            case "Buddha Bowl":
                imageName = "buddha_bowl";
                break;
            case "Lentil Soup":
                imageName = "lentil_soup";
                break;
            case "Zucchini Noodles":
                imageName = "zucchini_noodles";
                break;
            case "Chia Seed Pudding":
                imageName = "chia_seed_pudding";
                break;
            case "Stuffed Bell Peppers":
                imageName = "stuffed_bell_peppers";
                break;
            case "Greek Yogurt Parfait":
                imageName = "greek_yogurt_parfait";
                break;
            case "Pad Thai":
                imageName = "pad_thai";
                break;
            case "Sushi Rolls":
                imageName = "sushi_rolls";
                break;
            case "Chicken Tikka Masala":
                imageName = "chicken_tikka_masala";
                break;
            case "Pho Soup":
                imageName = "pho_soup";
                break;
            case "Kung Pao Chicken":
                imageName = "kung_pao_chicken";
                break;
            case "Dim Sum":
                imageName = "dim_sum";
                break;
            case "Thai Green Curry":
                imageName = "thai_green_curry";
                break;
            case "Bibimbap":
                imageName = "bibimbap";
                break;
            case "Ramen":
                imageName = "ramen";
                break;
            case "Spring Rolls":
                imageName = "spring_rolls";
                break;
            default:
                imageName = "ic_food_placeholder";
                break;
        }
        v.put(COL_IMAGE_URI, "android.resource://com.example.cookbookapp/drawable/" + imageName);
        v.put(COL_OWNER, owner);
        db.insert(TABLE_RECIPES, null, v);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_RECIPES);
        onCreate(db);
    }


    public boolean registerUser(String username, String email, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(COL_USERNAME, username);
        v.put(COL_EMAIL, email);
        v.put(COL_PASSWORD, password);
        long result = db.insert(TABLE_USERS, null, v);
        return result != -1;
    }

    public User loginUser(String usernameOrEmail, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT * FROM " + TABLE_USERS +
                " WHERE (" + COL_USERNAME + "=? OR " + COL_EMAIL + "=?) AND " + COL_PASSWORD + "=?",
                new String[]{usernameOrEmail, usernameOrEmail, password});
        if (c.moveToFirst()) {
            User u = new User(
                    c.getInt(c.getColumnIndexOrThrow(COL_USER_ID)),
                    c.getString(c.getColumnIndexOrThrow(COL_USERNAME)),
                    c.getString(c.getColumnIndexOrThrow(COL_EMAIL)),
                    c.getString(c.getColumnIndexOrThrow(COL_PASSWORD)));
            c.close();
            return u;
        }
        c.close();
        return null;
    }

    public boolean usernameExists(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT id FROM " + TABLE_USERS + " WHERE " + COL_USERNAME + "=?",
                new String[]{username});
        boolean exists = c.moveToFirst();
        c.close();
        return exists;
    }

    public boolean emailExists(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT id FROM " + TABLE_USERS + " WHERE " + COL_EMAIL + "=?",
                new String[]{email});
        boolean exists = c.moveToFirst();
        c.close();
        return exists;
    }

    // ─── RECIPE METHODS ─────────────────────────────────────────────

    public boolean insertRecipe(String title, String category, String ingredients,
                                 String steps, int prepTime, String imageUri, String owner) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(COL_TITLE, title);
        v.put(COL_CATEGORY, category);
        v.put(COL_INGREDIENTS, ingredients);
        v.put(COL_STEPS, steps);
        v.put(COL_PREP_TIME, prepTime);
        v.put(COL_RATING, 0);
        v.put(COL_IS_FAVORITE, 0);
        v.put(COL_IMAGE_URI, imageUri != null ? imageUri : "");
        v.put(COL_OWNER, owner);
        long result = db.insert(TABLE_RECIPES, null, v);
        return result != -1;
    }

    public boolean updateRecipe(int id, String title, String category, String ingredients,
                                 String steps, int prepTime, String imageUri) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(COL_TITLE, title);
        v.put(COL_CATEGORY, category);
        v.put(COL_INGREDIENTS, ingredients);
        v.put(COL_STEPS, steps);
        v.put(COL_PREP_TIME, prepTime);
        if (imageUri != null) v.put(COL_IMAGE_URI, imageUri);
        long result = db.update(TABLE_RECIPES, v, COL_ID + "=?", new String[]{String.valueOf(id)});
        return result > 0;
    }

    public void deleteRecipe(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_RECIPES, COL_ID + "=?", new String[]{String.valueOf(id)});
    }

    public void updateFavorite(int id, int isFavorite) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(COL_IS_FAVORITE, isFavorite);
        db.update(TABLE_RECIPES, v, COL_ID + "=?", new String[]{String.valueOf(id)});
    }

    public void updateRating(int id, float rating) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(COL_RATING, rating);
        db.update(TABLE_RECIPES, v, COL_ID + "=?", new String[]{String.valueOf(id)});
    }

    public List<Recipe> getAllRecipes() {
        return queryRecipes("SELECT * FROM " + TABLE_RECIPES + " ORDER BY " + COL_ID + " DESC", null);
    }

    public List<Recipe> getFavoriteRecipes() {
        return queryRecipes("SELECT * FROM " + TABLE_RECIPES +
                " WHERE " + COL_IS_FAVORITE + "=1 ORDER BY " + COL_ID + " DESC", null);
    }

    public List<Recipe> getMyRecipes(String owner) {
        return queryRecipes("SELECT * FROM " + TABLE_RECIPES +
                " WHERE " + COL_OWNER + "=? ORDER BY " + COL_ID + " DESC",
                new String[]{owner});
    }

    public Recipe getRecipeById(int id) {
        List<Recipe> list = queryRecipes("SELECT * FROM " + TABLE_RECIPES +
                " WHERE " + COL_ID + "=?", new String[]{String.valueOf(id)});
        return list.isEmpty() ? null : list.get(0);
    }

    private List<Recipe> queryRecipes(String sql, String[] args) {
        List<Recipe> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery(sql, args);
        if (c.moveToFirst()) {
            do {
                list.add(new Recipe(
                        c.getInt(c.getColumnIndexOrThrow(COL_ID)),
                        c.getString(c.getColumnIndexOrThrow(COL_TITLE)),
                        c.getString(c.getColumnIndexOrThrow(COL_CATEGORY)),
                        c.getString(c.getColumnIndexOrThrow(COL_INGREDIENTS)),
                        c.getString(c.getColumnIndexOrThrow(COL_STEPS)),
                        c.getInt(c.getColumnIndexOrThrow(COL_PREP_TIME)),
                        c.getFloat(c.getColumnIndexOrThrow(COL_RATING)),
                        c.getInt(c.getColumnIndexOrThrow(COL_IS_FAVORITE)),
                        c.getString(c.getColumnIndexOrThrow(COL_IMAGE_URI)),
                        c.getString(c.getColumnIndexOrThrow(COL_OWNER))
                ));
            } while (c.moveToNext());
        }
        c.close();
        return list;
    }

    /**
     * Met à jour le nom d'utilisateur et l'email.
     * Retourne false si le nouveau username/email est déjà pris.
     */
    public boolean updateUser(String oldUsername, String newUsername, String newEmail) {
        // Vérifier unicité (sauf si c'est la même personne)
        if (!oldUsername.equals(newUsername) && usernameExists(newUsername)) return false;

        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(COL_USERNAME, newUsername);
        v.put(COL_EMAIL, newEmail);

        int rows;
        try {
            rows = db.update(TABLE_USERS, v,
                    COL_USERNAME + "=?", new String[]{oldUsername});
        } catch (SQLiteConstraintException e) {
            return false;
        }

        // Mettre à jour aussi le champ ownerUsername dans les recettes
        if (rows > 0 && !oldUsername.equals(newUsername)) {
            ContentValues recipeUpdate = new ContentValues();
            recipeUpdate.put(COL_OWNER, newUsername);
            db.update(TABLE_RECIPES, recipeUpdate,
                    COL_OWNER + "=?", new String[]{oldUsername});
        }

        return rows > 0;
    }

    /**
     * Vérifie l'ancien mot de passe, puis le remplace par le nouveau.
     */
    public boolean changePassword(String username, String currentPassword, String newPassword) {
        SQLiteDatabase db = this.getReadableDatabase();

        // Vérifier que le mot de passe actuel est correct
        Cursor c = db.rawQuery(
                "SELECT " + COL_USER_ID + " FROM " + TABLE_USERS +
                        " WHERE " + COL_USERNAME + "=? AND " + COL_PASSWORD + "=?",
                new String[]{username, currentPassword});

        boolean passwordCorrect = c.moveToFirst();
        c.close();

        if (!passwordCorrect) return false;

        // Mettre à jour le mot de passe
        SQLiteDatabase dbWrite = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(COL_PASSWORD, newPassword);
        int rows = dbWrite.update(TABLE_USERS, v,
                COL_USERNAME + "=?", new String[]{username});
        return rows > 0;
    }
}
