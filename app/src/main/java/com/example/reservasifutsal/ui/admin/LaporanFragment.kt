package com.example.reservasifutsal.ui.admin

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.reservasifutsal.api.BookingApi
import com.example.reservasifutsal.databinding.FragmentLaporanBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.*

class LaporanFragment : Fragment() {
    private var _binding: FragmentLaporanBinding? = null
    private val binding get() = _binding!!
    
    private var startDate = ""
    private var endDate = ""
    private val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentLaporanBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        val c = Calendar.getInstance()
        endDate = sdf.format(c.time)
        c.set(Calendar.DAY_OF_MONTH, 1)
        startDate = sdf.format(c.time)
        
        binding.btnStartDate.text = startDate
        binding.btnEndDate.text = endDate
        
        binding.rvTransactions.layoutManager = LinearLayoutManager(requireContext())
        
        binding.btnStartDate.setOnClickListener { showDatePicker(true) }
        binding.btnEndDate.setOnClickListener { showDatePicker(false) }
        
        loadLaporan()
    }

    private fun showDatePicker(isStart: Boolean) {
        val c = Calendar.getInstance()
        DatePickerDialog(requireContext(), { _, y, m, d ->
            val cal = Calendar.getInstance()
            cal.set(y, m, d)
            val selected = sdf.format(cal.time)
            if (isStart) {
                startDate = selected
                binding.btnStartDate.text = selected
            } else {
                endDate = selected
                binding.btnEndDate.text = selected
            }
            loadLaporan()
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show()
    }

    private fun loadLaporan() {
        lifecycleScope.launch(Dispatchers.IO) {
            val res = BookingApi.fetchLaporan(startDate, endDate)
            withContext(Dispatchers.Main) {
                if (res != null) {
                    binding.tvTotalRevenue.text = "Rp ${res.totalRevenue}"
                    binding.rvTransactions.adapter = TransactionAdapter(res.transactions)
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
