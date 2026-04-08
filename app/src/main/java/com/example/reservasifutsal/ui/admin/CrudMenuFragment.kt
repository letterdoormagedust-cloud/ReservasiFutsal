package com.example.reservasifutsal.ui.admin

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.text.InputType
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.reservasifutsal.auth.AuthApi
import com.example.reservasifutsal.databinding.FragmentCrudMenuBinding
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.Executors

class CrudMenuFragment : Fragment() {

    private var _binding: FragmentCrudMenuBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: CrudAdapter
    private val executor = Executors.newSingleThreadExecutor()
    
    private var currentModuleKey = ""
    private var currentModuleTitle = ""
    private var selectedRoleFilter = "all"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCrudMenuBinding.inflate(inflater, container, false)

        currentModuleTitle = arguments?.getString(ARG_MODULE_TITLE).orEmpty()
        currentModuleKey = arguments?.getString(ARG_MODULE_KEY).orEmpty()

        binding.tvCrudTitle.text = "Kelola $currentModuleTitle"
        binding.tvCrudSubtitle.text = "Daftar data dari tabel ${currentModuleKey.lowercase()}"

        if (currentModuleKey.lowercase() == "users") {
            binding.layoutFilter.visibility = View.VISIBLE
            val roles = listOf("Semua (All)", "customer", "staff", "admin")
            val filterAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, roles)
            filterAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            binding.spinnerFilterRole.adapter = filterAdapter
            
