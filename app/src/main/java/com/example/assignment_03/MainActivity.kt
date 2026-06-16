package com.example.assignment_03
import android.content.Context
import android.os.Build
import androidx.navigation.compose.NavHost
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import androidx.navigation.NavController
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.assignment_03.DataStoreInstance.DARK_MODE
import com.example.assignment_03.ui.theme.Assignment03Theme

@OptIn(ExperimentalMaterial3Api::class)
class MainActivity : ComponentActivity() {

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()







        setContent {
            val darkMode by DataStoreInstance.getBooleanPreferences(this, DARK_MODE)
                .collectAsState(initial = false)
            Assignment03Theme(darkTheme = darkMode == true) {

                val navController = rememberNavController()
                val context = LocalContext.current
                val token by DataStoreInstance.getToken(context)
                    .collectAsState(initial = null)

                LaunchedEffect(token) {
                    if (token.isNullOrEmpty()) {
                        navController.navigate("login") {
                            popUpTo(0) { inclusive = true }
                        }
                    } else {
                        navController.navigate("home") {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route

                        if (currentRoute != "login") {
                            BottomNavBar(navController)
                        }
                    }

                ) { innerPadding ->

                    NavHost(
                        navController = navController,

                        startDestination = if (token.isNullOrEmpty()) "login" else "home",

                        //startDestination = "login",

                        modifier = Modifier.padding(innerPadding)
                    ) {

                        composable("login") {
                            LoginScreen(navController)
                        }

                        composable("home") {
                            HomeScreen(navController = navController)
                        }
                        composable("search") {
                            SearchScreen(navController = navController)
                        }

                        composable("books") {
                            BooksScreen(navController=navController)
                        }
                        composable("bookDetail/{bookId}") { backStackEntry ->
                            val bookId = backStackEntry.arguments?.getString("bookId")
                            BookDetailScreenUI(bookId = bookId, navController = navController)
                        }

                        composable("profile") {
                            ProfileScreen(navController = navController)
                        }
                    }
                }
            }
        }
    }

}


//@OptIn(ExperimentalMaterial3Api::class)
//class MainActivity : ComponentActivity() {
//
//    @RequiresApi(Build.VERSION_CODES.O)
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        enableEdgeToEdge()
//
//        setContent {
//
//            val navController = rememberNavController()
//
//            Scaffold(
//                modifier = Modifier.fillMaxSize(),
//
//                bottomBar = {
//                    val currentRoute =
//                        navController.currentBackStackEntryAsState().value?.destination?.route
//
//                    if (currentRoute != "login") {
//                        BottomNavBar(navController)
//                    }
//                }
//
//            ) { innerPadding ->
//
//                NavHost(
//                    navController = navController,
//
//                    startDestination = "login",
//
//                    modifier = Modifier.padding(innerPadding)
//                ) {
//
//                    composable("login") {
//                        LoginScreen(navController)
//                    }
//
//                    composable("home") {
//                        HomeScreen()
//                    }
//
//                    composable("books") {
//                        BooksScreen(navController)
//                    }
//
//                    composable("bookDetail/{bookId}") { backStackEntry ->
//                        val bookId = backStackEntry.arguments?.getString("bookId")
//                        BookDetailScreenUI(bookId = bookId, navController = navController)
//                    }
//
//                    composable("profile") {
//                        ProfileScreen(navController = navController)
//                    }
//                }
//            }
//        }
//    }
//}
@Composable
fun BottomNavBar(navController: NavController) {
    val items = listOf("Home","Search" ,"Books", "Profile")
    val selectedItem = remember { mutableIntStateOf(0) }
    NavigationBar {
        items.forEachIndexed { index, item ->
            NavigationBarItem(
                icon = { Icon(
                    imageVector = when(item){
                        "Home"->Icons.Filled.Home
                        "Search"->Icons.Filled.Search
                        "Books"->Icons.Filled.MenuBook
                        "Profile"->Icons.Filled.Person
                        else -> { Icons.Filled.Favorite}
                    },
                    contentDescription = item
                )},
                label = { Text(item) },
                selected = selectedItem.intValue == index,
                onClick = {
                    selectedItem.intValue  = index
                    when (index) {
                        0 -> navController.navigate("home")
                        1 -> navController.navigate("search")
                        2 -> navController.navigate("books")
                        3 -> navController.navigate("profile")
                    }
                }
            )
        }
    }
}