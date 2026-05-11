package org.example.project

data class OpenBoxRequest(
    val boxId: Int = 1955,
    val tokenFormat: Int = 2
)

data class OpenBoxResponse(
    val data: String?,
    val result: Int,
    val errorNumber: Int
)