package com.example.assignment_03


import android.content.Context
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.accept
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.serialization.json.Json

sealed class ApiResult<T> {
    data class Success<T>(val data: T) : ApiResult<T>()
    data class Error<T>(val message: String) : ApiResult<T>()
}
object KtorClient {
    val httpClient = HttpClient {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                isLenient = true
            })
        }
        defaultRequest {
            accept(ContentType.Application.Json)
        }
    }

    suspend fun getBooks(
        context: Context,
        keyword: String? = null,
        category: String? = null,
        location: String? = null,
        isHighlighted: Boolean? = null,
        sortBy: String? = null,
        sortOrder: String? = null,
        page: Int? = null,
        limit: Int? = null
    ): ApiResult<List<Book>> {

        return try {
            val token = DataStoreInstance.getToken(context).firstOrNull()

            val response: BooksResponse =
                httpClient.get("https://book-api-2026-ea.azurewebsites.net/api/books") {

                    keyword?.let { parameter("keyword", it) }
                    category?.let { parameter("category", it) }
                    location?.let { parameter("location", it) }
                    isHighlighted?.let { parameter("isHighlighted", it) }
                    sortBy?.let { parameter("sortBy", it) }
                    sortOrder?.let { parameter("sortOrder", it) }
                    page?.let { parameter("page", it) }
                    limit?.let { parameter("limit", it) }

                    token?.let {
                        header("Authorization", "Bearer $it")
                    }
                }.body()

            ApiResult.Success(response.body.books)

        } catch (e: Exception) {

            Log.e("KtorClient", "Error fetching books: ${e.message}", e)

            ApiResult.Error(
                message = "Something went wrong while fetching books"
            )
        }
    }

    suspend fun getLatestBooks(
        context: Context,
        page: Int? = 1,
        limit: Int? = 6
    ): ApiResult<List<Book>> {

        return try {
            val token = DataStoreInstance.getToken(context).firstOrNull()

            val response: BooksResponse =
                httpClient.get("https://book-api-2026-ea.azurewebsites.net/api/books/latest") {

                    page?.let { parameter("page", it) }
                    limit?.let { parameter("limit", it) }

                    token?.let {
                        header("Authorization", "Bearer $it")
                    }
                }.body()

            ApiResult.Success(response.body.books)

        } catch (e: Exception) {

            Log.e("KtorClient", "Error fetching latest books ${e.message}", e)

            ApiResult.Error(
                message = "Failed to fetch latest books"
            )
        }
    }
    suspend fun getTrendingBooks(
        context: Context,
        page: Int? = 1,
        limit: Int? = 6
    ): ApiResult<List<Book>> {

        return try {
            val token = DataStoreInstance.getToken(context).firstOrNull()

            val response: BooksResponse =
                httpClient.get("https://book-api-2026-ea.azurewebsites.net/api/books/trending") {

                    page?.let { parameter("page", it) }
                    limit?.let { parameter("limit", it) }

                    token?.let {
                        header("Authorization", "Bearer $it")
                    }
                }.body()

            ApiResult.Success(response.body.books)

        } catch (e: Exception) {

            Log.e("KtorClient", "Error fetching trending books ${e.message}", e)

            ApiResult.Error(
                message = "Failed to fetch trending books"
            )
        }
    }
    suspend fun getHotBooks(
        context: Context,
        page: Int? = 1,
        limit: Int? = 6
    ): ApiResult<List<Book>> {

        return try {
            val token = DataStoreInstance.getToken(context).firstOrNull()

            val response: BooksResponse =
                httpClient.get("https://book-api-2026-ea.azurewebsites.net/api/books/hot/") {

                    page?.let { parameter("page", it) }
                    limit?.let { parameter("limit", it) }

                    token?.let {
                        header("Authorization", "Bearer $it")
                    }
                }.body()

            ApiResult.Success(response.body.books)

        } catch (e: Exception) {

            Log.e("KtorClient", "Error fetching hot books ${e.message}", e)

            ApiResult.Error(
                message =  "Failed to fetch hot books"
            )
        }
    }


    suspend fun login(
        email: String,
        password: String
    ): ApiResult<LoginResponse> {

        return try {

            val response = httpClient.post("https://book-api-2026-ea.azurewebsites.net/api/auth/login") {
                contentType(ContentType.Application.Json)
                setBody(
                    LoginRequest(
                        email = email,
                        password = password,
                        isRember = false
                    )
                )
            }

            val body: LoginResponse = response.body()

            ApiResult.Success(body)

        } catch (e: Exception) {

            Log.e("KtorClient", "Login failed: ${e.message}", e)

            ApiResult.Error(
                message = "Login Failed"
            )
        }
    }
    suspend fun getBookById(
        context: Context,
        id: String?
    ): ApiResult<BookDetailResponse> {

        return try {
            val token = DataStoreInstance.getToken(context).firstOrNull()

            val response: BookDetailResponse =
                httpClient.get("https://book-api-2026-ea.azurewebsites.net/api/books/$id") {
                    token?.let {
                        header("Authorization", "Bearer $it")
                    }
                }.body()

            ApiResult.Success(response)

        } catch (e: Exception) {

            Log.e("KtorClient", "Error fetching book detail: ${e.message}", e)

            ApiResult.Error(
                message = "Couldn't load book details. Please try again."
            )
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    suspend fun borrowBook(context: Context, id: String,returnDate : String): BorrowResponse? {
        return try {
            val token = DataStoreInstance.getToken(context).firstOrNull()

            val response: BorrowResponse =
                httpClient.post("https://book-api-2026-ea.azurewebsites.net/api/books/$id/borrow") {

                    contentType(ContentType.Application.Json)

                    token?.let {
                        header("Authorization", "Bearer $it")
                    }

                    setBody(
                        BorrowRequest(returnDate = returnDate)
                    )
                }.body()

            println("MEOW"+response)


            response


        } catch (e: Exception) {
            Log.e("KtorClient", "Borrow failed: ${e.message}", e)
            null
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun getReturnDateISO(second: Int): String {
        val formatter = java.time.format.DateTimeFormatter.ISO_INSTANT
        return java.time.Instant.now()
            .plus(java.time.Duration.ofDays(7))
            .toString()
    }

    suspend fun returnBook(context: Context, id: String): ReturnResponse? {
        return try {
            val token = DataStoreInstance.getToken(context).firstOrNull()

            val response: ReturnResponse =
                httpClient.post("https://book-api-2026-ea.azurewebsites.net/api/books/$id/return") {
                    contentType(ContentType.Application.Json)
                    token?.let {
                        header("Authorization", "Bearer $it")
                    }
                    setBody(
                        ReturnRequest(comment = "No Comment")
                    )
                }.body()

            response

        } catch (e: Exception) {
            Log.e("KtorClient", "Return failed: ${e.message}", e)
            null
        }
    }
    suspend fun fetchBooksWithStatus(
    context: Context,
    books: List<Book>
): List<BookUI> {

    return coroutineScope {

        books.map { book ->

            async {

                val hasBorrowed = when (val result =
                    KtorClient.getBookById(context, book._id)
                ) {
                    is ApiResult.Success -> result.data.hasBorrowed
                    is ApiResult.Error -> false
                }

                BookUI(
                    book = book,
                    hasBorrowed = hasBorrowed
                )
            }

        }.awaitAll()
    }
}

}

