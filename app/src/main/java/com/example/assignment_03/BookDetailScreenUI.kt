package com.example.assignment_03

import android.os.Build
import android.widget.Toast
import androidx.annotation.RequiresApi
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Book
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import com.example.assignment_03.KtorClient.getReturnDateISO
import kotlinx.coroutines.launch

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun BookDetailScreenUI(
    bookId: String?,
    navController: NavController
) {
    val context = LocalContext.current

    var response by remember { mutableStateOf<BookDetailResponse?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()
    var isProcessing by remember { mutableStateOf(false) }
    var borrowInfo by remember { mutableStateOf<Borrow?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val durationOptions = listOf(
        "1 Week" to 7,
        "2 Weeks" to 14,
        "6 Weeks" to 42,
        "12 Weeks" to 84
    )
    var selectedDuration by remember { mutableStateOf(durationOptions[0]) }
    LaunchedEffect(bookId) {
        isLoading = true

        when (val result = KtorClient.getBookById(context, bookId ?: "")) {
            is ApiResult.Success -> {
                response = result.data
            }
            is ApiResult.Error -> {
                errorMessage = result.message
            }
        }

        isLoading = false
    }

    if (isLoading) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val data = response ?: return
    val book = data.body

    var isBorrowed by remember(data.hasBorrowed) {
        mutableStateOf(data.hasBorrowed)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Default.ArrowBack,
                contentDescription = null,
                modifier = Modifier.clickable { navController.popBackStack() }
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Book Detail", style = MaterialTheme.typography.titleLarge)
        }

        Spacer(modifier = Modifier.height(20.dp))

        if (!book.coverImage.isNullOrEmpty()) {
            AsyncImage(
                model = book.coverImage,
                contentDescription = book.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(12.dp))
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.LightGray),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Book, null, modifier = Modifier.size(60.dp))
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = book.title ?: "No Title",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(book.author ?: "Unknown", color = Color.Gray)
            data._category?.let { Text(it, color = Color.Gray) }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Year: ${book.year ?: "-"}", color = Color.Gray)
            Text("Shelf: ${book.location ?: "-"}", color = Color.Gray)
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("ISBN: ${book.isbn ?: "-"}", color = Color.Gray)
            Text("Publisher: ${book.publisher ?: "-"}", color = Color.Gray)
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = if (book.isHighlighted) "⭐ Highlighted" else "Standard",
                color = if (book.isHighlighted) Color(0xFFFFA000) else Color.Gray
            )
            Text("Views: ${book.viewCount}", color = Color.Gray)
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text("Created: ${book.createdAt}", color = Color.Gray)
        Text("Updated: ${book.updatedAt}", color = Color.Gray)

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = book.description ?: "No description available",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.weight(1f))

        if (!isBorrowed) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                "Borrow Duration",
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                durationOptions.forEach { option ->
                    FilterChip(
                        selected = selectedDuration == option,
                        onClick = { selectedDuration = option },
                        label = { Text(option.first) }
                    )
                }
            }
        }


        Button(
            onClick = {
                if (isProcessing) return@Button
                scope.launch {
                    isProcessing = true

                    try {
                        if (isBorrowed) {

                            val success = KtorClient.returnBook(context, book._id)

                            if (success != null) {
                                isBorrowed = false
                                borrowInfo = null
                                Toast.makeText(context, "Book returned successfully", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(context, "Return failed", Toast.LENGTH_SHORT).show()
                            }

                        } else {

                            val returnDate = getReturnDateISO(selectedDuration.second)
                            val borrowResult = KtorClient.borrowBook(context, book._id, returnDate)

                            if (borrowResult != null) {
                                isBorrowed = true
                                borrowInfo = borrowResult.body
                                Toast.makeText(context, "Book borrowed successfully", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(context, "Borrow failed", Toast.LENGTH_SHORT).show()
                            }
                        }

                    } catch (e: Exception) {
                        Toast.makeText(context, "Something went wrong", Toast.LENGTH_SHORT).show()
                    } finally {
                        isProcessing = false
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            enabled = !isProcessing
        ) {
            if (isProcessing) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp
                )
            } else {
                Text(if (isBorrowed) "Return" else "Borrow")
            }
        }
        Text(
            text = if (isBorrowed) "You currently have this book" else "Available to borrow",
            color = if (isBorrowed) Color(0xFF1565C0) else Color(0xFF2E7D32),
            fontWeight = FontWeight.Medium
        )
        if (isBorrowed && borrowInfo?.dueDate != null) {
            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Due date: ${borrowInfo?.dueDate}",
                color = Color.Gray,
                fontWeight = FontWeight.Medium
            )
        }
    }
}