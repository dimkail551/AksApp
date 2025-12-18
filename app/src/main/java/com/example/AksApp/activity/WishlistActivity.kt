package com.example.AksApp.activity

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.Helper.ManagmentCart
import com.example.AksApp.Adapter.WishlistAdapter
import com.example.AksApp.Model.ItemsModel
import com.example.AksApp.Helper.LanguageHelper
import com.example.AksApp.Helper.ManagmentWishlist
import com.example.AksApp.databinding.ActivityWishlistBinding

class WishlistActivity : AppCompatActivity() {
    private lateinit var managementCart: ManagmentCart
    private lateinit var binding: ActivityWishlistBinding
    private lateinit var wishlistAdapter: WishlistAdapter
    private val wishlistItems = ArrayList<ItemsModel>()

    // Set up the activity layout and language settings
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val languageCode = LanguageHelper.getSavedLanguage(this)  // Get saved language code
        LanguageHelper.setLocale(this, languageCode)  // Set the locale based on the saved language

        binding = ActivityWishlistBinding.inflate(layoutInflater)
        setContentView(binding.root)

        managementCart = ManagmentCart(this)  // Initialize the cart manager

        setupRecyclerView()  // Set up the RecyclerView for wishlist items
        setListeners()  // Set up click listeners
        loadWishlistItems()  // Load wishlist items into the RecyclerView
    }

    // Initialize the RecyclerView with WishlistAdapter
    private fun setupRecyclerView() {
        wishlistAdapter = WishlistAdapter(
            wishlistItems,
            this,
            { item -> removeItemFromWishlist(item) },  // Callback to remove item from wishlist
            { item -> addToCart(item) }  // Callback to add item to cart
        )
        binding.viewWishlist.layoutManager = LinearLayoutManager(this)  // Set layout manager
        binding.viewWishlist.adapter = wishlistAdapter  // Set adapter
    }

    // Set up listeners for UI components
    private fun setListeners() {
        binding.backBtn.setOnClickListener { finish() }  // Close activity on back button click
    }

    // Load wishlist items from storage
    private fun loadWishlistItems() {
        wishlistItems.clear()  // Clear the current list
        wishlistItems.addAll(ManagmentWishlist(this).getWishlist())  // Add items from wishlist manager
        wishlistAdapter.notifyDataSetChanged()  // Notify adapter of changes
        // Show or hide empty text and scroll view based on wishlist items
        binding.emptyTxt.visibility = if (wishlistItems.isEmpty()) View.VISIBLE else View.GONE
        binding.scrollView2.visibility = if (wishlistItems.isEmpty()) View.GONE else View.VISIBLE
    }

    // Remove an item from the wishlist
    private fun removeItemFromWishlist(item: ItemsModel) {
        ManagmentWishlist(this).removeFromWishlist(item.title)  // Remove the item from wishlist
        wishlistAdapter.removeItem(item)  // Update the adapter
        // Update visibility based on whether wishlist is empty
        binding.emptyTxt.visibility = if (wishlistItems.isEmpty()) View.VISIBLE else View.GONE
        binding.scrollView2.visibility = if (wishlistItems.isEmpty()) View.GONE else View.VISIBLE
    }

    // Add an item to the cart
    private fun addToCart(item: ItemsModel) {
        item.numberInCart = 1  // Set default quantity to 1
        managementCart.insertFood(item)  // Add item to cart
        Toast.makeText(this, "${item.title} added to cart", Toast.LENGTH_SHORT).show()  // Show success message
    }
}
