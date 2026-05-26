package com.money.management.app.di

import android.content.Context
import androidx.room.Room
import com.money.management.app.data.local.db.MoneyDatabase
import com.money.management.app.data.local.db.dao.TransactionDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): MoneyDatabase {
        return Room.databaseBuilder(
            context,
            MoneyDatabase::class.java,
            "money_management_db"
        ).fallbackToDestructiveMigration().build()
    }

    @Provides
    @Singleton
    fun provideTransactionDao(db: MoneyDatabase): TransactionDao {
        return db.transactionDao()
    }
}
