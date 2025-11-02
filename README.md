# What’s for Dinner? – Multi-Screen Recipe App with Navigation and State Management

This project demonstrates a **multi-screen Jetpack Compose (Material 3)** application for browsing, viewing, and adding user-defined recipes.  
It uses a **NavHostController** and a sealed **Routes** class for clear navigation structure, while maintaining in-memory recipe data inside a **ViewModel**.  
The app showcases controlled backstack behavior, route arguments, and consistent Material 3 design across all screens.

---

## Features
- **Three Screens with Navigation**  
  Includes a Home screen (recipe list), Add Recipe screen (form), and Detail screen (full recipe view).
- **Recipe Persistence in Memory**  
  Recipes are stored in a ViewModel using `mutableStateListOf()` and remain available during configuration changes.
- **Route Arguments & Backstack Control**  
  Navigates with `navigate("detail/{id}")` and retrieves arguments via `backStackEntry`.  
  Uses `popUpTo()` and `launchSingleTop` to prevent duplicate destinations.
- **Add Recipe Form**  
  Simple form for adding a new recipe, including title, ingredients, and steps.
- **Detail Screen with Back Navigation**  
  Displays full recipe details with a Material 3 top app bar and back arrow to return to the Home screen.
- **Bottom Navigation Bar**  
  Persistent bottom bar for “Home,” “Add,” and “Settings,” ensuring consistent navigation across screens.
- **Material 3 UI**  
  All screens use Scaffold layouts, TopAppBars, Buttons, and Cards for a clean, modern appearance.

---

## Technologies Used
- Jetpack Compose (Material 3)
- Navigation-Compose (`NavHost`, `NavController`, `Routes`)
- ViewModel for state persistence
- Kotlin State management with `mutableStateListOf`
- Scaffold + LazyColumn + Cards
- Controlled backstack and route arguments

---

## AI Usage & Reflection
This app was developed with assistance from **OpenAI’s ChatGPT (GPT-5, October 2025)** to accelerate layout creation and ensure proper navigation setup. 
As with everything when I sue AI, I consulted the AI for ideas for design implementation, then used it to help me write boilerplate code much faster.  Sometimes I took its ideas,
other times I used it's ideas to inspire my own ideas, and other times I completely rejected its ideas.  But it helped me quite a bit in getting the code written.
AI helped generate the initial `NavHost` structure and screen scaffolds, while my personal review ensured correct argument handling and backstack control.

**Where AI misunderstood navigation:**  
Early AI drafts placed `rememberNavController()` inside child composables such as the Detail screen, which would have created new navigation controllers detached from the main backstack—causing `popBackStack()` to fail.  
I corrected this by defining the single `NavController` at the app level and passing navigation actions (like `onBack`) downward.  
This guarantees one consistent navigation graph and prevents duplicate destinations.
