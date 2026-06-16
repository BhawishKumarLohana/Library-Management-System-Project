package com.example.assignment_03

import android.annotation.SuppressLint
import android.content.Context
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
data class BookUI(
    val book: Book,
    val hasBorrowed: Boolean
)

class SearchViewModel : ViewModel() {

    var query by mutableStateOf("")
    var books by mutableStateOf<List<BookUI>>(emptyList())
    var page by mutableStateOf(1)
    var isLoading by mutableStateOf(false)
    var hasMore by mutableStateOf(true)

    var categories by mutableStateOf<List<String>>(emptyList())
    var selectedCategory by mutableStateOf<String?>(null)

    var sortField by mutableStateOf<String?>(null)
    var sortOrder by mutableStateOf("desc")

    var errorMessage by mutableStateOf<String?>(null)


    suspend fun searchBooks(context: Context, reset: Boolean = false) {
        if (isLoading || (!hasMore && !reset)) return

        isLoading = true

        if (reset) {
            page = 1
            books = emptyList()
            hasMore = true
        }

        when (val result = KtorClient.getBooks(
            context = context,
            page = page,
            limit = 10,
            keyword = query.takeIf { it.isNotBlank() },
            category = selectedCategory,
            sortBy = sortField,
            sortOrder = sortOrder
        )) {

            is ApiResult.Success -> {

                val newBooks = result.data

                if (newBooks.isEmpty()) {
                    hasMore = false
                } else {

                    val enriched = coroutineScope {
                        newBooks.map { book ->
                            async {

                                val hasBorrowed = when (val result =
                                    KtorClient.getBookById(context, book._id)
                                ) {
                                    is ApiResult.Success -> result.data.hasBorrowed
                                    is ApiResult.Error -> {
                                        Log.e("Search", "Detail fetch failed: ${result.message}")
                                        false
                                    }
                                }

                                BookUI(book, hasBorrowed)
                            }
                        }.awaitAll()
                    }

                    books = books + enriched
                    page++
                }
            }

            is ApiResult.Error -> {
                Log.e("Search", result.message)
                errorMessage = result.message
            }
        }

        isLoading = false
    }

    // Load all categories
    suspend fun loadCategories(context: Context) {
        if (categories.isNotEmpty()) return

        val all = mutableListOf<Book>()
        var page = 1

        while (true) {

            when (val result = KtorClient.getBooks(
                context = context,
                page = page,
                limit = 1200,
                keyword = null
            )) {

                is ApiResult.Success -> {
                    val data = result.data

                    if (data.isEmpty()) break

                    all.addAll(data)
                    page++
                }

                is ApiResult.Error -> {
                    Log.e("SearchVM", "Category load failed: ${result.message}")
                    errorMessage = result.message

                    break
                }
            }
        }

        categories = all
            .mapNotNull { it.category }
            .distinct()
            .sorted()
    }
}

