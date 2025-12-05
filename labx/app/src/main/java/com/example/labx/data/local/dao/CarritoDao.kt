package com.example.labx.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.labx.data.local.entity.CarritoItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CarritoDao {

    @Query("SELECT * FROM carrito")
    fun obtenerCarrito(): Flow<List<CarritoItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun agregarProducto(producto: CarritoItemEntity)

    /**
     * 🔵 MODIFICADO: Se usa @Update para asegurar que todos los campos se actualicen,
     * incluyendo el precio total.
     */
    @Update
    suspend fun actualizarProducto(producto: CarritoItemEntity)

    @Delete
    suspend fun eliminarProducto(producto: CarritoItemEntity)

    @Query("DELETE FROM carrito")
    suspend fun vaciarCarrito()

    @Query("SELECT * FROM carrito WHERE productoId = :productoId LIMIT 1")
    suspend fun obtenerProductoPorId(productoId: Int): CarritoItemEntity?
}
