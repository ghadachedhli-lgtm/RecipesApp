# CookBook App - Cahier de Charge

## 1. Project Overview

### 1.1 Project Name
CookBook - Mobile Recipe Management Application

### 1.2 Project Objective
Develop a comprehensive Android mobile application for recipe management, allowing users to create, view, edit, share, and rate recipes with a focus on Tunisian cuisine and international dishes.

### 1.3 Target Audience
- Home cooking enthusiasts
- Recipe collectors
- Tunisian cuisine lovers
- Users seeking meal inspiration
- Food bloggers and content creators

## 2. Technical Specifications

### 2.1 Platform
- **Operating System**: Android
- **Minimum SDK Version**: API 21 (Android 5.0)
- **Target SDK Version**: API 33 (Android 13)
- **Programming Language**: Java
- **IDE**: Android Studio

### 2.2 Architecture
- **Pattern**: MVC (Model-View-Controller)
- **Database**: SQLite (Android Room alternative)
- **Image Storage**: Local drawable resources
- **Authentication**: Session-based login system

### 2.3 Core Technologies
- **UI Framework**: Android XML Layouts
- **Database**: SQLiteOpenHelper
- **Image Loading**: Android Resources
- **Navigation**: Intents and Activities
- **Data Persistence**: SQLite Database
- **Session Management**: SharedPreferences

## 3. Functional Requirements

### 3.1 User Management
- **User Registration**: Create new user accounts
- **User Authentication**: Secure login/logout functionality
- **Profile Management**: View and edit user profiles
- **Session Persistence**: Maintain login state

### 3.2 Recipe Management
- **Recipe Creation**: Add new recipes with images, ingredients, and steps
- **Recipe Viewing**: Browse recipes by category
- **Recipe Editing**: Modify existing recipes
- **Recipe Deletion**: Remove user-created recipes
- **Recipe Search**: Find recipes by title or ingredients
- **Recipe Rating**: Rate recipes with 1-5 stars
- **Recipe Favorites**: Mark recipes as favorites

### 3.3 Recipe Categories
- **Main Course**: 10 recipes with images
- **Breakfast**: 10 recipes with images
- **Dessert**: 10 recipes with images
- **Tunisian**: 10 recipes with images
- **Healthy**: 10 recipes with images
- **Asian**: 10 recipes with images

### 3.4 Image Management
- **Recipe Images**: 60 high-quality food images
- **Image Categories**: Organized by recipe type
- **Fallback Images**: Placeholder for missing images
- **Image Display**: Optimized for mobile viewing

## 4. Non-Functional Requirements

### 4.1 Performance
- **Startup Time**: < 3 seconds
- **Database Operations**: < 500ms for CRUD operations
- **Image Loading**: < 1 second for cached images
- **Memory Usage**: < 100MB for normal usage

### 4.2 Usability
- **Intuitive Navigation**: Clear menu structure
- **Responsive Design**: Adapt to different screen sizes
- **Error Handling**: User-friendly error messages
- **Accessibility**: Support for screen readers

### 4.3 Security
- **Data Protection**: Local database encryption
- **Password Security**: Hashed password storage
- **Session Management**: Secure token handling
- **Input Validation**: Prevent SQL injection

### 4.4 Compatibility
- **Android Versions**: API 21-33
- **Screen Sizes**: Phones and tablets
- **Orientation**: Portrait and landscape
- **Languages**: English and French support

## 5. Database Schema

### 5.1 Users Table
```sql
CREATE TABLE users (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    username TEXT UNIQUE NOT NULL,
    email TEXT UNIQUE NOT NULL,
    password TEXT NOT NULL
);
```

### 5.2 Recipes Table
```sql
CREATE TABLE recipes (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    title TEXT NOT NULL,
    category TEXT,
    ingredients TEXT,
    steps TEXT,
    prepTime INTEGER DEFAULT 0,
    rating REAL DEFAULT 0,
    isFavorite INTEGER DEFAULT 0,
    imageUri TEXT,
    ownerUsername TEXT
);
```

## 6. User Interface Design

### 6.1 Main Activities
- **MainActivity**: Home screen with recipe categories
- **LoginActivity**: User authentication
- **RegisterActivity**: New user registration
- **RecipeDetailActivity**: Detailed recipe view
- **AddRecipeActivity**: Create new recipe
- **EditRecipeActivity**: Modify existing recipe
- **ProfileActivity**: User profile management

### 6.2 Key UI Components
- **Recipe Cards**: Visual recipe previews
- **Category Grid**: Recipe category navigation
- **Search Bar**: Recipe search functionality
- **Rating System**: Star-based rating display
- **Favorite Button**: Toggle recipe favorites
- **Image Gallery**: Recipe image display

## 7. Data Models

### 7.1 Recipe Model
```java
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
}
```

### 7.2 User Model
```java
public class User {
    private int id;
    private String username;
    private String email;
    private String password;
}
```

## 8. Implementation Phases

### Phase 1: Core Functionality (Completed)
- [x] User authentication system
- [x] Database setup and management
- [x] Basic recipe CRUD operations
- [x] Recipe categorization
- [x] Image integration

### Phase 2: Enhanced Features (Completed)
- [x] Recipe rating system
- [x] Favorites functionality
- [x] Search capabilities
- [x] User profile management
- [x] Recipe image optimization

### Phase 3: Future Enhancements
- [ ] Recipe sharing functionality
- [ ] Social features (comments, likes)
- [ ] Cloud synchronization
- [ ] Offline mode enhancement
- [ ] Multi-language support

## 9. Testing Strategy

### 9.1 Unit Testing
- Database operations
- Model validation
- Business logic
- Authentication flows

### 9.2 Integration Testing
- Activity transitions
- Database interactions
- Image loading
- User workflows

### 9.3 User Acceptance Testing
- Recipe creation workflow
- Search functionality
- Rating system
- Overall usability

## 10. Deployment and Maintenance

### 10.1 Build Configuration
- **Debug Build**: Development and testing
- **Release Build**: Production deployment
- **Signing**: Keystore management
- **ProGuard**: Code obfuscation

### 10.2 Version Control
- **Repository**: Git-based version control
- **Branching**: Feature branch strategy
- **Commits**: Atomic commit messages
- **Releases**: Tagged versions

### 10.3 Maintenance Plan
- **Bug Fixes**: Regular updates
- **Feature Updates**: Quarterly releases
- **Security Updates**: As needed
- **Performance Optimization**: Ongoing

## 11. Project Metrics

### 11.1 Code Statistics
- **Lines of Code**: ~3,000 lines
- **Activities**: 7 main activities
- **Database Tables**: 2 tables
- **Recipe Images**: 60 images
- **Recipe Categories**: 6 categories

### 11.2 Performance Metrics
- **Database Size**: ~2MB
- **Image Assets**: ~15MB
- **APK Size**: ~8MB
- **Memory Usage**: 50-80MB
- **Battery Usage**: Low impact

## 12. Documentation

### 12.1 Technical Documentation
- [x] Code comments and documentation
- [x] Database schema documentation
- [x] API documentation
- [x] Architecture overview

### 12.2 User Documentation
- [x] User guide
- [x] Feature descriptions
- [x] Troubleshooting guide
- [x] FAQ section

---

**Project Status**: ✅ Complete
**Last Updated**: May 2026
**Version**: 1.0.0
