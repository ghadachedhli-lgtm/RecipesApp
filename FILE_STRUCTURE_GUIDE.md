# CookBook App - File Structure and Utility Guide

## 1. Project Directory Structure

```
CookBookFull - Copie/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/example/cookbookapp/
│   │   │   │   ├── activities/           # UI Activities
│   │   │   │   ├── adapters/            # RecyclerView Adapters
│   │   │   │   ├── database/            # Database Management
│   │   │   │   └── models/              # Data Models
│   │   │   ├── res/
│   │   │   │   ├── drawable/            # Images and Drawables
│   │   │   │   ├── layout/              # XML Layout Files
│   │   │   │   ├── values/              # Resources (strings, colors, etc.)
│   │   │   │   └── menu/                # Menu Resources
│   │   │   └── AndroidManifest.xml      # App Manifest
│   │   └── test/                        # Test Files
│   ├── build.gradle                     # Module Build Configuration
│   └── proguard-rules.pro              # ProGuard Rules
├── gradle/                              # Gradle Configuration
├── build.gradle                        # Project Build Configuration
└── CAHIER_DE_CHARGE.md                  # Project Documentation
```

## 2. Java Source Files - Detailed Breakdown

### 2.1 Activities Package (`/activities/`)

#### **MainActivity.java**
- **Purpose**: Main entry point and home screen
- **Key Features**:
  - Recipe category grid display
  - Navigation to different recipe categories
  - User session management
  - Logout functionality
- **Important Methods**:
  - `onCreate()`: Initializes UI components
  - `setupCategoryGrid()`: Sets up recipe categories
  - `logoutUser()`: Handles user logout
- **Layout**: `activity_main.xml`

#### **LoginActivity.java**
- **Purpose**: User authentication
- **Key Features**:
  - Login form validation
  - Database authentication
  - Session creation
  - Navigation to main app
- **Important Methods**:
  - `validateInput()`: Validates login credentials
  - `performLogin()`: Authenticates user
- **Layout**: `activity_login.xml`

#### **RegisterActivity.java**
- **Purpose**: New user registration
- **Key Features**:
  - Registration form validation
  - Duplicate user checking
  - Database user creation
- **Important Methods**:
  - `validateRegistration()`: Validates registration data
  - `registerUser()`: Creates new user account
- **Layout**: `activity_register.xml`

#### **RecipeDetailActivity.java**
- **Purpose**: Display detailed recipe information
- **Key Features**:
  - Recipe details display
  - Rating system
  - Favorite toggle
  - Edit/delete options for owners
- **Important Methods**:
  - `displayRecipeDetails()`: Shows recipe information
  - `updateRating()`: Handles recipe rating
  - `toggleFavorite()`: Manages favorite status
- **Layout**: `activity_recipe_detail.xml`

#### **AddRecipeActivity.java**
- **Purpose**: Create new recipes
- **Key Features**:
  - Recipe form input
  - Image selection
  - Data validation
  - Database insertion
- **Important Methods**:
  - `validateRecipeForm()`: Validates recipe data
  - `saveRecipe()`: Saves recipe to database
- **Layout**: `activity_add_recipe.xml`

#### **EditRecipeActivity.java**
- **Purpose**: Modify existing recipes
- **Key Features**:
  - Load existing recipe data
  - Update recipe information
  - Image replacement
- **Important Methods**:
  - `loadRecipeData()`: Loads recipe for editing
  - `updateRecipe()`: Updates recipe in database
- **Layout**: `activity_edit_recipe.xml`

#### **ProfileActivity.java**
- **Purpose**: User profile management
- **Key Features**:
  - Display user information
  - Show user's recipes
  - Profile editing options
- **Important Methods**:
  - `displayUserProfile()`: Shows user details
  - `loadUserRecipes()`: Loads user-created recipes
- **Layout**: `activity_profile.xml`

### 2.2 Adapters Package (`/adapters/`)

#### **RecipeAdapter.java**
- **Purpose**: RecyclerView adapter for recipe lists
- **Key Features**:
  - Recipe card display
  - Image loading
  - Click handling
  - Favorite toggle
- **Important Methods**:
  - `onBindViewHolder()`: Binds recipe data to views
  - `loadRecipeImage()`: Loads recipe images
- **Layout**: `item_recipe.xml`

### 2.3 Database Package (`/database/`)

#### **DatabaseHelper.java**
- **Purpose**: SQLite database management
- **Key Features**:
  - Database creation and upgrades
  - CRUD operations for users and recipes
  - Sample data insertion
  - Image mapping
- **Important Methods**:
  - `onCreate()`: Creates database and tables
  - `insertRecipe()`: Adds new recipe
  - `getAllRecipes()`: Retrieves all recipes
  - `searchRecipes()`: Searches recipes
  - `updateRating()`: Updates recipe ratings
- **Tables**: `users`, `recipes`

#### **SessionManager.java**
- **Purpose**: User session management
- **Key Features**:
  - Login session persistence
  - User data storage
  - Session cleanup
- **Important Methods**:
  - `createLoginSession()`: Creates user session
  - `getUserDetails()`: Retrieves session data
  - `logoutUser()`: Clears session data

### 2.4 Models Package (`/models/`)

#### **Recipe.java**
- **Purpose**: Recipe data model
- **Fields**:
  - `id`: Unique identifier
  - `title`: Recipe name
  - `category`: Recipe category
  - `ingredients`: Ingredients list
  - `steps`: Cooking instructions
  - `prepTime`: Preparation time
  - `rating`: Average rating
  - `isFavorite`: Favorite status
  - `imageUri`: Image resource URI
  - `ownerUsername`: Recipe creator

