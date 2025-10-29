package com.nane.post4



import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface DataKewarnegaraanDAO{
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun insert(data_kewarganegaraan: Data_Kewarganegaraan)

    @Update
    fun update(data_kewarganegaraan: Data_Kewarganegaraan)

    @Delete
    fun Delete(data_kewarganegaraan: Data_Kewarganegaraan)

    @Query("SELECT * from data_kewarganegaraan ORDER BY nik ASC")
    fun getAllBarang(): LiveData<List<Data_Kewarganegaraan>>

    @Query("DELETE FROM data_kewarganegaraan")
    fun deleteAll()

    @Query("SELECT COUNT(*) FROM data_kewarganegaraan")
    fun getCount(): Int

    @Query("SELECT * FROM data_kewarganegaraan")
    fun getAll(): List<Data_Kewarganegaraan>


}