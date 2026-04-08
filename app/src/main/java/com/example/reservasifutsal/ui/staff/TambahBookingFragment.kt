package com.example.reservasifutsal.ui.staff

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.reservasifutsal.api.BookingApi
import com.example.reservasifutsal.api.Field
import com.example.reservasifutsal.api.Timeslot
import com.example.reservasifutsal.databinding.FragmentTambahBookingBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.*

class TambahBookingFragment : Fragment() {

    private var _binding: FragmentTambahBookingBinding? = null
    private val binding get() = _binding!!

    private var selectedDate: String = ""
    private var fields: List<Field> = listOf()
    private var slots: List<Timeslot> = listOf()
    private var customers: List<com.example.reservasifutsal.api.User> = listOf()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTambahBookingBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        loadFields()
        loadCustomers()

        binding.btnPickDate.setOnClickListener {
            val c = Calendar.getInstance()
            DatePickerDialog(requireContext(), { _, year, month, day ->
                selectedDate = String.format("%04d-%02d-%02d", year, month + 1, day)
                binding.tvSelectedDate.text = selectedDate
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show()
        }

        binding.spinnerField.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p0: AdapterView<*>?, p1: View?, position: Int, p3: Long) {
                if (fields.isNotEmpty()) {
                    loadSlots(fields[position].id)
                }
            }
            override fun onNothingSelected(p0: AdapterView<*>?) {}
        }

        binding.btnSubmitBooking.setOnClickListener {
            submitBooking()
        }
    }

    private fun loadFields() {
        lifecycleScope.launch(Dispatchers.IO) {
            val result = BookingApi.fetchFields()
            withContext(Dispatchers.Main) {
                fields = result
                val names = fields.map { it.name }
                val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, names)
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                binding.spinnerField.adapter = adapter
            }
        }
    }

    private fun loadCustomers() {
        lifecycleScope.launch(Dispatchers.IO) {
            val result = BookingApi.fetchCustomers()
            withContext(Dispatchers.Main) {
                customers = result
                val names = customers.map { "${it.name} (${it.email})" }
                val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, names)
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                binding.spinnerCustomer.adapter = adapter
            }
        }
    }

    private fun loadSlots(fieldId: Int) {
        lifecycleScope.launch(Dispatchers.IO) {
            val result = BookingApi.fetchSlots(fieldId)
            withContext(Dispatchers.Main) {
                slots = result
                val display = slots.map { "${it.startTime} - ${it.endTime}" }
                val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, display)
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                binding.spinnerSlot.adapter = adapter
            }
        }
    }

    private fun submitBooking() {
        val customerIdx = binding.spinnerCustomer.selectedItemPosition
        val slotIdx = binding.spinnerSlot.selectedItemPosition

        if (customerIdx < 0 || selectedDate.isEmpty() || slotIdx < 0) {
            Toast.makeText(requireContext(), "Lengkapi semua data!", Toast.LENGTH_SHORT).show()
            return
        }

        val userId = customers[customerIdx].id
        val slotId = slots[slotIdx].id

        lifecycleScope.launch(Dispatchers.IO) {
            val response = BookingApi.addBooking(userId, slotId, selectedDate)
            withContext(Dispatchers.Main) {
                val success = response.optBoolean("success")
                val message = response.optString("message")
                Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show()
                if (success) {
                    activity?.onBackPressedDispatcher?.onBackPressed()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
