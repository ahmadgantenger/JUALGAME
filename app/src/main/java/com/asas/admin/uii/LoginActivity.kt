// app/src/main/java/com/asas/admin/ui/LoginActivity.kt
package com.asas.admin.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.asas.admin.databinding.ActivityLoginBinding
import com.asas.admin.model.LoginRequest
import com.asas.admin.network.ApiClient
import com.asas.admin.util.SessionManager
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var session: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        session = SessionManager(this)

        // Jika sudah login, langsung ke Dashboard
        if (session.isLoggedIn()) {
            navigateToDashboard()
            return
        }

        binding.btnLogin.setOnClickListener { doLogin() }

        // Tombol ke halaman Register (hanya muncul di app admin)
        binding.tvGoRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun doLogin() {
        val email    = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Email dan password wajib diisi", Toast.LENGTH_SHORT).show()
            return
        }

        setLoading(true)

        lifecycleScope.launch {
            try {
                val response = ApiClient.instance.login(LoginRequest(email, password))
                if (response.isSuccessful && response.body()?.success == true) {
                    val data = response.body()!!.data!!
                    session.saveSession(
                        token = data.token,
                        id    = data.user.id,
                        name  = data.user.name,
                        email = data.user.email,
                        role  = data.user.role,
                        phone = data.user.phone
                    )
                    navigateToDashboard()
                } else {
                    Toast.makeText(
                        this@LoginActivity,
                        response.body()?.message ?: "Login gagal",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@LoginActivity, "Koneksi gagal: ${e.message}", Toast.LENGTH_LONG).show()
            } finally {
                setLoading(false)
            }
        }
    }

    private fun navigateToDashboard() {
        startActivity(Intent(this, DashboardActivity::class.java))
        finish()
    }

    private fun setLoading(loading: Boolean) {
        binding.btnLogin.isEnabled    = !loading
        binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
    }
}
