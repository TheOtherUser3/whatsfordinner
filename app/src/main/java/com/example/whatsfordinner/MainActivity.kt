package com.example.whatsfordinner

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.IconButton

class MainActivity : ComponentActivity() {
    private val recipesViewModel: RecipesViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            WhatsForDinnerApp(recipesViewModel)
        }
    }
}

/** Routes sealed class */
sealed class Routes(val route: String, val label: String) {
    data object Home : Routes("home", "Home")
    data object Add : Routes("add", "Add")
    data object Detail : Routes("detail", "Detail") // use detail/{id}
    data object Settings : Routes("settings", "Settings")
}

/** Simple in-memory model */
data class Recipe(
    val id: Int,
    val title: String,
    val ingredients: List<String>,
    val steps: List<String>
)

/** ViewModel holding state across destinations */
class RecipesViewModel : ViewModel() {
    private var nextId = 3
    private val _recipes = androidx.compose.runtime.mutableStateListOf(
        Recipe(
            id = 1,
            title = "Pasta of Explosive Glory",
            ingredients = listOf("Pasta 200g", "Olive oil 2 tbsp", "Garlic 2 cloves", "Salt", "Pepper"),
            steps = listOf("Boil pasta", "Sauté garlic", "Toss with oil", "Season and serve")
        ),
        Recipe(
            id = 2,
            title = "Thunderclap Stir-Fry",
            ingredients = listOf("Chicken 250g", "Bell pepper", "Soy sauce 1 tbsp", "Ginger"),
            steps = listOf("Slice and prep", "Stir-fry hot", "Sauce and finish")
        )
    )
    val recipes: List<Recipe> get() = _recipes

    fun addRecipe(title: String, ingredientsBlock: String, stepsBlock: String): Int {
        val newId = nextId++
        val recipe = Recipe(
            id = newId,
            title = title.trim(),
            ingredients = ingredientsBlock.split('\n').map { it.trim() }.filter { it.isNotBlank() },
            steps = stepsBlock.split('\n').map { it.trim() }.filter { it.isNotBlank() }
        )
        _recipes.add(0, recipe)
        return newId
    }