@SuppressLint("CoroutineCreationDuringComposition", "ContextCastToActivity")
@Composable
fun SearchScreen(navController: NavController) {

    val viewModel: SearchViewModel = viewModel(LocalContext.current as ComponentActivity)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val query = viewModel.query
    val books = viewModel.books
    val isLoading = viewModel.isLoading
    val categories = viewModel.categories

    var sortExpanded by remember { mutableStateOf(false) }
    val errorMessage = viewModel.errorMessage
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.loadCategories(context)

        if (books.isEmpty()) {
            viewModel.searchBooks(context, reset = true)
        }
    }
    LaunchedEffect(Unit) {
        snapshotFlow { viewModel.errorMessage }
            .collect { message ->
                message?.let {
                    snackbarHostState.showSnackbar(it)
                    viewModel.errorMessage = null
                }
            }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {

            OutlinedTextField(
                value = query,
                onValueChange = {
                    viewModel.query = it
                    scope.launch {
                        viewModel.searchBooks(context, reset = true)
                    }
                },
                placeholder = { Text("Search books") },
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = null)
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Box {
                    OutlinedButton(
                        onClick = { sortExpanded = true }
                    ) {
                        Text(
                            text = viewModel.sortField?.let {
                                when (it) {
                                    "createdAt" -> "Created"
                                    "updatedAt" -> "Updated"
                                    "viewCount" -> "Views"
                                    else -> "Sort"
                                }
                            } ?: "Sort"
                        )
                    }

                    DropdownMenu(
                        expanded = sortExpanded,
                        onDismissRequest = { sortExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Created At") },
                            onClick = {
                                viewModel.sortField = "createdAt"
                                sortExpanded = false
                                scope.launch { viewModel.searchBooks(context, reset = true) }
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Updated At") },
                            onClick = {
                                viewModel.sortField = "updatedAt"
                                sortExpanded = false
                                scope.launch { viewModel.searchBooks(context, reset = true) }
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("View Count") },
                            onClick = {
                                viewModel.sortField = "viewCount"
                                sortExpanded = false
                                scope.launch { viewModel.searchBooks(context, reset = true) }
                            }
                        )
                    }
                }

                OutlinedButton(
                    onClick = {
                        viewModel.sortOrder =
                            if (viewModel.sortOrder == "asc") "desc" else "asc"
                        scope.launch { viewModel.searchBooks(context, reset = true) }
                    }
                ) {
                    Text(
                        if (viewModel.sortOrder == "asc") "Asc " else "Desc "
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                TextButton(
                    onClick = {
                        viewModel.query = ""
                        viewModel.selectedCategory = null
                        viewModel.sortField = null
                        viewModel.sortOrder = "desc"

                        scope.launch {
                            viewModel.searchBooks(context, reset = true)
                        }
                    },
                    enabled = viewModel.query.isNotBlank() ||
                            viewModel.selectedCategory != null ||
                            viewModel.sortField != null
                ) {
                    Text("Reset")
                }
            }



            Spacer(modifier = Modifier.height(12.dp))


            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                item {
                    CategoryChip(
                        text = "All",
                        selected = viewModel.selectedCategory == null
                    ) {
                        viewModel.selectedCategory = null
                        scope.launch {
                            viewModel.searchBooks(context, reset = true)
                        }
                    }
                }

                items(categories) { category ->
                    CategoryChip(
                        text = category,
                        selected = viewModel.selectedCategory == category
                    ) {
                        viewModel.selectedCategory = category
                        scope.launch {
                            viewModel.searchBooks(context, reset = true)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {

                itemsIndexed(books) { index, bookUI ->

                    if (index >= books.size - 2 && !isLoading) {
                        scope.launch {
                            viewModel.searchBooks(context)
                        }
                    }

                    BookListItem(
                        book = bookUI.book,
                        status = if (bookUI.hasBorrowed) "checked_out" else "available",
                        onClick = {
                            navController.navigate("bookDetail/${bookUI.book._id}")
                        }
                    )
                }

                if (isLoading) {
                    item {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                }
            }


        }

    }
}
@Composable
fun BookListItem(
    book: Book,
    status: String,
    onClick: () -> Unit
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {

        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            //  Cover
            if (!book.coverImage.isNullOrEmpty()) {
                AsyncImage(
                    model = book.coverImage,
                    contentDescription = null,
                    modifier = Modifier
                        .size(70.dp)
                        .clip(RoundedCornerShape(10.dp)),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(70.dp)
                        .background(Color.LightGray, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Book, null, tint = Color.DarkGray)
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    book.title ?: "No Title",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    maxLines = 2
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    book.author ?: "Unknown",
                    color = Color.Gray,
                    fontSize = 13.sp
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            StatusChip(status)
        }
    }
}
@Composable
fun StatusChip(status: String) {

    val (text, bgColor, textColor) = when (status) {
        "available" -> Triple("Available", Color(0xFFE8F5E9), Color(0xFF2E7D32))
        "checked_out" -> Triple("Checked out", Color(0xFFE3F2FD), Color(0xFF1565C0))
        else -> Triple("Borrow", Color.LightGray, Color.Black)
    }

    Box(
        modifier = Modifier
            .background(bgColor, RoundedCornerShape(20.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(text, color = textColor, fontSize = 12.sp)
    }
}
@Composable
fun CategoryChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Text(
                text = text,
                maxLines = 1
            )
        }
    )
}
