package com.nane.post4

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "data_kewarganegaraan")
data class Data_Kewarganegaraan(
    @PrimaryKey
    val nik: String,

    @ColumnInfo
    val nama: String,

    @ColumnInfo
    val kabupaten: String,

    @ColumnInfo
    val kecamatan: String,

    @ColumnInfo
    val desa: String,

    @ColumnInfo
    val RT: Int,

    @ColumnInfo
    val RW: Int,

    @ColumnInfo
    val jk: String,

    @ColumnInfo
    val status_Menikah: String
)