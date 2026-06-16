package com.example.assignment_03

import kotlinx.serialization.Serializable

@Serializable
data class BooksResponse(
    val body: BooksBody
)

@Serializable
data class BooksBody(
    val books: List<Book>
)
@Serializable
data class Book(
    val _id: String,
    val title: String? = null,
    val author: String? = null,
    val year: Int? = null,
    val publisher: String? = null,
    val coverImage: String? = null,
    val description: String? = null,
    val isbn: String? = null,
    val category: String? = null,
    val location: String? = null,
    val isHighlighted: Boolean,
    val createdAt: String,
    val updatedAt: String,
    val viewCount: Int,
)

@Serializable
data class BookDetailResponse(
    val body: Book,
    val _category: String? =  null,
    val hasBorrowed: Boolean
)