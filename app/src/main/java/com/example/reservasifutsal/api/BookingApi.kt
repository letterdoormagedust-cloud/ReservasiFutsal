package com.example.reservasifutsal.api

import org.json.JSONArray
import org.json.JSONObject
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

data class Field(val id: Int, val name: String, val price: Double)
data class Timeslot(val id: Int, val startTime: String, val endTime: String)
data class User(val id: Int, val name: String, val email: String)

data class Booking(
    val id: Int,
    val fieldName: String,
    val playDate: String,
    val startTime: String,
    val endTime: String,
    val totalPrice: Double,
    val paymentStatus: String
)

data class Transaction(
    val id: Int,
    val customerName: String,
    val fieldName: String,
    val amount: Double,
    val method: String,
    val paidAt: String
)

data class LaporanResponse(
    val totalRevenue: Double,
    val transactions: List<Transaction>
)

object BookingApi {
    private const val BASE_URL = "http://192.168.0.17/freddyfazbear/"

    fun fetchLaporan(startDate: String, endDate: String): LaporanResponse? {
        try {
            val url = URL("${BASE_URL}LaporanTransaksi.php?start_date=$startDate&end_date=$endDate")
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            
            val response = connection.inputStream.bufferedReader().readText()
            val json = JSONObject(response)
            if (json.getBoolean("success")) {
                val data = json.getJSONObject("data")
                val transArray = data.getJSONArray("transactions")
                val transactions = mutableListOf<Transaction>()
                for (i in 0 until transArray.length()) {
                    val obj = transArray.getJSONObject(i)
                    transactions.add(Transaction(
                        obj.getInt("payment_id"),
                        obj.getString("customer_name"),
                        obj.getString("field_name"),
                        obj.getDouble("amount"),
                        obj.getString("method"),
                        obj.getString("paid_at")
                    ))
                }
                return LaporanResponse(data.getDouble("total_revenue"), transactions)
            }
        } catch (e: Exception) { e.printStackTrace() }
        return null
    }

    fun fetchCustomers(): List<User> {
        val list = mutableListOf<User>()
        try {
            val url = URL("${BASE_URL}ListUsers.php?role=customer")
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            
            val response = connection.inputStream.bufferedReader().readText()
            val json = JSONObject(response)
            if (json.getBoolean("success")) {
                val data = json.getJSONArray("data")
                for (i in 0 until data.length()) {
                    val obj = data.getJSONObject(i)
                    list.add(User(
                        obj.getInt("user_id"),
                        obj.getString("name"),
                        obj.getString("email")
                    ))
                }
            }
        } catch (e: Exception) { e.printStackTrace() }
        return list
    }

    fun fetchUserBookings(userId: Int): List<Booking> {
        val list = mutableListOf<Booking>()
        try {
            val url = URL("${BASE_URL}ListBookings.php?user_id=$userId")
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            
            val response = connection.inputStream.bufferedReader().readText()
            val json = JSONObject(response)
            if (json.getBoolean("success")) {
                val data = json.getJSONArray("data")
                for (i in 0 until data.length()) {
                    val obj = data.getJSONObject(i)
                    list.add(Booking(
                        obj.getInt("booking_id"),
                        obj.getString("field_name"),
                        obj.getString("play_date"),
                        obj.getString("start_time"),
                        obj.getString("end_time"),
                        obj.getDouble("total_price"),
                        obj.getString("payment_status")
                    ))
                }
            }
        } catch (e: Exception) { e.printStackTrace() }
        return list
    }

    fun fetchFields(): List<Field> {
        val list = mutableListOf<Field>()
        try {
            val url = URL("${BASE_URL}ListFields.php")
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            
            val response = connection.inputStream.bufferedReader().readText()
            val json = JSONObject(response)
            if (json.getBoolean("success")) {
                val data = json.getJSONArray("data")
                for (i in 0 until data.length()) {
                    val obj = data.getJSONObject(i)
                    list.add(Field(
                        obj.getInt("field_id"),
                        obj.getString("name"),
                        obj.getDouble("price_per_hour")
                    ))
                }
            }
        } catch (e: Exception) { e.printStackTrace() }
        return list
    }

    fun fetchSlots(fieldId: Int): List<Timeslot> {
        val list = mutableListOf<Timeslot>()
        try {
            val url = URL("${BASE_URL}ListTimeslots.php?field_id=$fieldId")
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            
            val response = connection.inputStream.bufferedReader().readText()
            val json = JSONObject(response)
            if (json.getBoolean("success")) {
                val data = json.getJSONArray("data")
                for (i in 0 until data.length()) {
                    val obj = data.getJSONObject(i)
                    list.add(Timeslot(
                        obj.getInt("slot_id"),
                        obj.getString("start_time"),
                        obj.getString("end_time")
                    ))
                }
            }
        } catch (e: Exception) { e.printStackTrace() }
        return list
    }

    fun addBooking(userId: Int, slotId: Int, playDate: String): JSONObject {
        return try {
            val url = URL("${BASE_URL}TambahBookings.php")
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "POST"
            connection.setRequestProperty("Content-Type", "application/json")
            connection.doOutput = true

            val body = JSONObject().apply {
                put("user_id", userId)
                put("slot_id", slotId)
                put("play_date", playDate)
            }

            OutputStreamWriter(connection.outputStream).use { it.write(body.toString()) }
            
            val response = if (connection.responseCode in 200..299) {
                connection.inputStream.bufferedReader().readText()
            } else {
                connection.errorStream.bufferedReader().readText()
            }
            JSONObject(response)
        } catch (e: Exception) {
            JSONObject().apply {
                put("success", false)
                put("message", e.message)
            }
        }
    }
}
