package com.example.AksApp.activity

import com.example.AksApp.Adapter.CommentsAdapter
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.AksApp.Adapter.ColorAdapter
import com.example.AksApp.Adapter.SizeAdapter
import com.example.AksApp.Adapter.SliderAdapter
import com.example.AksApp.Model.ItemsModel
import com.example.AksApp.Model.SliderModel
import com.example.AksApp.databinding.ActivityDetailBinding
import com.example.Helper.ManagmentCart
import com.example.AksApp.Helper.LanguageHelper
import com.example.AksApp.Helper.ManagmentWishlist

import com.example.AksApp.Model.CommentModel
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * DetailActivity displays the details of an item, including the description, images, and allows the user to add comments,
 * add the item to the cart, or to the wishlist.
 */
class DetailActivity : BaseActivity() {

    // View binding for the ActivityDetail layout
    private lateinit var binding: ActivityDetailBinding
    // The item whose details are being displayed
    private lateinit var item: ItemsModel
    // A constant for the number of items ordered (default is 1)
    private val numberOrder = 1
    // Manages cart operations like adding items to the cart
    private lateinit var managementCart: ManagmentCart
    // Firebase reference for retrieving and saving comments
    private lateinit var databaseReference: DatabaseReference
    // Adapter for displaying comments in the RecyclerView
    private lateinit var commentsAdapter: CommentsAdapter
    // List holding comments for the item
    private val commentsList = ArrayList<CommentModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Set the locale based on the saved language preference
        val languageCode = LanguageHelper.getSavedLanguage(this)
        LanguageHelper.setLocale(this, languageCode)

        // Initialize view binding
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Initialize ManagmentCart and Firebase instances
        managementCart = ManagmentCart(this)
        databaseReference = FirebaseDatabase.getInstance().getReference("comments")

        // Retrieve item details passed from the previous activity
        getBundle()
        // Set up the banners and views for the item
        banners()
        // Initialize lists for sizes and colors
        initLists()
        // Set up the RecyclerView for displaying comments
        setupCommentsRecyclerView()
        // Fetch comments from the database and update the RecyclerView
        fetchComments()

