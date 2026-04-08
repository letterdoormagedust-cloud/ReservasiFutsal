package com.example.reservasifutsal.ui.admin

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.reservasifutsal.R
import com.example.reservasifutsal.api.Transaction

class TransactionAdapter(private val transactions: List<Transaction>) : RecyclerView.Adapter<TransactionAdapter.ViewHolder>() {
    class ViewHolder(v: View) : RecyclerView.ViewHolder(v) {
        val tvCustomer: TextView = v.findViewById(R.id.tv_trans_customer)
        val tvField: TextView = v.findViewById(R.id.tv_trans_field)
        val tvDate: TextView = v.findViewById(R.id.tv_trans_date)
        val tvAmount: TextView = v.findViewById(R.id.tv_trans_amount)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_transaction, parent, false)
        return ViewHolder(v)
    }

    override fun onBindViewHolder(h: ViewHolder, p: Int) {
        val t = transactions[p]
        h.tvCustomer.text = t.customerName
        h.tvField.text = t.fieldName
        h.tvDate.text = t.paidAt
        h.tvAmount.text = "Rp ${t.amount}"
    }

    override fun getItemCount() = transactions.size
}
