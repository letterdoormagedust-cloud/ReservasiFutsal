package com.example.reservasifutsal.ui.riwayat

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.reservasifutsal.databinding.FragmentRiwayatBinding

class RiwayatFragment : Fragment() {

    private var _binding: FragmentRiwayatBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRiwayatBinding.inflate(inflater, container, false)
        val root: View = binding.root

        val textView: TextView = binding.textRiwayat
        textView.text = "Riwayat Booking Anda"
        return root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}