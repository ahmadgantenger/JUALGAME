// app/src/main/java/com/asas/admin/ui/ProductFormActivity.kt
package com.asas.admin.ui

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.asas.admin.databinding.ActivityProductFormBinding
import com.asas.admin.model.ProductRequest
import com.asas.admin.network.ApiClient
import com.asas.admin.util.SessionManager
import kotlinx.coroutines.launch

class ProductFormActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProductFormBinding
    private lateinit var session: SessionManager
    private var productId: Int = 0   // 0 = mode tambah, >0 = mode edit

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProductFormBinding.inflate(layoutInflater)
        setContentView(binding.root)

        session   = SessionManager(this)
        productId = intent.getIntExtra("product_id", 0)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = if (productId == 0) "Tambah Produk" else "Edit Produk"

        if (productId > 0) loadProductDetail()

        binding.btnSave.setOnClickListener { saveProduct() }
    }

    // ── Load existing data untuk mode edit ───────────────────────────────

    private fun loadProductDetail() {
        setLoading(true)
        lifecycleScope.launch {
            try {
                val response = ApiClient.instance.getProductById(productId)
                if (response.isSuccessful) {
                    // Isi form (gunakan Gson atau akses manual)
                    // Contoh sederhana — sesuaikan dengan struktur response Anda
                    Toast.makeText(this@ProductFormActivity, "Data dimuat", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@ProductFormActivity, "Gagal memuat data", Toast.LENGTH_SHORT).show()
            } finally {
                setLoading(false)
            }
        }
    }

    // ── Simpan produk (create atau update) ───────────────────────────────

    private fun saveProduct() {
        val name     = binding.etName.text.toString().trim()
        val desc     = binding.etDescription.text.toString().trim()
        val priceStr = binding.etPrice.text.toString().trim()
        val stockStr = binding.etStock.text.toString().trim()
        val imageUrl = binding.etImageUrl.text.toString().trim()
        val category = if (binding.rbGame.isChecked) "game" else "app"
        val platform = binding.etPlatform.text.toString().trim().ifEmpty { "Android" }

        if (name.isEmpty() || priceStr.isEmpty() || stockStr.isEmpty()) {
            Toast.makeText(this, "Nama, harga, dan stok wajib diisi", Toast.LENGTH_SHORT).show()
            return
        }

        val price = priceStr.toDoubleOrNull() ?: run {
            Toast.makeText(this, "Format harga tidak valid", Toast.LENGTH_SHORT).show()
            return
        }
        val stock = stockStr.toIntOrNull() ?: run {
            Toast.makeText(this, "Format stok tidak valid", Toast.LENGTH_SHORT).show()
            return
        }

        val request = ProductRequest(
            name        = name,
            description = desc,
            category    = category,
            platform    = platform,
            pricePerDay = price,
            stock       = stock,
            imageUrl    = imageUrl,
            createdBy   = session.getUserId()
        )

        setLoading(true)
        lifecycleScope.launch {
            try {
                val response = if (productId == 0) {
                    ApiClient.instance.createProduct(request)
                } else {
                    ApiClient.instance.updateProduct(productId, request)
                }

                if (response.isSuccessful && response.body()?.success == true) {
                    val msg = if (productId == 0) "Produk berhasil ditambahkan!" else "Produk berhasil diperbarui!"
                    Toast.makeText(this@ProductFormActivity, msg, Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(
                        this@ProductFormActivity,
                        response.body()?.message ?: "Gagal menyimpan",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@ProductFormActivity, "Koneksi gagal: ${e.message}", Toast.LENGTH_LONG).show()
            } finally {
                setLoading(false)
            }
        }
    }

    private fun setLoading(loading: Boolean) {
        binding.btnSave.isEnabled      = !loading
        binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}
