package com.example.reservasifutsal.ui.home

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.reservasifutsal.R
import com.example.reservasifutsal.api.Field

class FieldAdapter(private val fields: List<Field>) : RecyclerView.Adapter<FieldAdapter.FieldViewHolder>() {

    class FieldViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tv_field_name)
        val tvPrice: TextView = view.findViewById(R.id.tv_field_price)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FieldViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_field, parent, false)
        return FieldViewHolder(view)
    }

    override fun onBindViewHolder(holder: FieldViewHolder, position: Int) {
        val field = fields[position]
        holder.tvName.text = field.name
        holder.tvPrice.text = "Rp ${field.price} / Jam"
    }

    override fun getItemCount() = fields.size
}
