package com.example.reservasifutsal.ui.admin

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.reservasifutsal.R
import com.example.reservasifutsal.databinding.FragmentAdminBinding

class AdminFragment : Fragment() {

    private var _binding: FragmentAdminBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAdminBinding.inflate(inflater, container, false)
        val root: View = binding.root

        binding.btnViewLaporan.setOnClickListener {
            findNavController().navigate(R.id.action_navigation_admin_to_laporanFragment)
        }

        binding.btnManageFields.setOnClickListener {
            navigateToCrud("Lapangan", "fields")
        }

        binding.btnManageTimeslots.setOnClickListener {
            navigateToCrud("Jadwal/Slot", "timeslots")
        }

        binding.btnManageBookings.setOnClickListener {
            navigateToCrud("Booking", "bookings")
        }

        binding.btnManagePayments.setOnClickListener {
            navigateToCrud("Pembayaran", "payments")
        }

        binding.btnManageReviews.setOnClickListener {
            navigateToCrud("Review", "reviews")
        }

        // Tombol Kelola User (Sudah dipastikan ada di XML)
        binding.btnManageUsers.setOnClickListener {
            navigateToCrud("User / Staff", "users")
        }

        return root
    }

    private fun navigateToCrud(title: String, key: String) {
        val bundle = Bundle().apply {
            putString(CrudMenuFragment.ARG_MODULE_TITLE, title)
            putString(CrudMenuFragment.ARG_MODULE_KEY, key)
        }
        findNavController().navigate(R.id.action_navigation_admin_to_crudMenuFragment, bundle)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}