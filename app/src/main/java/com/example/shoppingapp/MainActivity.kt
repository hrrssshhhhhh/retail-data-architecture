package com.example.shoppingapp

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.recyclerview.widget.GridLayoutManager
import androidx.viewpager2.widget.ViewPager2
import com.example.shoppingapp.databinding.ActivityMainBinding
import com.google.android.material.badge.BadgeDrawable
import com.google.android.material.navigation.NavigationBarView
import com.google.firebase.FirebaseApp

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: ProductAdapter
    private var cartBadge: BadgeDrawable? = null

    private lateinit var bannerAdapter: BannerAdapter
    private lateinit var bannerViewPager: ViewPager2
    private val handler = Handler(Looper.getMainLooper())
    private var currentPage = 0

    private val bannerImages = listOf(
        R.drawable.banner_festive,
        R.drawable.banner_fashion,
        R.drawable.banner_electronics
    )

    private val allProducts = mutableListOf(
        Product("T-Shirt", 499, R.drawable.tshirt),
        Product("Jeans", 999, R.drawable.jeans),
        Product("Sneakers", 1499, R.drawable.sneakers),
        Product("Hoodie", 799, R.drawable.hoodie),
        Product("Jacket", 1999, R.drawable.jacket),
        Product("Cap", 199, R.drawable.cap),
        Product("Belt", 349, R.drawable.belt),
        Product("Gloves", 249, R.drawable.gloves),
        Product("Shorts", 399, R.drawable.shorts),
        Product("Sandals", 299, R.drawable.sandals),
        Product("Socks", 149, R.drawable.socks)
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // ✅ Initialize Firebase
        FirebaseApp.initializeApp(this)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupBanner()
        setupRecyclerView()
        setupBottomNavigation()
        updateCartBadge()
        setupSearchView()
        setupProfileButton()
    }

    private fun setupBanner() {
        bannerViewPager = binding.bannerViewPager
        bannerAdapter = BannerAdapter(bannerImages)
        bannerViewPager.adapter = bannerAdapter

        val runnable = object : Runnable {
            override fun run() {
                if (currentPage == bannerImages.size) currentPage = 0
                bannerViewPager.setCurrentItem(currentPage++, true)
                handler.postDelayed(this, 3000)
            }
        }
        handler.postDelayed(runnable, 3000)

        bannerViewPager.setSlowScrollSpeed(context = this, duration = 2000)
    }

    private fun setupRecyclerView() {
        adapter = ProductAdapter(
            products = allProducts,
            onClick = { product ->
                val intent = Intent(this, ProductDetailActivity::class.java)
                intent.putExtra("product", product)
                startActivity(intent)
            },
            onCartChanged = {
                updateCartBadge()
            }
        )
        binding.recyclerView.layoutManager = GridLayoutManager(this, 2)
        binding.recyclerView.adapter = adapter
    }

    private fun setupBottomNavigation() {
        cartBadge = binding.bottomNav.getOrCreateBadge(R.id.nav_bag)
        cartBadge?.isVisible = false

        binding.bottomNav.setOnItemSelectedListener(NavigationBarView.OnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    binding.bannerViewPager.visibility = View.VISIBLE
                    adapter.updateList(allProducts)
                    true
                }
                R.id.nav_wishlist -> {
                    binding.bannerViewPager.visibility = View.GONE
                    adapter.updateList(allProducts.filter { it.isFavorite })
                    true
                }
                R.id.nav_bag -> {
                    binding.bannerViewPager.visibility = View.GONE
                    adapter.updateList(allProducts.filter { it.inCart })
                    true
                }
                else -> false
            }
        })
    }

    private fun updateCartBadge() {
        val count = allProducts.count { it.inCart }
        cartBadge?.isVisible = count > 0
        cartBadge?.number = count
    }

    private fun setupSearchView() {
        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = false

            override fun onQueryTextChange(newText: String?): Boolean {
                val filteredList = allProducts.filter {
                    it.name.contains(newText ?: "", ignoreCase = true)
                }
                adapter.updateList(filteredList)
                return true
            }
        })
    }

    private fun setupProfileButton() {
        binding.btnProfile.setOnClickListener {
            val intent = Intent(this, ProfileActivity::class.java)
            startActivity(intent)
        }
    }
}
