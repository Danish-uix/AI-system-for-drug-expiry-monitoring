package com.example.assignmnet

data class Person(
    val limit: Int,
    val skip: Int,
    val total: Int,
    val users: List<User>
)