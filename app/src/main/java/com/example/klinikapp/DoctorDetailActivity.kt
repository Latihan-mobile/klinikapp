package com.example.klinikapp

import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class DoctorDetailActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_doctor_detail)

        val jadwal = intent.getSerializableExtra("jadwal") as? Jadwal
        if (jadwal == null) {
            Toast.makeText(this, "Data tidak ditemukan", Toast.LENGTH_SHORT).show()
            return
        }


        val tvNama = findViewById<TextView>(R.id.tvNamaDokter)
        val tvSpesialis = findViewById<TextView>(R.id.tvSpesialisasi)
        val tvAlamat = findViewById<TextView>(R.id.tvAlamat)
        val tvHari = findViewById<TextView>(R.id.tvHari)
        val tvJam = findViewById<TextView>(R.id.tvJam)
        val tvTelepon = findViewById<TextView>(R.id.tvTelepon)

        tvNama.text = jadwal.dokter?.nama ?: "-"
        tvSpesialis.text = jadwal.dokter?.spesialisasi ?: "-"
        tvAlamat.text = jadwal.dokter?.alamat ?: "-"
        tvHari.text = jadwal.hari
        tvJam.text = "${jadwal.jamMulai} - ${jadwal.jamSelesai}"
        tvTelepon.text = jadwal.dokter?.noTelepon ?: "-"
    }
}
