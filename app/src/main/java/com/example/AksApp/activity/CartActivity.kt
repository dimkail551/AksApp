package com.example.AksApp.activity

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.AksApp.Adapter.CartAdapter
import com.example.AksApp.databinding.ActivityCartBinding
import com.example.Helper.ManagmentCart
import com.example.AksApp.Helper.ChangeNumberItemsListener
import com.example.AksApp.Helper.LanguageHelper
import com.example.AksApp.Model.Order

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase

/**
 * CartActivity displays the user's cart, allowing them to view items, calculate totals, and proceed to checkout.
 */
class CartActivity : BaseActivity() {

    // View binding for the ActivityCart layout
    private lateinit var binding: ActivityCartBinding
    // Manages cart operations such as adding, removing items, and calculating totals
    private lateinit var managmentCart: ManagmentCart
    // Holds the calculated tax amount
    private var tax: Double = 0.0
    // Firebase reference for storing orders
    private lateinit var databaseReference: DatabaseReference
    // Firebase Authentication instance for user management
    private lateinit var firebaseAuth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Set the locale based on the saved language preference
        val languageCode = LanguageHelper.getSavedLanguage(this)
        LanguageHelper.setLocale(this, languageCode)

        // Initialize view binding
        binding = ActivityCartBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Initialize ManagmentCart and Firebase instances
        managmentCart = ManagmentCart(this)
        firebaseAuth = FirebaseAuth.getInstance()
        databaseReference = FirebaseDatabase.getInstance().getReference("orders")

        // Set up views and listeners
        setVariable()
        // Initialize the cart list view
        initCartList()
        // Calculate cart totals
        calculateCart()
    }

    /**
     * Initializes the RecyclerView for the cart list and sets up a listener for changes in item quantities.
     */
    private fun initCartList() {
        // Set up the RecyclerView with a vertical layout manager
        binding.viewCart.layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
        // Set up the CartAdapter with the cart items and a listener for item quantity changes
        binding.viewCart.adapter = CartAdapter(managmentCart.getListCart(), this, object : ChangeNumberItemsListener {
            override fun onChanged() {
                // Recalculate the cart totals when items are changed
                calculateCart()
            }
        })
        // Show or hide the empty cart message and scroll view based on whether the cart is empty
        with(binding) {
            emptyTxt.visibility =
                if (managmentCart.getListCart().isEmpty()) View.VISIBLE else View.GONE
            scrollView2.visibility =
                if (managmentCart.getListCart().isEmpty()) View.GONE else View.VISIBLE
        }
    }

    /**
     * Calculates the total cost of the cart, including item total, tax, and delivery fee.
     */
    private fun calculateCart() {
        val discount = 0.10  // Fixed discount percentage
        val delivery = 10.0  // Fixed delivery fee

        // Calculate the tax amount (10% of the total item fee)
        tax = Math.round((managmentCart.getTotalFee() * discount) * 100) / 100.0

        // Calculate item total and overall total
        val itemTotal = Math.round(managmentCart.getTotalFee() * 100) / 100.0
        val total = itemTotal + tax + delivery

        // Update the UI with the calculated values
        with(binding) {
            totalFeeTxt.text = "$$itemTotal"
            taxTxt.text = "$$tax"
            deliveryTxt.text = "$$delivery"
            totalTxt.text = "$$total"
        }
    }

    /**
     * Sets up click listeners for buttons and other interactive elements.
     */
    private fun setVariable() {
        // Set up the back button to close the activity
        binding.backBtn.setOnClickListener { finish() }

        // Set up the checkout button to initiate the checkout process
        binding.button2.setOnClickListener {
            checkout()
        }
    }

    /**
     * Handles the checkout process, including creating a new order and saving it to Firebase.
     */
    private fun checkout() {
        Log.d("CartActivity", "Checkout button pressed")

        // Use a fixed user ID for demonstration purposes
        val userId = "user123"
        // Generate a new unique order ID for the order
        val orderId = databaseReference.push().key ?: run {
            Log.d("CartActivity", "Failed to generate Order ID")
            Toast.makeText(this, "Failed to place order. Please try again.", Toast.LENGTH_SHORT).show()
            return
        }

        // Retrieve cart items and calculate costs
        val cartItems = managmentCart.getListCart()
        val subtotal = managmentCart.getTotalFee()
        val deliveryFee = 10.0
        val taxAmount = tax
        val total = subtotal + taxAmount + deliveryFee

        // Create a new Order object with the collected information
        val order = Order(userId, subtotal, deliveryFee, taxAmount, total, cartItems)

        // Save the order to Firebase Database
        databaseReference.child(orderId).setValue(order).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                // Notify the user of successful order placement
                Toast.makeText(this, "Order placed successfully!", Toast.LENGTH_SHORT).show()
                // Clear the cart after a successful order
                managmentCart.clearCart()
                // Close the activity
                finish()
            } else {
                // Notify the user of failure in placing the order
                Toast.makeText(this, "Failed to place order. Please try again.", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
