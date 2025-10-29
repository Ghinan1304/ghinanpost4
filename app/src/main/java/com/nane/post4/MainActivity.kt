package com.nane.post4

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.nane.post4.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var database: DatabaseKewarganegaraan

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Inisialisasi database Room
        database = DatabaseKewarganegaraan.getDatabase(this)

        // Inisialisasi Spinner
        val adapter = ArrayAdapter.createFromResource(
            this,
            R.array.status_array,
            android.R.layout.simple_spinner_item
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.statusPernikahan.adapter = adapter

        // Tombol Simpan
        binding.simpan.setOnClickListener { simpanData() }

        // Tombol Reset
        binding.reset.setOnClickListener { hapusSemuaData() }

        // Tampilkan data saat pertama kali dibuka
        tampilkanDataWarga()
    }

    private fun simpanData() {
        // Ambil semua input
        val nik = binding.nik.text.toString()
        val nama = binding.fullname.text.toString()
        val kabupaten = binding.kabupaten.text.toString()
        val kecamatan = binding.kecamatan.text.toString()
        val desa = binding.desa.text.toString()
        val rt = binding.rt.text.toString()
        val rw = binding.rw.text.toString()
        val jk = when {
            binding.radioButton.isChecked -> "Laki-laki"
            binding.radioButton2.isChecked -> "Perempuan"
            else -> ""
        }
        val statusMenikah = binding.statusPernikahan.selectedItem.toString()

        // Validasi semua field
        if (nik.isBlank() || nama.isBlank() || kabupaten.isBlank() ||
            kecamatan.isBlank() || desa.isBlank() || rt.isBlank() ||
            rw.isBlank() || jk.isBlank()
        ) {
            Toast.makeText(this, "Semua data harus di isi", Toast.LENGTH_SHORT).show()
            return
        }

        // Validasi angka RT & RW
        val rtInt = rt.toIntOrNull()
        val rwInt = rw.toIntOrNull()
        if (rtInt == null || rwInt == null) {
            Toast.makeText(this, "RT dan RW harus berupa angka!", Toast.LENGTH_SHORT).show()
            return
        }

        // Buat objek entitas
        val data = Data_Kewarganegaraan(
            nik = nik,
            nama = nama,
            kabupaten = kabupaten,
            kecamatan = kecamatan,
            desa = desa,
            RT = rtInt,
            RW = rwInt,
            jk = jk,
            status_Menikah = statusMenikah
        )

        // Simpan ke database (di background thread)
        DatabaseKewarganegaraan.databaseWriteExecutor.execute {
            // Insert data baru
            database.dataKewarganegaraanDAO().insert(data)

            // Update tampilan data
            runOnUiThread {
                kosongkanForm()
                tampilkanDataWarga()
                Toast.makeText(this, "Data berhasil disimpan!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun hapusSemuaData() {
        // Jalankan penghapusan di background thread
        DatabaseKewarganegaraan.databaseWriteExecutor.execute {
            database.dataKewarganegaraanDAO().deleteAll()

            // Update UI di main thread
            runOnUiThread {
                kosongkanForm()
                tampilkanDataWarga()
                Toast.makeText(this, "Semua data berhasil dihapus!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun tampilkanDataWarga() {
        DatabaseKewarganegaraan.databaseWriteExecutor.execute {
            val daftarWarga = database.dataKewarganegaraanDAO().getAll()

            runOnUiThread {
                if (daftarWarga.isEmpty()) {
                    binding.textView4.apply {
                        visibility = View.VISIBLE
                        text = """
                               DAFTAR WARGA NEGARA:
                               
                               Belum ada data warga yang disimpan.
                                """.trimIndent()
                    }
                } else {
                    val teksBuilder = StringBuilder()
                    teksBuilder.append("DAFTAR WARGA NEGARA\n\n")
                    daftarWarga.forEachIndexed { index, data ->
                        teksBuilder.append(
                            "${index + 1}. ${data.nama} (${data.jk}) - ${data.status_Menikah}\n" +
                                    "NIK: ${data.nik}\n" +
                                    "Alamat: RT ${data.RT}/RW${data.RW}, ${data.kabupaten}, ${data.kecamatan}, ${data.desa}\n\n"
                        )
                    }
                    binding.textView4.apply {
                        visibility = View.VISIBLE
                        text = teksBuilder.toString().trim()
                    }
                }
            }
        }
    }

    private fun kosongkanForm() {
        binding.apply {
            nik.text?.clear()
            fullname.text?.clear()
            kabupaten.text?.clear()
            kecamatan.text?.clear()
            desa.text?.clear()
            rt.text?.clear()
            rw.text?.clear()
            radioButton.isChecked = false
            radioButton2.isChecked = false
            statusPernikahan.setSelection(0)
        }
    }
}