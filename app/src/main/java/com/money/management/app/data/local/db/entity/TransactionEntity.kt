package com.money.management.app.data.local.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions_cache")
data class TransactionEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val categoryId: String,
    val categoryName: String,
    val categoryColor: String,
    val type: String,
    val amount: Double,
    val description: String,
    val date: String,
    val referenceId: String?,
    val createdAt: String
)
