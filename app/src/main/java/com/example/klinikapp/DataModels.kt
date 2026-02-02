package com.example.klinikapp

import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class Dokter(
    @SerializedName("id_dokter")
    val id: String?,
    val nama: String?,
    val spesialisasi: String?,
    @SerializedName("no_telepon")
    val noTelepon: String?,
    val alamat: String?,
    @SerializedName("status_aktif")
    val statusAktif: String?
) : Serializable

data class Jadwal(
    @SerializedName("id_jadwal")
    val id: Int,
    @SerializedName("id_dokter")
    val idDokter: String?,
    val hari: String?,
    @SerializedName("jam_mulai")
    val jamMulai: String?,
    @SerializedName("jam_selesai")
    val jamSelesai: String?,
    var dokter: Dokter? = null
) : Serializable
