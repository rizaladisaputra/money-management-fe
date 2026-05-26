package com.money.management.app.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.money.management.app.data.local.db.dao.TransactionDao
import com.money.management.app.data.local.db.entity.TransactionEntity

@Database(entities = [TransactionEntity::class], version = 1, exportSchema = false)
abstract class MoneyDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao
}
