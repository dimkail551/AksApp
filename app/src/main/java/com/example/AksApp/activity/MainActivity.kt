package com.example.AksApp.activity

import android.content.Intent
import android.os.Bundle
import android.transition.ChangeBounds
import android.transition.TransitionManager
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.SearchView
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.AksApp.Adapter.BrandAdapter
import com.example.AksApp.Adapter.PopularAdapter
import com.example.AksApp.Helper.LanguageHelper
import com.example.AksApp.Model.BrandModel
import com.example.AksApp.Model.ItemsModel
import com.example.AksApp.R
import com.example.AksApp.ViewModel.MainViewModel
import com.example.AksApp.databinding.ActivityMainBinding

class MainActivity : BaseActivity() {
    private lateinit var popularAdapter: PopularAdapter
    private val viewModel = MainViewModel()
    private lateinit var binding: ActivityMainBinding
    private var isExpanded = false
    private val originalItems = mutableListOf<ItemsModel>()

    // Set up the activity layout and initialize language settings
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val languageCode = LanguageHelper.getSavedLanguage(this)  // Get saved language code
        LanguageHelper.setLocale(this, languageCode)  // Set the locale based on the saved language

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val wishlistBtn = findViewById<ImageButton>(R.id.imageButton3)
        val imageButton1 = findViewById<ImageButton>(R.id.imageButton1)
        val cartBtn = findViewById<ImageButton>(R.id.cartBtn)
        val heartBtn = findViewById<ImageView>(R.id.heartBtn)

        imageButton1.setOnClickListener {
            // Navigate to IntroActivity and finish MainActivity
            val intent = Intent(this, IntroActivity::class.java)
            finish()
            startActivity(intent)
        }

        cartBtn.setOnClickListener {
            // Navigate to CartActivity
            val intent = Intent(this, CartActivity::class.java)
            startActivity(intent)
        }

        wishlistBtn.setOnClickListener {
            // Navigate to WishlistActivity
            val intent = Intent(this, WishlistActivity::class.java)
            startActivity(intent)
        }

        setupSearchView()  // Initialize the search view
        initBrand()  // Set up the brand list
        initPopular()  // Set up the popular items list
    }

    // Set up the search view with listeners
    private fun setupSearchView() {
        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                return false  // No action on text submit
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                // Filter popular items based on query text
                if (!newText.isNullOrEmpty()) {
                    popularAdapter.filterByText(newText.toString())
                } else {
                    popularAdapter.filterByText("")
                }
                return false
            }
        })

        // Expand or collapse search view based on focus
        binding.searchView.setOnQueryTextFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                if (!isExpanded) {
                    expandSearchView()  // Expand the search view
                }
            } else {
                collapseSearchView()  // Collapse the search view
            }
        }
    }

    // Expand the search view
    private fun expandSearchView() {
        val changeBounds = ChangeBounds()
        changeBounds.duration = 300

        TransitionManager.beginDelayedTransition(binding.searchContainer, changeBounds)
        val layoutParams = binding.searchView.layoutParams
        layoutParams.width = ViewGroup.LayoutParams.MATCH_PARENT  // Set to match parent width
        binding.searchView.layoutParams = layoutParams
        isExpanded = true
    }

    // Collapse the search view
    private fun collapseSearchView() {
        val changeBounds = ChangeBounds()
        changeBounds.duration = 300

        TransitionManager.beginDelayedTransition(binding.searchContainer, changeBounds)
        val layoutParams = binding.searchView.layoutParams
        layoutParams.width = ViewGroup.LayoutParams.WRAP_CONTENT  // Set to wrap content width
        binding.searchView.layoutParams = layoutParams
        isExpanded = false
    }

    // Initialize and display the brand list
    private fun initBrand() {
        binding.progressBarBrand.visibility = View.VISIBLE  // Show progress bar
        viewModel.brands.observe(this, Observer {
            binding.viewBrand.layoutManager =
                LinearLayoutManager(this@MainActivity, LinearLayoutManager.HORIZONTAL, false)
            binding.viewBrand.adapter = BrandAdapter(it) { selectedBrand ->
                popularAdapter.filterByBrand(selectedBrand?.title)  // Filter popular items by selected brand
            }
            binding.progressBarBrand.visibility = View.GONE  // Hide progress bar
        })
        viewModel.loadBrand()  // Load brand data
    }

    // Initialize and display the popular items list
    private fun initPopular() {
        binding.progressBarPopular.visibility = View.VISIBLE  // Show progress bar
        viewModel.popular.observe(this, Observer {
            originalItems.clear()  // Clear the original items list
            originalItems.addAll(it)  // Add new items to the list
            popularAdapter = PopularAdapter(originalItems)  // Set up the adapter
            binding.viewPopular.layoutManager = GridLayoutManager(this@MainActivity, 2)  // Set up the layout manager
            binding.viewPopular.adapter = popularAdapter  // Set up the adapter
            binding.progressBarPopular.visibility = View.GONE  // Hide progress bar
        })
        viewModel.loadPopular()  // Load popular items data
    }

    // Filter popular items by selected brand
    private fun filterByBrand(selectedBrand: BrandModel) {
        popularAdapter.filterByBrand(selectedBrand.title)
    }
}
