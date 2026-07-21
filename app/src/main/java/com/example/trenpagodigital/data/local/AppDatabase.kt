package com.example.trenpagodigital.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface IncidenciaDao {
    @Insert
    suspend fun insert(incidencia: IncidenciaEntity)

    @Query("SELECT * FROM incidencias WHERE sincronizado = 0")
    suspend fun getPendientes(): List<IncidenciaEntity>

    @Query("UPDATE incidencias SET sincronizado = 1, id = :remoteId WHERE localId = :localId")
    suspend fun markAsSynced(localId: Int, remoteId: String)
}

@Database(entities = [IncidenciaEntity::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun incidenciaDao(): IncidenciaDao
}
