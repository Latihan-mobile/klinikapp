package com.example.klinikapp

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.ProgressBar
import android.widget.SearchView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import java.io.IOException
import java.util.Locale

class DoctorScheduleActivity : AppCompatActivity() {

    private lateinit var listView: ListView
    private lateinit var searchView: SearchView
    private lateinit var progressBar: ProgressBar
    private lateinit var errorLayout: LinearLayout
    private lateinit var retryButton: Button
    private lateinit var backButton: ImageButton
    private lateinit var logoutButton: Button

    private var combinedJadwalList = listOf<Jadwal>()
    private lateinit var adapter: JadwalAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_doctor_schedule)

        listView = findViewById(R.id.listView)
        searchView = findViewById(R.id.searchView)
        progressBar = findViewById(R.id.progressBar)
        errorLayout = findViewById(R.id.errorLayout)
        retryButton = findViewById(R.id.retryButton)
        backButton = findViewById(R.id.backButton)
        logoutButton = findViewById(R.id.logoutButton)

        adapter = JadwalAdapter(this, mutableListOf())
        listView.adapter = adapter

        backButton.setOnClickListener {
            finish()
        }

        logoutButton.setOnClickListener {
            val sharedPreferences = getSharedPreferences("login_prefs", Context.MODE_PRIVATE)
            val editor = sharedPreferences.edit()
            editor.clear()
            editor.apply()

            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish()
        }

        fetchData()

        retryButton.setOnClickListener {
            fetchData()
        }

        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                return false
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                filterJadwal(newText)
                return true
            }
        })
    }

    private fun fetchData() {
        progressBar.visibility = View.VISIBLE
        errorLayout.visibility = View.GONE
        listView.visibility = View.VISIBLE

        lifecycleScope.launch {
            try {
                // Fetch both jadwal and dokter concurrently
                val jadwalResponse = async { RetrofitClient.instance.getJadwal() }
                val dokterResponse = async { RetrofitClient.instance.getDokter() }

                val jadwalResult = jadwalResponse.await()
                val dokterResult = dokterResponse.await()

                if (jadwalResult.isSuccessful && dokterResult.isSuccessful) {
                    val jadwalList = jadwalResult.body() ?: emptyList()
                    val dokterList = dokterResult.body() ?: emptyList()

                    Log.d("DoctorScheduleActivity", "Fetched ${jadwalList.size} schedules and ${dokterList.size} doctors.")

                    if (jadwalList.isEmpty()) {
                        Toast.makeText(this@DoctorScheduleActivity, "Tidak ada jadwal tersedia", Toast.LENGTH_SHORT).show()
                        return@launch
                    }
                    if (dokterList.isEmpty()) {
                        Log.w("DoctorScheduleActivity", "Doctor list is empty. Cannot combine data.")
                        Toast.makeText(this@DoctorScheduleActivity, "Data dokter tidak ditemukan", Toast.LENGTH_SHORT).show()
                        return@launch
                    }

                    // Create a map of doctors for easy lookup, trimming the ID for safety
                    val dokterMap = dokterList
                        .mapNotNull { dokter ->
                            normalizeId(dokter.id)?.let { it to dokter }
                        }
                        .toMap()
                    Log.d("DoctorScheduleActivity", "Dokter map created with keys: ${dokterMap.keys}")

                    // Combine the data, logging any mismatches
//                    combinedJadwalList = jadwalList.mapNotNull { jadwal ->
//                        // Trim the ID from the schedule as well for a safe match
//                        val trimmedIdDokter = jadwal.idDokter?.trim()
//                        if (trimmedIdDokter == null) {
//                            Log.w("DoctorScheduleActivity", "idDokter null pada jadwal id=${jadwal.id}")
//                            return@mapNotNull null
//                        }
//                        val foundDokter = dokterMap[trimmedIdDokter]
//                        if (foundDokter == null) {
//                            Log.w("DoctorScheduleActivity", "No matching doctor found for idDokter: '${trimmedIdDokter}' (Original: '${jadwal.idDokter}')")
//                            null // mapNotNull will discard this item
//                        } else {
//                            jadwal.dokter = foundDokter
//                            jadwal
//                        }
//                    }

                    combinedJadwalList = jadwalList.map { jadwal ->
                        val dokter = dokterMap[normalizeId(jadwal.idDokter)]
                        jadwal.dokter = dokter
                        jadwal
                    }


                    Log.d("DoctorScheduleActivity", "After combining, list size is: ${combinedJadwalList.size}")

                    if (combinedJadwalList.isEmpty() && jadwalList.isNotEmpty()) {
                        Log.e("DoctorScheduleActivity", "Failed to combine any schedule data. Check if id_dokter values match.")
                        Toast.makeText(this@DoctorScheduleActivity, "Gagal mencocokkan data jadwal dan dokter", Toast.LENGTH_SHORT).show()
                    }

                    adapter.updateData(combinedJadwalList)

                } else {
                    Log.e("DoctorScheduleActivity", "Jadwal Response Error: ${jadwalResult.errorBody()?.string()}")
                    Log.e("DoctorScheduleActivity", "Dokter Response Error: ${dokterResult.errorBody()?.string()}")
                    showErrorView()
                }

            } catch (e: IOException) {
                Log.e("DoctorScheduleActivity", "Exception: ${e.message}")
                showErrorView()
            } finally {
                progressBar.visibility = View.GONE
            }
        }
    }


    private fun filterJadwal(query: String?) {
        val filteredList = if (query.isNullOrBlank()) {
            combinedJadwalList
        } else {
            val lowerCaseQuery = query.lowercase(Locale.getDefault())
            combinedJadwalList.filter {
                it.dokter?.nama?.lowercase(Locale.getDefault())?.contains(lowerCaseQuery) == true ||
                        it.dokter?.spesialisasi?.lowercase(Locale.getDefault())?.contains(lowerCaseQuery) == true
            }
        }
        adapter.updateData(filteredList)
    }

    private fun showErrorView() {
        progressBar.visibility = View.GONE
        listView.visibility = View.GONE
        errorLayout.visibility = View.VISIBLE
    }
}