#### **User.java**
- **Purpose**: User data model
- **Fields**:
  - `id`: Unique identifier
  - `username`: User name
  - `email`: Email address
  - `password`: Password (hashed)

## 3. Resource Files - Detailed Breakdown

### 3.1 Layout Resources (`/res/layout/`)

#### **Main Layouts**
- `activity_main.xml`: Main screen with category grid
- `activity_login.xml`: Login form interface
- `activity_register.xml`: Registration form
- `activity_recipe_detail.xml`: Recipe details display
- `activity_add_recipe.xml`: Recipe creation form
- `activity_edit_recipe.xml`: Recipe editing form
- `activity_profile.xml`: User profile display

#### **Component Layouts**
- `item_recipe.xml`: Recipe card layout for RecyclerView
- `item_category.xml`: Category item for grid display

### 3.2 Drawable Resources (`/res/drawable/`)

#### **Recipe Images (60 total)**
- **Main Course (10)**: grilled_salmon.jpg, beef_wellington.jpg, chicken_parmesan.jpg, etc.
- **Breakfast (10)**: french_toast.jpg, eggs_benedict.jpg, pancakes.jpg, etc.
- **Dessert (10)**: tiramisu.jpg, creme_brulee.jpg, cheesecake.jpg, etc.
- **Tunisian (10)**: couscous_royal.jpg, brik.jpg, lablabi.jpg, etc.
- **Healthy (10)**: quinoa_bowl.jpg, grilled_chicken_salad.jpg, green_smoothie.jpg, etc.
- **Asian (10)**: pad_thai.jpg, sushi_rolls.jpg, chicken_tikka_masala.jpg, etc.

#### **UI Icons and Drawables**
- `ic_food_placeholder.xml`: Default recipe image placeholder
- `ic_chef_hat.xml`: App icon
- `bg_avatar.xml`: Background for user avatars
- `bg_category_badge.xml`: Category badge background
- `bg_search.xml`: Search bar background
- `bg_spinner.xml`: Dropdown background

### 3.3 Value Resources (`/res/values/`)

#### **strings.xml**
- App name and labels
- Button text
- Error messages
- Category names
- Placeholder text

#### **colors.xml**
- Primary and accent colors
- Text colors
- Background colors
- Status colors

#### **styles.xml**
- App theme definitions
- Text styles
- Button styles
- Component themes

#### **dimens.xml**
- Margin and padding values
- Text sizes
- Component dimensions

### 3.4 Menu Resources (`/res/menu/`)

#### **Menu Files**
- `menu_main.xml`: Main activity menu options
- `menu_recipe_detail.xml`: Recipe detail menu options
- `menu_profile.xml`: Profile menu options

## 4. Configuration Files

### 4.1 AndroidManifest.xml
- **Purpose**: App configuration and permissions
- **Key Components**:
  - Activity declarations
  - Permissions
  - App theme
  - Launch activity

### 4.2 build.gradle (Module)
- **Purpose**: Module-specific build configuration
- **Key Sections**:
  - SDK versions
  - Dependencies
  - ProGuard rules
  - Build types

### 4.3 build.gradle (Project)
- **Purpose**: Project-wide build configuration
- **Key Sections**:
  - Gradle plugin versions
  - Repository configurations
  - Build script dependencies

## 5. Key Workflows

### 5.1 User Authentication Flow
1. `LoginActivity` → `SessionManager.createLoginSession()` → `MainActivity`
2. `RegisterActivity` → `DatabaseHelper.registerUser()` → `LoginActivity`

### 5.2 Recipe Management Flow
1. `MainActivity` → `RecipeDetailActivity` → `EditRecipeActivity`
2. `AddRecipeActivity` → `DatabaseHelper.insertRecipe()` → `MainActivity`

### 5.3 Image Loading Flow
1. `RecipeAdapter.onBindViewHolder()` → Image URI parsing → `ImageView.setImageResource()`

## 6. Database Operations

### 6.1 User Operations
- **Create**: `registerUser()`
- **Read**: `loginUser()`
- **Update**: Not implemented (security consideration)
- **Delete**: Not implemented (security consideration)

### 6.2 Recipe Operations
- **Create**: `insertRecipe()`
- **Read**: `getAllRecipes()`, `searchRecipes()`, `getFavoriteRecipes()`, `getMyRecipes()`
- **Update**: `updateRecipe()`, `updateRating()`, `updateFavorite()`
- **Delete**: `deleteRecipe()`

## 7. Important Notes for Presentation

### 7.1 Architecture Highlights
- **MVC Pattern**: Clear separation of concerns
- **SQLite Database**: Efficient local data storage
- **Session Management**: Secure user authentication
- **Image Optimization**: Efficient resource loading

### 7.2 Key Features to Emphasize
- **60 Recipe Images**: Rich visual content
- **6 Categories**: Organized recipe collection
- **User Authentication**: Secure login system
- **Recipe Management**: Full CRUD operations
- **Rating System**: User engagement feature
- **Search Functionality**: Easy recipe discovery

### 7.3 Technical Strengths
- **Modular Design**: Well-organized code structure
- **Database Design**: Normalized and efficient
- **UI/UX**: Intuitive and responsive interface
- **Resource Management**: Optimized image and memory usage
- **Error Handling**: Robust exception management

---

**File Count Summary:**
- **Java Files**: 12
- **Layout Files**: 9
- **Drawable Resources**: 60+ images + 5 icons
- **Resource Files**: 4 (strings, colors, styles, dimens)
- **Configuration Files**: 3 (manifest, build files)

**Total Project Size**: ~25MB (including images)
