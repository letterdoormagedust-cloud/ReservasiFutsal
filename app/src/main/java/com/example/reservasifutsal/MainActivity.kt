package com.example.reservasifutsal

import android.os.Bundle
import android.view.View
import com.google.android.material.bottomnavigation.BottomNavigationView
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.setupActionBarWithNavController
import androidx.navigation.ui.setupWithNavController
import com.example.reservasifutsal.auth.SessionManager
import com.example.reservasifutsal.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val navView: BottomNavigationView = binding.navView

        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment_activity_main) as NavHostFragment
        navController = navHostFragment.navController
        
        val appBarConfiguration = AppBarConfiguration(
            setOf(
                R.id.navigation_home,
                R.id.navigation_riwayat,
                R.id.navigation_staff,
                R.id.navigation_admin,
                R.id.navigation_profil
            )
        )
        setupActionBarWithNavController(navController, appBarConfiguration)
        navView.setupWithNavController(navController)

        // Listener untuk memantau navigasi dan memaksa login
        navController.addOnDestinationChangedListener { _, destination, _ ->
            val isLoggedIn = SessionManager.isLoggedIn(this)
            
            if (!isLoggedIn && destination.id != R.id.navigation_login) {
                // Jika tidak login dan mencoba buka selain halaman login, paksa ke login
                navController.navigate(R.id.navigation_login)
            } else if (isLoggedIn && destination.id == R.id.navigation_login) {
                // Jika sudah login tapi buka halaman login, lempar ke home
                navController.navigate(R.id.navigation_home)
            }
        }

        updateNavigationForSession()
    }

    // Fungsi untuk mengatur tampilan menu berdasarkan status login dan role
    fun updateNavigationForSession() {
        val navView: BottomNavigationView = binding.navView
        val session = SessionManager.getSession(this)
        val isLoggedIn = session != null
        val role = session?.role?.lowercase() ?: ""
        val isAdmin = role == "admin"
        val isStaff = role == "staff"
        val isCustomer = role == "customer"

        // Tampilkan bottom nav hanya jika sudah login
        navView.visibility = if (isLoggedIn) View.VISIBLE else View.GONE
        
        // Sesuai permintaan: Hanya Home, Panel (Admin/Staff), dan Account
        navView.menu.findItem(R.id.navigation_home)?.isVisible = isLoggedIn
        navView.menu.findItem(R.id.navigation_profil)?.isVisible = isLoggedIn

        // Sembunyikan menu Jadwal
        navView.menu.findItem(R.id.navigation_jadwal)?.isVisible = false

        // Tampilkan Riwayat KHUSUS Customer
        navView.menu.findItem(R.id.navigation_riwayat)?.isVisible = isLoggedIn && isCustomer
        
        // Menu Staff Panel (Hanya untuk Staff)
        navView.menu.findItem(R.id.navigation_staff)?.isVisible = isLoggedIn && isStaff
        
        // Menu Admin Panel (Hanya untuk Admin)
        navView.menu.findItem(R.id.navigation_admin)?.isVisible = isLoggedIn && isAdmin

        // Navigasi otomatis di awal
        if (!isLoggedIn) {
            if (navController.currentDestination?.id != R.id.navigation_login) {
                navController.navigate(R.id.navigation_login)
            }
        } else {
            if (navController.currentDestination?.id == R.id.navigation_login) {
                navController.navigate(R.id.navigation_home)
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        return navController.navigateUp() || super.onSupportNavigateUp()
    }
}