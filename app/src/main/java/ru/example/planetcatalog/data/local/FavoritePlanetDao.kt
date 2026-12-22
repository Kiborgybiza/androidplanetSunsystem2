package ru.example.planetcatalog.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoritePlanetDao {
    /** Flow автоматически отправит новый список после добавления или удаления. */
    @Query("SELECT * FROM favorite_planets ORDER BY id")
    fun observeAll(): Flow<List<FavoritePlanetEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_planets WHERE id = :planetId)")
    suspend fun isFavorite(planetId: Int): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(planet: FavoritePlanetEntity)

    @Query("DELETE FROM favorite_planets WHERE id = :planetId")
    suspend fun deleteById(planetId: Int)
}
