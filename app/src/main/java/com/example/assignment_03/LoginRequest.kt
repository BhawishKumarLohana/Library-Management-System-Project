package com.example.assignment_03

import kotlinx.serialization.Serializable


@Serializable
data class LoginRequest(
    val email:String,
    val password:String,
    val isRember: Boolean
)

@Serializable
data class LoginResponse(
    val token:String,
    val user: User
)

@Serializable
data class User(
    val _id:String,
    val email:String,
    val firstName:String,
    val lastName:String,
    val role: String,
    val createdAt:String,
    val updatedAt:String
)
//{
//    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJfaWQiOiI2OTFkZDdhOGZmMjA2NDFjYjY5NWUyNmEiLCJlbWFpbCI6Ikh1bWFuQWRtaW5AZ21haWwuY29tIiwiX3Bhc3N3b3JkIjoiYSIsImZpcnN0TmFtZSI6InRlc3QiLCJsYXN0TmFtZSI6IiIsInJvbGUiOiJhZG1pbiIsImNyZWF0ZWRBdCI6IjIwMjUtMTEtMTlUMTQ6NDM6NTIuMzE0WiIsInVwZGF0ZWRBdCI6IjIwMjYtMDQtMTdUMDg6MTE6MjcuMjY1WiIsImlhdCI6MTc3NjYwNDg2OCwiZXhwIjoxNzc2NjkxMjY4fQ._qpb75Gj_wGBDinZTBf1JeT1C7XqMfp5lzZBTpwJnKs",
//    "user": {
//    "_id": "691dd7a8ff20641cb695e26a",
//    "email": "HumanAdmin@gmail.com",
//    "firstName": "test",
//    "lastName": "",
//    "role": "admin",
//    "createdAt": "2025-11-19T14:43:52.314Z",
//    "updatedAt": "2026-04-17T08:11:27.265Z"
//}