    fun getRecipe(id: Int): Recipe? = _recipes.firstOrNull { it.id == id }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WhatsForDinnerApp(vm: RecipesViewModel = viewModel()) {
    val nav = rememberNavController()
    val backStack by nav.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route ?: Routes.Home.route
    val topTitle = when {
        currentRoute.startsWith(Routes.Detail.route) -> "Recipe Detail"
        currentRoute == Routes.Add.route -> "Add Recipe"
        currentRoute == Routes.Settings.route -> "Settings"
        else -> "What's for Dinner?"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(topTitle, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                scrollBehavior = rememberTopAppBarState().let { null }
            )
        },
        bottomBar = {
            BottomBar(nav = nav)
        }
    ) { innerPadding ->
        NavHost(
            navController = nav,
            startDestination = Routes.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Routes.Home.route) {
                HomeScreen(
                    recipes = vm.recipes,
                    onRecipeClick = { id ->
                        // navigate(route + "/{id}") style
                        nav.navigate("${Routes.Detail.route}/$id") {
                            launchSingleTop = true // prevent multiple copies of detail with same id tap-spam
                        }
                    }
                )
            }
            composable(
                route = "${Routes.Detail.route}/{id}",
                arguments = listOf(navArgument("id") { type = NavType.IntType })
            ) { entry ->
                val id = entry.arguments?.getInt("id") ?: -1
                val recipe = vm.getRecipe(id)
                DetailScreen(recipe = recipe, onBack = { nav.popBackStack() })
            }
            composable(Routes.Add.route) {
                AddRecipeScreen(
                    onSave = { title, ingredients, steps ->
                        val newId = vm.addRecipe(title, ingredients, steps)
                        // After adding, jump to its detail; keep Home beneath, drop Add from stack
                        nav.navigate("${Routes.Detail.route}/$newId") {
                            // Pop up to the start (Home) so back from Detail returns to Home, not Add
                            popUpTo(nav.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onCancel = { nav.popBackStack() }
                )
            }
            composable(Routes.Settings.route) {
                SettingsScreen()
            }
        }
    }
}

@Composable
fun BottomBar(nav: NavHostController) {
    val backStack by nav.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route

    NavigationBar {
        listOf(
            Triple(Routes.Home.route, Routes.Home.label, Icons.Filled.Home),
            Triple(Routes.Add.route, Routes.Add.label, Icons.Filled.Add),
            Triple(Routes.Settings.route, Routes.Settings.label, Icons.Filled.Settings)
        ).forEach { (route, label, icon) ->
            val selected = when {
                route == Routes.Home.route && currentRoute == Routes.Home.route -> true
                route == Routes.Add.route && currentRoute == Routes.Add.route -> true
                route == Routes.Settings.route && currentRoute == Routes.Settings.route -> true
                // Treat detail as part of Home for selection state
                route == Routes.Home.route && (currentRoute?.startsWith(Routes.Detail.route) == true) -> true
                else -> false
            }
            NavigationBarItem(
                selected = selected,
                onClick = {
                    nav.navigate(route) {
                        // Keep only a single copy of each top-level destination
                        popUpTo(nav.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = { Icon(icon, contentDescription = label) },
                label = { Text(label) }
            )
        }
    }
}

/** HOME — LazyColumn of recipe names */
@Composable
fun HomeScreen(
    recipes: List<Recipe>,
    onRecipeClick: (Int) -> Unit
) {
    if (recipes.isEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text("No recipes yet… Add one with the Add tab!", style = MaterialTheme.typography.titleMedium)
        }
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(recipes, key = { it.id }) { r ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    onClick = { onRecipeClick(r.id) }
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(r.title, style = MaterialTheme.typography.titleLarge)
                        if (r.ingredients.isNotEmpty()) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "Ingredients: ${r.ingredients.joinToString(", ")}",
                                style = MaterialTheme.typography.bodyMedium,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

/** DETAIL — Full recipe display from route arg */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(recipe: Recipe?, onBack: () -> Unit) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(recipe?.title ?: "Recipe Details") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            if (recipe == null) {
                Text(
                    "Recipe not found. (Did the mana misfire?)",
                    style = MaterialTheme.typography.titleMedium
                )
                return@Scaffold
            }

            Text(recipe.title, style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(12.dp))

            Text("Ingredients", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(4.dp))
            recipe.ingredients.forEach { item ->
                Text("• $item", style = MaterialTheme.typography.bodyLarge)
            }

            Spacer(Modifier.height(16.dp))

            Text("Steps", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(4.dp))
            recipe.steps.forEachIndexed { idx, step ->
                Text("${idx + 1}. $step", style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}


/** ADD — Simple form with state; on save navigates with popUpTo + launchSingleTop */
@Composable
fun AddRecipeScreen(
    onSave: (title: String, ingredients: String, steps: String) -> Unit,
    onCancel: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var ingredients by remember { mutableStateOf("") }
    var steps by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Top
    ) {
        Text("New Recipe", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(12.dp))

        TextField(
            value = title,
            onValueChange = { title = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Title") },
            singleLine = true
        )
        Spacer(Modifier.height(12.dp))

        TextField(
            value = ingredients,
            onValueChange = { ingredients = it },
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp),
            label = { Text("Ingredients (one per line)") }
        )
        Spacer(Modifier.height(12.dp))

        TextField(
            value = steps,
            onValueChange = { steps = it },
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp),
            label = { Text("Steps (one per line)") }
        )
        Spacer(Modifier.height(16.dp))

        RowButtons(
            onSave = {
                if (title.isBlank()) return@RowButtons
                onSave(title, ingredients, steps)
            },
            onCancel = onCancel
        )
    }
}

@Composable
private fun RowButtons(onSave: () -> Unit, onCancel: () -> Unit) {
    Column {
        Button(onClick = onSave, modifier = Modifier.fillMaxWidth()) {
            Text("Save")
        }
        Spacer(Modifier.height(8.dp))
        Button(onClick = onCancel, modifier = Modifier.fillMaxWidth()) {
            Text("Cancel")
        }
    }
}

/** SETTINGS — Placeholder */
@Composable
fun SettingsScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("Settings", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(8.dp))
        Text(
            "Nothing to tweak yet. Try adding more recipes or refining the arcane flavor texts. "

        )
    }
}
