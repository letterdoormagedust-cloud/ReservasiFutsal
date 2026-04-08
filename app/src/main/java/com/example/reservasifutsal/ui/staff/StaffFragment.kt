package com.example.reservasifutsal.ui.staff

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.reservasifutsal.R
import com.example.reservasifutsal.databinding.FragmentStaffBinding
import com.example.reservasifutsal.ui.admin.CrudMenuFragment

class StaffFragment : Fragment() {

    private var _binding: FragmentStaffBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentStaffBinding.inflate(inflater, container, false)
        val root: View = binding.root

        binding.btnCreateBooking.setOnClickListener {
            findNavController().navigate(R.id.action_navigation_staff_to_tambahBookingFragment)
        }

        binding.btnManageBookings.setOnClickListener {
            navigateToCrud("Booking (Staff)", "bookings")
        }

        binding.btnViewFields.setOnClickListener {
            navigateToCrud("Daftar Lapangan", "fields")
        }

        binding.btnViewTimeslots.setOnClickListener {
            navigateToCrud("Jadwal Lapangan", "timeslots")
        }

        return root
    }

    private fun navigateToCrud(title: String, key: String) {
        val bundle = Bundle().apply {
            putString(CrudMenuFragment.ARG_MODULE_TITLE, title)
            putString(CrudMenuFragment.ARG_MODULE_KEY, key)
        }
        findNavController().navigate(R.id.action_navigation_staff_to_crudMenuFragment, bundle)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}