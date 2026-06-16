package com.example.assignment_03

import android.os.Message
import kotlinx.serialization.Serializable

@Serializable
data class ReturnRequest(
    val comment:String? = null
)

@Serializable
data class ReturnResponseBody(
    val _id:String,
    val userId : String? = null,
    val bookId : String? = null,
    val borrowDate : String? = null,
    val returnDate : String? = null,
    val dueDate : String? = null,
    val comment: String? = null,
    val status : String? = null,
    val createdAt : String? = null,
    val updatedAt : String? = null
){}
@Serializable
data class ReturnResponse (
    val body: ReturnResponseBody,
    val message: String? = null
)