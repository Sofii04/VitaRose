package com.example.vitarose.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [FavoriteRecipeEntity::class], version = 1, exportSchema = false)
abstract class VitaRoseDatabase : RoomDatabase() {
    abstract fun favoriteRecipeDao(): FavoriteRecipeDao

    companion object {
        @Volatile private var instance: VitaRoseDatabase? = null

        /** Una instancia por proceso evita conexiones Room duplicadas. */
        fun getInstance(context: Context): VitaRoseDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                VitaRoseDatabase::class.java,
                "vitarose.db"
            ).build().also { instance = it }
        }
    }
}
