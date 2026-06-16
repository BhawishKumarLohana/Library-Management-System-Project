package com.example.assignment_03

import android.annotation.SuppressLint
import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import kotlinx.coroutines.launch


sealed class UiState<out T> {
    object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    object Empty : UiState<Nothing>()
    data class Error(val message: String) : UiState<Nothing>()
}


@SuppressLint("UnrememberedMutableState")
@Composable
fun HomeScreen(navController: NavController) {

    val context = LocalContext.current
    var errorMessage by mutableStateOf<String?>(null)

    val firstName by DataStoreInstance.getFirstName(context)
        .collectAsState(initial = "")

    val lastName by DataStoreInstance.getLastName(context)
        .collectAsState(initial = "")

    val fullName = "${firstName ?: ""} ${lastName ?: ""}".trim()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        // TOP BAR
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = "Home",
                style = MaterialTheme.typography.titleLarge
            )

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "Welcome,",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )

                Text(
                    text = fullName.ifBlank { "User" },
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        SectionTitle("Highlighted")
        HorizontalBooksPaginated(
            navController = navController,
            fetch = { page, limit ->
                KtorClient.getBooks(
                    context = context,
                    isHighlighted = true,
                    page = page,
                    limit = limit
                )
            }
        )

        SectionTitle("Latest")
        HorizontalBooksPaginated(
            navController = navController,
            fetch = { page, limit ->
                KtorClient.getLatestBooks(context, page, limit)
            }
        )

        SectionTitle("Trending")
        HorizontalBooksPaginated(
            navController = navController,
            fetch = { page, limit ->
                KtorClient.getTrendingBooks(context, page, limit)
            }
        )

        SectionTitle("Hot")
        HorizontalBooksPaginated(
            navController = navController,
            fetch = { page, limit ->
                KtorClient.getHotBooks(context, page, limit)
            }
        )
    }
}


@Composable
fun VerticalBooks(books: List<Book>, navController: NavController) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        books.forEach { book ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        navController.navigate("bookDetail/${book._id}")
                    }
            ) {
                AsyncImage(
                    model = book.coverImage,
                    contentDescription = null,
                    modifier = Modifier.size(60.dp)
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(book.title ?: "No Title")
                    Text(book.author ?: "", color = Color.Gray)
                }
            }
        }
    }
}


@SuppressLint("CoroutineCreationDuringComposition")
@Composable
fun HorizontalBooksPaginated(
    navController: NavController,
    fetch: suspend (page: Int, limit: Int) -> ApiResult<List<Book>>
) {
    val scope = rememberCoroutineScope()
    var uiState by remember { mutableStateOf<UiState<List<Book>>>(UiState.Loading) }
    var books by remember { mutableStateOf<List<Book>>(emptyList()) }

    var page by remember { mutableIntStateOf(1) }
    var isLoading by remember { mutableStateOf(false) }
    var hasMore by remember { mutableStateOf(true) }

    val listState = rememberLazyListState()

    suspend fun load(reset: Boolean = false) {
        if (isLoading || (!hasMore && !reset)) return

        isLoading = true

        if (reset) {
            page = 1
            hasMore = true
            books = emptyList()
            uiState = UiState.Loading
        }

        when (val result = fetch(page, 6)) {

            is ApiResult.Success -> {
                val newBooks = result.data

                if (newBooks.isEmpty()) {
                    if (books.isEmpty()) {
                        uiState = UiState.Empty
                    }
                    hasMore = false
                } else {
                    books = books + newBooks
                    page++
                    uiState = UiState.Success(books)
                }
            }

            is ApiResult.Error -> {
                Log.e("HorizontalBooks", result.message)

                if (books.isNotEmpty()) {
                    hasMore = false
                } else {
                    uiState = UiState.Error(result.message)
                }
            }
        }

        isLoading = false
    }

    LaunchedEffect(Unit) {
        load()
    }

    when (val state = uiState) {

        is UiState.Loading -> {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        is UiState.Empty -> {
            Text(
                text = "No books found",
                color = Color.Gray,
                modifier = Modifier.padding(8.dp)
            )
        }

        is UiState.Error -> {
            Column {
                Text(
                    text = state.message,
                    color = Color.Red
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Retry",
                    modifier = Modifier.clickable {
                        scope.launch { load(reset = true) }
                    },
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        is UiState.Success -> {
            LazyRow(
                state = listState,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                itemsIndexed(state.data) { index, book ->

                    if (index >= state.data.size - 2 && !isLoading && hasMore) {
                        scope.launch { load() }
                    }

                    BookItem(
                        title = book.title,
                        author = book.author,
                        coverImage = book.coverImage
                    ) {
                        navController.navigate("bookDetail/${book._id}")
                    }
                }

                if (isLoading) {
                    item {
                        CircularProgressIndicator(
                            modifier = Modifier
                                .size(40.dp)
                                .padding(8.dp)
                        )
                    }
                }
            }
        }
    }
}
@Composable
fun SectionTitle(title: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium)
    }
}