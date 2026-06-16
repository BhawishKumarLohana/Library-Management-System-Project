package com.example.assignment_03

import kotlinx.serialization.Serializable

@Serializable
data class Borrow(
    val _id: String? = null,
    val userId: String? = null,
    val bookId: String? = null,
    val borrowDate: String? = null,
    val dueDate: String? = null,
    val comment: String? = null,
    val status: String? = null,
    val createdAt: String? = null,
    val updatedAt: String? =  null
)

@Serializable
data class BorrowRequest(
    val returnDate: String
)
@Serializable
data class BorrowResponse(
    val body: Borrow
)