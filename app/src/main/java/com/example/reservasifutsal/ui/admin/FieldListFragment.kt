package com.example.reservasifutsal.ui.admin

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.reservasifutsal.databinding.FragmentFieldListBinding
import org.json.JSONObject
import java.io.BufferedReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

class FieldListFragment : Fragment() {

    private var _binding: FragmentFieldListBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFieldListBinding.inflate(inflater, container, false)
        val root: View = binding.root

        binding.etBaseUrl.setText(DEFAULT_BASE_URL)

        binding.btnListFields.setOnClickListener {
            executeRequest(method = "GET", endpoint = "ListFields.php", body = null)
        }

        binding.btnCreateField.setOnClickListener {
            showCreateFieldDialog()
        }

        binding.btnEditField.setOnClickListener {
            showEditFieldDialog()
        }

        binding.btnDeleteField.setOnClickListener {
            showDeleteFieldDialog()
        }

        return root
    }

    private fun showCreateFieldDialog() {
        val container = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 24, 48, 0)
        }

        val etName = EditText(requireContext()).apply { hint = "Nama Lapangan" }
        val etType = EditText(requireContext()).apply { hint = "Tipe" }
        val etLocation = EditText(requireContext()).apply { hint = "Lokasi" }
        val etPrice = EditText(requireContext()).apply { hint = "Harga per jam (angka)" }
        val etActive = EditText(requireContext()).apply { hint = "Aktif? 1/0" }

        container.addView(etName)
        container.addView(etType)
        container.addView(etLocation)
        container.addView(etPrice)
        container.addView(etActive)

        AlertDialog.Builder(requireContext())
            .setTitle("Tambah Lapangan")
            .setView(container)
            .setPositiveButton("Simpan") { _, _ ->
                val name = etName.text.toString().trim()
                val type = etType.text.toString().trim()
                val location = etLocation.text.toString().trim()
                val price = etPrice.text.toString().trim().toIntOrNull()
                val isActive = etActive.text.toString().trim().toIntOrNull()

                if (name.isBlank() || type.isBlank() || location.isBlank() || price == null || isActive == null) {
                    Toast.makeText(requireContext(), "Lengkapi semua field dengan benar", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val json = JSONObject().apply {
                    put("name", name)
                    put("type", type)
                    put("location", location)
                    put("price_per_hour", price)
                    put("is_active", isActive)
                }.toString()

                executeRequest(method = "POST", endpoint = "TambahFields.php", body = json)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun showEditFieldDialog() {
        val container = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 24, 48, 0)
        }

        val etId = EditText(requireContext()).apply { hint = "Field ID" }
        val etName = EditText(requireContext()).apply { hint = "Nama Lapangan" }
        val etType = EditText(requireContext()).apply { hint = "Tipe" }
        val etLocation = EditText(requireContext()).apply { hint = "Lokasi" }
        val etPrice = EditText(requireContext()).apply { hint = "Harga per jam (angka)" }
        val etActive = EditText(requireContext()).apply { hint = "Aktif? 1/0" }

        container.addView(etId)
        container.addView(etName)
        container.addView(etType)
        container.addView(etLocation)
        container.addView(etPrice)
        container.addView(etActive)

        AlertDialog.Builder(requireContext())
            .setTitle("Edit Lapangan")
            .setView(container)
            .setPositiveButton("Update") { _, _ ->
                val fieldId = etId.text.toString().trim().toIntOrNull()
                val name = etName.text.toString().trim()
                val type = etType.text.toString().trim()
                val location = etLocation.text.toString().trim()
                val price = etPrice.text.toString().trim().toIntOrNull()
                val isActive = etActive.text.toString().trim().toIntOrNull()

                if (fieldId == null || name.isBlank() || type.isBlank() || location.isBlank() || price == null || isActive == null) {
                    Toast.makeText(requireContext(), "Lengkapi semua field dengan benar", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val json = JSONObject().apply {
                    put("field_id", fieldId)
                    put("name", name)
                    put("type", type)
                    put("location", location)
                    put("price_per_hour", price)
                    put("is_active", isActive)
                }.toString()

                executeRequest(
                    method = "POST",
                    endpoint = "EditFields.php",
                    body = json,
                    overrideMethod = "PUT"
                )
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun showDeleteFieldDialog() {
        val input = EditText(requireContext()).apply { hint = "Field ID yang akan dihapus" }
        AlertDialog.Builder(requireContext())
            .setTitle("Hapus Lapangan")
            .setView(input)
            .setPositiveButton("Hapus") { _, _ ->
                val fieldId = input.text.toString().trim().toIntOrNull()
                if (fieldId == null) {
                    Toast.makeText(requireContext(), "Field ID harus angka", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val json = JSONObject().apply {
                    put("field_id", fieldId)
                }.toString()

                executeRequest(
                    method = "POST",
                    endpoint = "HapusFields.php",
                    body = json,
                    overrideMethod = "DELETE"
                )
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun executeRequest(
        method: String,
        endpoint: String,
        body: String?,
        overrideMethod: String? = null
    ) {
        val baseUrl = binding.etBaseUrl.text.toString().trim()
        if (baseUrl.isBlank()) {
            Toast.makeText(requireContext(), "Base URL tidak boleh kosong", Toast.LENGTH_SHORT).show()
            return
        }

        val fullUrl = "${baseUrl.trimEnd('/')}/$endpoint"
        binding.tvResponse.text = "Loading...\n$method $fullUrl"

        Thread {
            val result = runCatching {
                callApi(fullUrl, method, body, overrideMethod)
            }.getOrElse { "Gagal: ${it.message}" }

            activity?.runOnUiThread {
                binding.tvResponse.text = result
            }
        }.start()
    }

    private fun callApi(
        urlString: String,
        method: String,
        body: String?,
        overrideMethod: String?
    ): String {
        val connection = (URL(urlString).openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = 15_000
            readTimeout = 15_000
            setRequestProperty("Accept", "application/json")
            if (overrideMethod != null) {
                setRequestProperty("X-HTTP-Method-Override", overrideMethod)
            }
            if (body != null) {
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
            }
        }

        body?.let {
            OutputStreamWriter(connection.outputStream, Charsets.UTF_8).use { writer ->
                writer.write(it)
                writer.flush()
            }
        }

        val status = connection.responseCode
        val stream = if (status in 200..299) connection.inputStream else connection.errorStream
        val raw = stream?.bufferedReader()?.use(BufferedReader::readText).orEmpty()
        connection.disconnect()

        val prettyBody = runCatching { JSONObject(raw).toString(2) }.getOrElse { raw }
        return "HTTP $status\n$urlString\n\n$prettyBody"
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val DEFAULT_BASE_URL = "http://192.168.0.17/freddyfazbear/"
    }
}