            binding.spinnerFilterRole.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
                override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) {
                    val selected = roles[position]
                    selectedRoleFilter = if (selected.contains("Semua")) "all" else selected
                    loadData()
                }
                override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
            }
        }

        setupRecyclerView()

        binding.btnCreate.setOnClickListener {
            showFormDialog("Tambah $currentModuleTitle", null)
        }

        binding.swipeRefresh.setOnRefreshListener {
            loadData()
        }

        if (currentModuleKey.lowercase() != "users") {
            loadData()
        }

        return binding.root
    }

    private fun setupRecyclerView() {
        adapter = CrudAdapter(emptyList(), currentModuleKey) { action, data ->
            when (action) {
                "DETAIL" -> showDetailDialog(data)
                "UPDATE" -> showFormDialog("Update $currentModuleTitle", data)
                "DELETE" -> confirmDelete(data)
            }
        }
        binding.rvCrud.layoutManager = LinearLayoutManager(context)
        binding.rvCrud.adapter = adapter
    }

    private fun loadData() {
        binding.progressBar.visibility = View.VISIBLE
        executor.execute {
            var endpoint = "List${getEntityName()}.php"
            if (currentModuleKey.lowercase() == "users" && selectedRoleFilter != "all") {
                endpoint += "?role=$selectedRoleFilter"
            }
            val result = performRequest("GET", endpoint, null)
            
            activity?.runOnUiThread {
                binding.progressBar.visibility = View.GONE
                binding.swipeRefresh.isRefreshing = false
                
                try {
                    val json = JSONObject(result)
                    if (json.optBoolean("success")) {
                        val dataArray = json.optJSONArray("data") ?: JSONArray()
                        val list = mutableListOf<JSONObject>()
                        for (i in 0 until dataArray.length()) {
                            list.add(dataArray.getJSONObject(i))
                        }
                        adapter.updateData(list)
                    } else {
                        Toast.makeText(context, json.optString("message"), Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(context, "Error parsing data", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun showDetailDialog(data: JSONObject) {
        val message = data.toString(4)
            .replace("{", "")
            .replace("}", "")
            .replace("\"", "")
            .replace(",", "\n")

        AlertDialog.Builder(requireContext())
            .setTitle("Detail $currentModuleTitle")
            .setMessage(message)
            .setPositiveButton("Tutup", null)
            .show()
    }

    private fun showFormDialog(title: String, existingData: JSONObject?) {
        val context = requireContext()
        val scrollView = ScrollView(context)
        val container = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            val padding = (16 * resources.displayMetrics.density).toInt()
            setPadding(padding, padding, padding, padding)
        }
        scrollView.addView(container)

        val fields = mutableMapOf<String, View>()

        fun addLabel(label: String) {
            container.addView(TextView(context).apply { 
                text = label
                setPadding(0, 10, 0, 5)
            })
        }

        fun addField(key: String, label: String, inputType: Int = InputType.TYPE_CLASS_TEXT, value: String = "") {
            addLabel(label)
            val et = EditText(context).apply {
                this.inputType = inputType
                setText(value)
            }
            container.addView(et)
            fields[key] = et
        }

        fun addDatePicker(key: String, label: String, value: String = "") {
            addLabel(label)
            val et = EditText(context).apply {
                isFocusable = false
                isClickable = true
                setText(value)
                setOnClickListener {
                    val cal = Calendar.getInstance()
                    DatePickerDialog(context, { _, y, m, d ->
                        val selected = String.format(Locale.US, "%d-%02d-%02d", y, m + 1, d)
                        setText(selected)
                    }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
                }
            }
            container.addView(et)
            fields[key] = et
        }

        fun addTimePicker(key: String, label: String, value: String = "") {
            addLabel(label)
            val et = EditText(context).apply {
                isFocusable = false
                isClickable = true
                setText(value)
                setOnClickListener {
                    val cal = Calendar.getInstance()
                    TimePickerDialog(context, { _, h, min ->
                        val selected = String.format(Locale.US, "%02d:%02d:00", h, min)
                        setText(selected)
                    }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true).show()
                }
            }
            container.addView(et)
            fields[key] = et
        }

        fun addSpinner(key: String, label: String, options: List<String>, selected: String = "") {
            addLabel(label)
            val spinner = Spinner(context)
            val adapter = ArrayAdapter(context, android.R.layout.simple_spinner_item, options)
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            spinner.adapter = adapter
            val index = options.indexOf(selected)
            if (index >= 0) spinner.setSelection(index)
            container.addView(spinner)
            fields[key] = spinner
        }

        fun addCheckBox(key: String, label: String, checked: Boolean = true) {
            val cb = CheckBox(context).apply {
                text = label
                isChecked = checked
                setPadding(0, 10, 0, 10)
            }
            container.addView(cb)
            fields[key] = cb
        }

        // Generate fields based on entity
        when (currentModuleKey.lowercase()) {
            "users" -> {
                addField("name", "Nama Lengkap", value = existingData?.optString("name") ?: "")
                addField("email", "Email", value = existingData?.optString("email") ?: "")
                addField("password", "Password", value = existingData?.optString("password") ?: "")
                addField("phone", "No. Telepon", InputType.TYPE_CLASS_PHONE, value = existingData?.optString("phone") ?: "")
                addSpinner("role", "Role", listOf("customer", "staff", "admin"), existingData?.optString("role") ?: "customer")
            }
            "fields" -> {
                addField("name", "Nama Lapangan", value = existingData?.optString("name") ?: "")
                addSpinner("type", "Tipe", listOf("Rumput Sintetis", "Matras", "Parquet"), existingData?.optString("type") ?: "")
                addField("location", "Lokasi", value = existingData?.optString("location") ?: "")
                addField("price_per_hour", "Harga per Jam", InputType.TYPE_CLASS_NUMBER, value = existingData?.optString("price_per_hour") ?: "0")
                addCheckBox("is_active", "Aktif", existingData?.optInt("is_active", 1) == 1)
            }
            "timeslots" -> {
                addField("field_id", "ID Lapangan (FK)", InputType.TYPE_CLASS_NUMBER, value = existingData?.optString("field_id") ?: "")
                addDatePicker("date", "Tanggal", value = existingData?.optString("date") ?: "")
                addTimePicker("start_time", "Jam Mulai", value = existingData?.optString("start_time") ?: "")
                addTimePicker("end_time", "Jam Selesai", value = existingData?.optString("end_time") ?: "")
                addSpinner("status", "Status", listOf("available", "booked"), existingData?.optString("status") ?: "available")
            }
            "bookings" -> {
                addField("user_id", "ID Pelanggan (FK)", InputType.TYPE_CLASS_NUMBER, value = existingData?.optString("user_id") ?: "")
                addField("slot_id", "ID Slot Jam (FK)", InputType.TYPE_CLASS_NUMBER, value = existingData?.optString("slot_id") ?: "")
                addDatePicker("play_date", "Tanggal Main", value = existingData?.optString("play_date") ?: "")
                addSpinner("payment_status", "Status Pembayaran", listOf("paid", "pending", "failed"), existingData?.optString("payment_status") ?: "paid")
                addSpinner("booking_status", "Status Booking", listOf("confirmed", "pending", "cancelled"), existingData?.optString("booking_status") ?: "confirmed")
            }
            "payments" -> {
                addField("booking_id", "ID Booking (FK)", InputType.TYPE_CLASS_NUMBER, value = existingData?.optString("booking_id") ?: "")
                addSpinner("method", "Metode", listOf("cash", "transfer", "e-wallet"), existingData?.optString("method") ?: "cash")
                addField("amount", "Jumlah", InputType.TYPE_CLASS_NUMBER, value = existingData?.optString("amount") ?: "0")
                addSpinner("status", "Status", listOf("success", "pending", "failed"), existingData?.optString("status") ?: "success")
                addDatePicker("paid_at", "Tanggal Bayar", value = existingData?.optString("paid_at") ?: "")
            }
            "reviews" -> {
                addField("user_id", "ID User (FK)", InputType.TYPE_CLASS_NUMBER, value = existingData?.optString("user_id") ?: "")
                addField("field_id", "ID Lapangan (FK)", InputType.TYPE_CLASS_NUMBER, value = existingData?.optString("field_id") ?: "")
                addSpinner("rating", "Rating", listOf("1", "2", "3", "4", "5"), existingData?.optString("rating") ?: "5")
                addField("comment", "Komentar", value = existingData?.optString("comment") ?: "")
            }
        }

        AlertDialog.Builder(context)
            .setTitle(title)
            .setView(scrollView)
            .setPositiveButton("Simpan") { _, _ ->
                val json = JSONObject()
                existingData?.let { 
                    val idKey = getIdKey()
                    json.put(idKey, it.optInt(idKey))
                }

                fields.forEach { (key, view) ->
                    when (view) {
                        is EditText -> {
                            val text = view.text.toString()
                            val isNumeric = (view.inputType and InputType.TYPE_MASK_CLASS) == InputType.TYPE_CLASS_NUMBER
                            
                            if (isNumeric) {
                                if (text.isNotBlank()) {
                                    json.put(key, text.toLongOrNull() ?: text)
                                } else {
                                    json.put(key, 0)
                                }
                            } else {
                                json.put(key, text)
                            }
                        }
                        is Spinner -> {
                            val selected = view.selectedItem.toString()
                            if (key == "rating") json.put(key, selected.toInt())
                            else json.put(key, selected)
                        }
                        is CheckBox -> {
                            json.put(key, if (view.isChecked) 1 else 0)
                        }
                    }
                }

                val endpoint = if (existingData == null) "Tambah${getEntityName()}.php" else "Edit${getEntityName()}.php"
                sendCrudRequest(if (existingData == null) "POST" else "PUT", endpoint, json.toString())
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun confirmDelete(data: JSONObject) {
        val idKey = getIdKey()
        val idValue = data.optInt(idKey)
        
        AlertDialog.Builder(requireContext())
            .setTitle("Hapus Data")
            .setMessage("Apakah Anda yakin ingin menghapus data dengan ID $idValue?")
            .setPositiveButton("Hapus") { _, _ ->
                val body = JSONObject().put(idKey, idValue).toString()
                sendCrudRequest("DELETE", "Hapus${getEntityName()}.php", body)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun sendCrudRequest(method: String, endpoint: String, body: String) {
        binding.progressBar.visibility = View.VISIBLE
        executor.execute {
            val result = performRequest("POST", endpoint, body, method)
            activity?.runOnUiThread {
                binding.progressBar.visibility = View.GONE
                val json = JSONObject(result)
                Toast.makeText(context, json.optString("message"), Toast.LENGTH_SHORT).show()
                if (json.optBoolean("success")) loadData()
            }
        }
    }

    private fun performRequest(method: String, endpoint: String, body: String?, overrideMethod: String? = null): String {
        return try {
            val url = URL(AuthApi.DEFAULT_BASE_URL.trimEnd('/') + "/" + endpoint)
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = method
                if (overrideMethod != null) setRequestProperty("X-HTTP-Method-Override", overrideMethod)
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("Accept", "application/json")
                if (body != null) {
                    doOutput = true
                    OutputStreamWriter(outputStream).use { it.write(body) }
                }
            }
            val status = conn.responseCode
            val stream = if (status in 200..299) conn.inputStream else conn.errorStream
            stream.bufferedReader().use(BufferedReader::readText)
        } catch (e: Exception) {
            "{\"success\":false, \"message\":\"${e.message}\"}"
        }
    }

    private fun getEntityName() = when(currentModuleKey.lowercase()) {
        "users" -> "Users"
        "fields" -> "Fields"
        "timeslots" -> "Timeslots"
        "bookings" -> "Bookings"
        "payments" -> "Payments"
        "reviews" -> "Reviews"
        else -> "Fields"
    }

    private fun getIdKey() = when(currentModuleKey.lowercase()) {
        "users" -> "user_id"
        "fields" -> "field_id"
        "timeslots" -> "slot_id"
        "bookings" -> "booking_id"
        "payments" -> "payment_id"
        "reviews" -> "review_id"
        else -> "id"
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val ARG_MODULE_TITLE = "module_title"
        const val ARG_MODULE_KEY = "module_key"
    }
}