        // Set up click listeners for the submit comment button and the wishlist button
        binding.submitCommentBtn.setOnClickListener {
            submitComment()
        }
        binding.heartBtn.setOnClickListener {
            toggleWishlist()
        }
    }

    /**
     * Sets up the RecyclerView for displaying comments.
     * The RecyclerView uses a LinearLayoutManager to display comments in a vertical list.
     */
    private fun setupCommentsRecyclerView() {
        commentsAdapter = CommentsAdapter(commentsList)
        binding.commentsRecyclerView.layoutManager = LinearLayoutManager(this)
        binding.commentsRecyclerView.adapter = commentsAdapter
    }

    /**
     * Fetches comments from Firebase Realtime Database and updates the RecyclerView.
     */
    private fun fetchComments() {
        // Query the database for comments related to the item based on item title
        val commentsRef = databaseReference.orderByChild("itemId").equalTo(item.title)
        commentsRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                commentsList.clear()  // Clear the existing list of comments
                for (commentSnapshot in snapshot.children) {
                    // Convert each snapshot to a CommentModel object and add it to the list
                    val comment = commentSnapshot.getValue(CommentModel::class.java)
                    if (comment != null) {
                        commentsList.add(comment)
                    }
                }
                // Sort comments by timestamp in descending order
                commentsList.sortByDescending { it.timestamp }
                // Notify the adapter of the data change
                commentsAdapter.notifyDataSetChanged()
            }

            override fun onCancelled(error: DatabaseError) {
                // Show a Toast message if there was an error fetching comments
                Toast.makeText(this@DetailActivity, "Failed to load comments", Toast.LENGTH_SHORT).show()
            }
        })
    }

    /**
     * Initializes lists for item sizes and colors, and sets up adapters for displaying them.
     */
    private fun initLists() {
        val sizeList = ArrayList<String>()
        // Populate the size list from the item's size data
        for (size in item.size) {
            sizeList.add(size.toString())
        }
        // Set up the SizeAdapter for the size list
        binding.sizeList.adapter = SizeAdapter(sizeList)
        binding.sizeList.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)

        val colorList = ArrayList<String>()
        // Populate the color list from the item's image URLs
        for (imageUrl in item.picUrl) {
            colorList.add(imageUrl)
        }
        // Set up the ColorAdapter for the color list
        binding.colorList.adapter = ColorAdapter(colorList)
        binding.colorList.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
    }

    /**
     * Sets up the image slider for the item and adds a dot indicator if there are multiple images.
     */
    private fun banners() {
        val sliderItems = ArrayList<SliderModel>()
        // Populate the slider items with image URLs
        for (imageUrl in item.picUrl) {
            sliderItems.add(SliderModel(imageUrl))
        }
        // Set up the SliderAdapter for the image slider
        binding.slider.adapter = SliderAdapter(sliderItems, binding.slider)
        binding.slider.clipToPadding = false
        binding.slider.clipChildren = false
        binding.slider.offscreenPageLimit = 3
        binding.slider.getChildAt(0).overScrollMode = RecyclerView.OVER_SCROLL_NEVER

        // Show the dot indicator if there is more than one image
        if (sliderItems.size > 1) {
            binding.dotIndicator.visibility = View.VISIBLE
            binding.dotIndicator.attachTo(binding.slider)
        }
    }

    /**
     * Toggles the item between the wishlist and the cart.
     */
    private fun toggleWishlist() {
        // Check if the item is already in the wishlist
        val isAddedToWishlist = ManagmentWishlist(this).isItemInWishlist(item.title)
        if (isAddedToWishlist) {
            // If it is, remove it from the wishlist
            ManagmentWishlist(this).removeFromWishlist(item.title)
            Toast.makeText(this, "Removed from Wishlist", Toast.LENGTH_SHORT).show()
        } else {
            // If it is not, add it to the wishlist
            ManagmentWishlist(this).addToWishlist(item)
            Toast.makeText(this, "Added to Wishlist", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Retrieves the item details from the Intent and sets up the UI elements with the item's information.
     */
    private fun getBundle() {
        // Get the item object from the Intent extras
        item = intent.getParcelableExtra("object")!!

        // Update the UI elements with the item's details
        binding.titleTxt.text = item.title
        binding.descriptionTxt.text = item.description
        binding.priceTxt.text = "$" + item.price
        binding.ratingTxt.text = "${item.rating} Rating"
        // Set up the Add to Cart button to add the item to the cart
        binding.addToCartBtn.setOnClickListener {
            item.numberInCart = numberOrder
            managementCart.insertFood(item)
        }

        // Set up the back button to close the activity
        binding.backBtn.setOnClickListener { finish() }
        // Set up the cart button to navigate to the CartActivity
        binding.cartBtn.setOnClickListener {
            startActivity(Intent(this@DetailActivity, CartActivity::class.java))
        }
    }

    /**
     * Gets the current date and time in the format "dd/MM/yyyy HH:mm:ss".
     * @return The formatted current date and time.
     */
    private fun getCurrentDateTime(): String {
        val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault())
        return dateFormat.format(Date())
    }

    /**
     * Submits a new comment to the Firebase database.
     * Checks if the comment text is not empty and creates a new CommentModel object.
     * Updates the database with the new comment and provides feedback to the user.
     */
    private fun submitComment() {
        val commentText = binding.commentEditText.text.toString()
        if (commentText.isNotEmpty()) {
            // Generate a new comment ID
            val commentId = databaseReference.push().key ?: return
            // Create a new CommentModel object with the comment text and current date/time
            val comment = CommentModel(text = commentText, date = getCurrentDateTime(), timestamp = System.currentTimeMillis(), itemId = item.title)
            // Save the new comment to the Firebase database
            databaseReference.child(commentId).setValue(comment).addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    // Notify the user of successful comment submission
                    Toast.makeText(this, "Comment added successfully", Toast.LENGTH_SHORT).show()
                    // Clear the comment EditText
                    binding.commentEditText.text.clear()
                } else {
                    // Notify the user of failure in submitting the comment
                    Toast.makeText(this, "Failed to add comment", Toast.LENGTH_SHORT).show()
                }
            }
        } else {
            // Notify the user if the comment text is empty
            Toast.makeText(this, "Comment cannot be empty", Toast.LENGTH_SHORT).show()
        }
    }
}
