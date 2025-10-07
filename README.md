# Meal Prep Social App - Recipe Service

A Spring Boot REST API for managing recipes in the Meal Prep Social App.

## Features

- **Recipe Management**: Create, read, update, and delete recipes
- **Batch Operations**: Upload multiple recipes at once
- **Search & Filter**: Search recipes by various criteria
- **Category & Difficulty Filtering**: Filter recipes by category and difficulty level
- **Nutritional Information**: Track calories, protein, carbs, fat, and fiber
- **Ingredients & Steps**: Detailed recipe instructions with ingredients and cooking steps

## API Endpoints

### Recipe Operations

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/recipes` | Get all recipes |
| GET | `/recipes/{id}` | Get recipe by ID |
| POST | `/recipes` | Create a single recipe |
| POST | `/recipes/batch` | Create multiple recipes |
| PUT | `/recipes/{id}` | Update recipe |
| DELETE | `/recipes/{id}` | Delete recipe |

### Search & Filter

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/recipes/search` | Search recipes with optional parameters |
| GET | `/recipes/category/{category}` | Get recipes by category |
| GET | `/recipes/difficulty/{difficulty}` | Get recipes by difficulty |

### Utility

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/recipes/health` | Health check |

## Request/Response Format

### Create Recipe (Single)
```json
POST /recipes
{
  "id": 1,
  "title": "Pani Puri",
  "description": "Crispy hollow puris filled with spiced water",
  "image": "https://example.com/pani-puri.jpg",
  "prepTime": 20,
  "cookTime": 15,
  "servings": 4,
  "rating": 4.9,
  "difficulty": "MEDIUM",
  "category": "Snacks",
  "tags": ["Indian", "Street Food", "Vegetarian"],
  "price": 40.0,
  "nutrition": {
    "calories": 150.0,
    "protein": 3.0,
    "carbs": 25.0,
    "fat": 5.0,
    "fiber": 2.0
  },
  "ingredients": [
    {
      "name": "Puri",
      "quantity": "20",
      "unit": "pieces"
    }
  ],
  "steps": [
    {
      "text": "Prepare the pani by blending mint leaves",
      "heat": "None",
      "temperature": "Chilled",
      "time": "15 min"
    }
  ]
}
```

### Create Multiple Recipes
```json
POST /recipes/batch
{
  "recipes": [
    {
      "id": 1,
      "title": "Pani Puri",
      // ... recipe details
    },
    {
      "id": 2,
      "title": "Another Recipe",
      // ... recipe details
    }
  ]
}
```

### Search Parameters
- `title`: Search by recipe title (partial match, case-insensitive)
- `category`: Filter by category
- `difficulty`: Filter by difficulty (EASY, MEDIUM, HARD)
- `minRating`: Minimum rating (0.0 - 5.0)
- `maxPrice`: Maximum price

Example: `GET /recipes/search?title=pasta&category=Main Course&difficulty=EASY&minRating=4.0&maxPrice=50.0`

## Running the Application

### Prerequisites
- Java 17 or higher
- Maven 3.6 or higher

### Steps
1. Clone the repository
2. Navigate to the project directory
3. Run the application:
   ```bash
   mvn spring-boot:run
   ```

The application will start on port 3001.

### Access H2 Database Console
- URL: http://localhost:3001/h2-console
- JDBC URL: `jdbc:h2:mem:testdb`
- Username: `sa`
- Password: `password`

## Testing the API

### Using curl

1. **Get all recipes:**
   ```bash
   curl http://localhost:3001/recipes
   ```

2. **Create a recipe:**
   ```bash
   curl -X POST http://localhost:3001/recipes \
     -H "Content-Type: application/json" \
     -d '{
       "id": 1,
       "title": "Pani Puri",
       "description": "Crispy hollow puris filled with spiced water",
       "image": "https://example.com/pani-puri.jpg",
       "prepTime": 20,
       "cookTime": 15,
       "servings": 4,
       "rating": 4.9,
       "difficulty": "MEDIUM",
       "category": "Snacks",
       "tags": ["Indian", "Street Food", "Vegetarian"],
       "price": 40.0,
       "nutrition": {
         "calories": 150.0,
         "protein": 3.0,
         "carbs": 25.0,
         "fat": 5.0,
         "fiber": 2.0
       },
       "ingredients": [
         {
           "name": "Puri",
           "quantity": "20",
           "unit": "pieces"
         }
       ],
       "steps": [
         {
           "text": "Prepare the pani by blending mint leaves",
           "heat": "None",
           "temperature": "Chilled",
           "time": "15 min"
         }
       ]
     }'
   ```

3. **Get recipe by ID:**
   ```bash
   curl http://localhost:3001/recipes/1
   ```

4. **Search recipes:**
   ```bash
   curl "http://localhost:3001/recipes/search?title=pasta&category=Main Course"
   ```

5. **Delete recipe:**
   ```bash
   curl -X DELETE http://localhost:3001/recipes/1
   ```

## Project Structure

```
src/
├── main/
│   ├── java/com/mealprep/
│   │   ├── controller/
│   │   │   └── RecipeController.java
│   │   ├── dto/
│   │   │   ├── RecipeRequest.java
│   │   │   ├── RecipeListRequest.java
│   │   │   ├── NutritionRequest.java
│   │   │   ├── IngredientRequest.java
│   │   │   └── StepRequest.java
│   │   ├── entity/
│   │   │   ├── Recipe.java
│   │   │   ├── Nutrition.java
│   │   │   ├── Ingredient.java
│   │   │   ├── Step.java
│   │   │   └── DifficultyLevel.java
│   │   ├── repository/
│   │   │   └── RecipeRepository.java
│   │   ├── service/
│   │   │   └── RecipeService.java
│   │   └── RecipeServiceApplication.java
│   └── resources/
│       └── application.properties
└── test/
```

## Technologies Used

- **Spring Boot 3.2.0**
- **Spring Data JPA**
- **H2 Database** (in-memory)
- **Maven**
- **Java 17**
- **Jakarta Validation**

## Notes

- The application uses an in-memory H2 database for development
- No authentication or security is implemented as requested
- All endpoints support CORS for cross-origin requests
- Input validation is implemented using Jakarta Validation annotations
