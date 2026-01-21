package com.example.aspirasikampus

import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class AspirasiAdapter(
    private val list: MutableList<Aspirasi>,
    private val onItemClick: (Aspirasi) -> Unit,
    private val onEditClick: (Aspirasi) -> Unit,
    private val onDeleteClick: (Aspirasi) -> Unit
) : RecyclerView.Adapter<AspirasiAdapter.AspirasiViewHolder>() {

    class AspirasiViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivFoto: ImageView = itemView.findViewById(R.id.ivItemFoto)
        val tvJudul: TextView = itemView.findViewById(R.id.tvJudul)
        val tvKategori: TextView = itemView.findViewById(R.id.tvKategori)
        val tvAnonim: TextView = itemView.findViewById(R.id.tvAnonim)
        val tvIsi: TextView = itemView.findViewById(R.id.tvIsiSingkat)
        val btnEdit: ImageButton = itemView.findViewById(R.id.btnEdit)
        val btnDelete: ImageButton = itemView.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AspirasiViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_aspirasi, parent, false)
        return AspirasiViewHolder(view)
    }

    override fun onBindViewHolder(holder: AspirasiViewHolder, position: Int) {
        val item = list[position]
        holder.tvJudul.text = item.judul
        holder.tvKategori.text = item.kategori
        holder.tvIsi.text = item.isi
        holder.tvAnonim.visibility = if (item.isAnonim) View.VISIBLE else View.GONE

        if (!item.fotoUri.isNullOrEmpty()) {
            holder.ivFoto.setImageURI(Uri.parse(item.fotoUri))
            holder.ivFoto.visibility = View.VISIBLE
        } else {
            holder.ivFoto.visibility = View.GONE
        }

        holder.itemView.setOnClickListener { onItemClick(item) }
        holder.btnEdit.setOnClickListener { onEditClick(item) }
        holder.btnDelete.setOnClickListener { onDeleteClick(item) }
    }

    override fun getItemCount(): Int = list.size

    fun addAspirasi(aspirasi: Aspirasi) {
        list.add(0, aspirasi)
        notifyItemInserted(0)
    }

    fun updateAspirasi(aspirasi: Aspirasi) {
        val index = list.indexOfFirst { it.id == aspirasi.id }
        if (index != -1) {
            list[index] = aspirasi
            notifyItemChanged(index)
        }
    }

    fun removeAspirasi(aspirasi: Aspirasi) {
        val index = list.indexOfFirst { it.id == aspirasi.id }
        if (index != -1) {
            list.removeAt(index)
            notifyItemRemoved(index)
        }
    }
}