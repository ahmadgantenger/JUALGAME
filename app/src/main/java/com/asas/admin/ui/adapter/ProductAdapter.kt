// app/src/main/java/com/asas/admin/ui/adapter/ProductAdapter.kt
package com.asas.admin.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.asas.admin.R
import com.asas.admin.databinding.ItemProductBinding
import com.asas.admin.model.Product
import com.bumptech.glide.Glide
import java.text.NumberFormat
import java.util.Locale

class ProductAdapter(
    private val isAdmin: Boolean,
    private val onEdit:   (Product) -> Unit,
    private val onDelete: (Product) -> Unit
) : ListAdapter<Product, ProductAdapter.ProductViewHolder>(DiffCallback) {

    inner class ProductViewHolder(private val binding: ItemProductBinding)
        : RecyclerView.ViewHolder(binding.root) {

        fun bind(product: Product) {
            binding.tvName.text     = product.name
            binding.tvCategory.text = product.category.uppercase()
            binding.tvPlatform.text = product.platform

            // Format harga ke Rupiah
            val rupiah = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
            binding.tvPrice.text = "${rupiah.format(product.pricePerDay)} / hari"

            binding.tvStock.text   = "Stok: ${product.stock}"
            binding.chipStatus.text = if (product.status == "available") "Tersedia" else "Tidak Tersedia"
            binding.chipStatus.setChipBackgroundColorResource(
                if (product.status == "available") R.color.green_light else R.color.red_light
            )

            // Load gambar dengan Glide
            Glide.with(binding.root.context)
                .load(product.imageUrl)
                .placeholder(R.drawable.ic_placeholder)
                .error(R.drawable.ic_placeholder)
                .centerCrop()
                .into(binding.ivProduct)

            // Tombol edit/hapus hanya untuk admin
            binding.layoutAdminActions.visibility = if (isAdmin) View.VISIBLE else View.GONE

            binding.btnEdit.setOnClickListener   { onEdit(product)   }
            binding.btnDelete.setOnClickListener { onDelete(product) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val binding = ItemProductBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ProductViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    companion object DiffCallback : DiffUtil.ItemCallback<Product>() {
        override fun areItemsTheSame(old: Product, new: Product) = old.id == new.id
        override fun areContentsTheSame(old: Product, new: Product) = old == new
    }
}
