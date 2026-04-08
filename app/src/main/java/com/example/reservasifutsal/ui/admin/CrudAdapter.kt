package com.example.reservasifutsal.ui.admin

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.PopupMenu
import androidx.recyclerview.widget.RecyclerView
import com.example.reservasifutsal.R
import com.example.reservasifutsal.databinding.ItemCrudBinding
import org.json.JSONObject

class CrudAdapter(
    private var items: List<JSONObject>,
    private val tableName: String,
    private val onAction: (action: String, data: JSONObject) -> Unit
) : RecyclerView.Adapter<CrudAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemCrudBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemCrudBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        
        // Dinamis berdasarkan tabel sesuai ERD
        val title = when (tableName.lowercase()) {
            "users" -> item.optString("name")
            "fields" -> item.optString("name")
            "timeslots" -> "${item.optString("date")} | ${item.optString("start_time")}"
            "bookings" -> "Booking #${item.optInt("booking_id")} - User ${item.optInt("user_id")}"
            "payments" -> "Pay #${item.optInt("payment_id")} (Book #${item.optInt("booking_id")})"
            "reviews" -> "Rating: ${item.optInt("rating")}★"
            else -> "ID: ${item.optInt(getIdKey())}"
        }

        val subtitle = when (tableName.lowercase()) {
            "users" -> "${item.optString("email")} (${item.optString("role")})"
            "fields" -> "${item.optString("type")} - Rp${item.optInt("price_per_hour")}"
            "timeslots" -> "Status: ${item.optString("status")}"
            "bookings" -> "Status: ${item.optString("booking_status")} | Pay: ${item.optString("payment_status")}"
            "payments" -> "Amount: Rp${item.optInt("amount")} (${item.optString("status")})"
            "reviews" -> item.optString("comment")
            else -> ""
        }

        holder.binding.tvTitle.text = title
        holder.binding.tvSubtitle.text = subtitle

        holder.binding.ivMenu.setOnClickListener { view ->
            val popup = PopupMenu(view.context, view)
            popup.menu.add("Lihat Detail")
            popup.menu.add("Update / Edit")
            popup.menu.add("Hapus / Delete")
            
            popup.setOnMenuItemClickListener { menuItem ->
                when (menuItem.title) {
                    "Lihat Detail" -> onAction("DETAIL", item)
                    "Update / Edit" -> onAction("UPDATE", item)
                    "Hapus / Delete" -> onAction("DELETE", item)
                }
                true
            }
            popup.show()
        }

        holder.binding.root.setOnClickListener {
            onAction("DETAIL", item)
        }
    }

    private fun getIdKey(): String {
        return when (tableName.lowercase()) {
            "users" -> "user_id"
            "fields" -> "field_id"
            "timeslots" -> "slot_id"
            "bookings" -> "booking_id"
            "payments" -> "payment_id"
            "reviews" -> "review_id"
            else -> "id"
        }
    }

    override fun getItemCount(): Int = items.size

    fun updateData(newItems: List<JSONObject>) {
        items = newItems
        notifyDataSetChanged()
    }
}