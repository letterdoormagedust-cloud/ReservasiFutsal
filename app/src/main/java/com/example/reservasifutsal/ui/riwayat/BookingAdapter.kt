package com.example.reservasifutsal.ui.riwayat

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.reservasifutsal.R
import com.example.reservasifutsal.api.Booking

class BookingAdapter(private val bookings: List<Booking>) : RecyclerView.Adapter<BookingAdapter.BookingViewHolder>() {

    class BookingViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvFieldName: TextView = view.findViewById(R.id.tv_history_field)
        val tvDate: TextView = view.findViewById(R.id.tv_history_date)
        val tvPrice: TextView = view.findViewById(R.id.tv_history_price)
        val tvStatus: TextView = view.findViewById(R.id.tv_history_status)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookingViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_booking, parent, false)
        return BookingViewHolder(view)
    }

    override fun onBindViewHolder(holder: BookingViewHolder, position: Int) {
        val booking = bookings[position]
        holder.tvFieldName.text = booking.fieldName
        holder.tvDate.text = "${booking.playDate} (${booking.startTime} - ${booking.endTime})"
        holder.tvPrice.text = "Rp ${booking.totalPrice}"
        holder.tvStatus.text = booking.paymentStatus.uppercase()
    }

    override fun getItemCount() = bookings.size
}
