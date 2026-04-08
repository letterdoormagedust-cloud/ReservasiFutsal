package com.example.reservasifutsal.ui.login

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.reservasifutsal.MainActivity
import com.example.reservasifutsal.R
import com.example.reservasifutsal.auth.AuthApi
import com.example.reservasifutsal.auth.SessionManager
import com.example.reservasifutsal.databinding.FragmentLoginBinding
import java.util.concurrent.Executors

class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!
    private val executor = Executors.newSingleThreadExecutor()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        binding.btnLogin.setOnClickListener { performLogin() }
        return binding.root
    }

    private fun performLogin() {
        val email = binding.etEmail.text?.toString()?.trim().orEmpty()
        val password = binding.etPassword.text?.toString()?.trim().orEmpty()

        if (email.isBlank()) {
            binding.etEmail.error = "Email wajib diisi"
            return
        }
        if (password.isBlank()) {
            binding.etPassword.error = "Password wajib diisi"
            return
        }

        setLoading(true)
        executor.execute {
            val response = AuthApi.login(email = email, password = password)
            activity?.runOnUiThread {
                setLoading(false)
                if (response.success && response.user != null) {
                    SessionManager.saveSession(requireContext(), response.user)
                    Toast.makeText(
                        requireContext(),
                        "Login berhasil sebagai ${response.user.role}",
                        Toast.LENGTH_SHORT
                    ).show()
                    (activity as? MainActivity)?.updateNavigationForSession()
                } else {
                    Toast.makeText(requireContext(), response.message, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun setLoading(isLoading: Boolean) {
        binding.progressLogin.visibility = if (isLoading) View.VISIBLE else View.GONE
        binding.btnLogin.isEnabled = !isLoading
        binding.etEmail.isEnabled = !isLoading
        binding.etPassword.isEnabled = !isLoading
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    override fun onDestroy() {
        super.onDestroy()
        executor.shutdown()
    }
}