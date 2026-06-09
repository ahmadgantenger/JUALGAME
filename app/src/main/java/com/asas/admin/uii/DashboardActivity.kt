// app/src/main/java/com/asas/admin/ui/DashboardActivity.kt
package com.asas.admin.ui

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import com.asas.admin.R
import com.asas.admin.databinding.ActivityDashboardBinding
import com.asas.admin.network.ApiClient
import com.asas.admin.ui.adapter.ProductAdapter
import com.asas.admin.util.SessionManager
import kotlinx.coroutines.launch

class DashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDashboardBinding
    private lateinit var session: SessionManager
    private lateinit var adapter: ProductAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        session = SessionManager(this)
        setSupportActionBar(binding.toolbar)

        // Sapa user dengan nama dan role
        binding.tvWelcome.text = "Halo, ${session.getName()}! 👋"
        binding.tvRole.text    = if (session.isAdmin()) "👑 Administrator" else "🛒 Pembeli"

        // FAB tambah produk hanya untuk admin
        binding.fabAdd.visibility = if (session.isAdmin()) View.VISIBLE else View.GONE
        binding.fabAdd.setOnClickListener {
            startActivity(Intent(this, ProductFormActivity::class.java))
        }

        setupRecyclerView()
        setupSwipeRefresh()
        loadProducts()
    }

    private fun setupRecyclerView() {
        adapter = ProductAdapter(
            isAdmin  = session.isAdmin(),
            onEdit   = { product ->
                val intent = Intent(this, ProductFormActivity::class.java)
                intent.putExtra("product_id", product.id)
                startActivity(intent)
            },
            onDelete = { product ->
                AlertDialog.Builder(this)
                    .setTitle("Hapus Produk")
                    .setMessage("Yakin ingin menghapus \"${product.name}\"?")
                    .setPositiveButton("Hapus") { _, _ -> deleteProduct(product.id) }
                    .setNegativeButton("Batal", null)
                    .show()
            }
        )

        binding.rvProducts.layoutManager = GridLayoutManager(this, 2)
        binding.rvProducts.adapter = adapter
    }

    private fun setupSwipeRefresh() {
        binding.swipeRefresh.setOnRefreshListener { loadProducts() }
    }

    private fun loadProducts(search: String = "", category: String = "") {
        setLoading(true)
        lifecycleScope.launch {
            try {
                val response = ApiClient.instance.getProducts(search, category)
                if (response.isSuccessful && response.body()?.success == true) {
                    val products = response.body()!!.data
                    adapter.submitList(products)
                    binding.tvEmpty.visibility = if (products.isEmpty()) View.VISIBLE else View.GONE
                    binding.tvProductCount.text = "${products.size} produk ditemukan"
                }
            } catch (e: Exception) {
                Toast.makeText(this@DashboardActivity, "Gagal memuat data", Toast.LENGTH_SHORT).show()
            } finally {
                setLoading(false)
                binding.swipeRefresh.isRefreshing = false
            }
        }
    }

    private fun deleteProduct(id: Int) {
        lifecycleScope.launch {
            try {
                val response = ApiClient.instance.deleteProduct(id)
                if (response.isSuccessful && response.body()?.success == true) {
                    Toast.makeText(this@DashboardActivity, "Produk dihapus", Toast.LENGTH_SHORT).show()
                    loadProducts()
                }
            } catch (e: Exception) {
                Toast.makeText(this@DashboardActivity, "Gagal menghapus", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setLoading(loading: Boolean) {
        binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
    }

    override fun onResume() {
        super.onResume()
        loadProducts() // Reload saat kembali dari form
    }

    // ── Menu (Search + Logout) ────────────────────────────────────────────

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_dashboard, menu)

        val searchItem = menu.findItem(R.id.action_search)
        val searchView = searchItem.actionView as SearchView
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?) = true.also { loadProducts(search = query ?: "") }
            override fun onQueryTextChange(newText: String?) = true.also {
                if (newText.isNullOrEmpty()) loadProducts()
            }
        })
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == R.id.action_logout) {
            AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Yakin ingin keluar?")
                .setPositiveButton("Logout") { _, _ ->
                    session.clearSession()
                    startActivity(Intent(this, LoginActivity::class.java))
                    finish()
                }
                .setNegativeButton("Batal", null)
                .show()
            return true
        }
        return super.onOptionsItemSelected(item)
    }
}
