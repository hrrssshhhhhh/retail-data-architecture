package com.example.shoppingapp

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.shoppingapp.databinding.ItemProductBinding

class ProductAdapter(
    private var products: List<Product>,
    private val onClick: (Product) -> Unit,
    private val onCartChanged: () -> Unit
) : RecyclerView.Adapter<ProductAdapter.ProductViewHolder>() {

    inner class ProductViewHolder(val binding: ItemProductBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val binding = ItemProductBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ProductViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        val product = products[position]
        val binding = holder.binding


        // Set product data to views
        binding.productName.text = product.name
        binding.productPrice.text = "₹${product.price}"
        binding.productDescription.text = product.description
        binding.productDiscount.text = "${product.discountPercent}% OFF"

        binding.imageView.setImageResource(product.imageRes)


        // Set wishlist icon state
        binding.btnFavorite.setImageResource(
            if (product.isFavorite) R.drawable.ic_heart_filled else R.drawable.ic_heart
        )

        // Set cart icon state
        binding.btnCart.setImageResource(
            if (product.inCart) R.drawable.ic_cart_filled else R.drawable.ic_cart
        )

        // Wishlist click (❤️)
        binding.btnFavorite.setOnClickListener {
            product.isFavorite = !product.isFavorite
            notifyItemChanged(position)
        }

        // Cart click (🛒)
        binding.btnCart.setOnClickListener {
            product.inCart = !product.inCart
            notifyItemChanged(position)
            onCartChanged()
        }

        // On item click (whole card)
        binding.root.setOnClickListener {
            onClick(product)
        }
    }

    override fun getItemCount(): Int = products.size

    fun updateList(newList: List<Product>) {
        products = newList
        notifyDataSetChanged()
    }
}


