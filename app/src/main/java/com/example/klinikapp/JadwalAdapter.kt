package com.example.klinikapp

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView

class JadwalAdapter(
    context: Context,
    private val jadwalList: MutableList<Jadwal>
) : ArrayAdapter<Jadwal>(context, 0, jadwalList) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.list_item_jadwal, parent, false)

        val currentJadwal = getItem(position)

        view.findViewById<TextView>(R.id.namaDokter).text =
            currentJadwal?.dokter?.nama ?: "-"

        view.findViewById<TextView>(R.id.spesialisasi).text =
            currentJadwal?.dokter?.spesialisasi ?: "-"

        view.findViewById<TextView>(R.id.hari).text =
            currentJadwal?.hari ?: "-"

        view.findViewById<TextView>(R.id.jam).text =
            "${currentJadwal?.jamMulai} - ${currentJadwal?.jamSelesai}"

        // 👉 KLIK ITEM → DETAIL
        view.setOnClickListener {
            currentJadwal?.let {
                val intent = Intent(context, DoctorDetailActivity::class.java)
                intent.putExtra("jadwal", it)
                context.startActivity(intent)
            }
        }


        return view
    }

    fun updateData(newData: List<Jadwal>) {
        clear()
        addAll(newData)
        notifyDataSetChanged()
    }
}
