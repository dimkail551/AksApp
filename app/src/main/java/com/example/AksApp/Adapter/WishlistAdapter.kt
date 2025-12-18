package com.example.AksApp.Adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.request.RequestOptions
import com.example.AksApp.Model.ItemsModel
import com.example.AksApp.databinding.ViewholderWishlistBinding

class WishlistAdapter(
    private val wishlistItems: MutableList<ItemsModel>,  // List of items in the wishlist
    private val context: Context,  // Context to access resources and display Toast messages
    private val onRemoveClick: (ItemsModel) -> Unit,  // Callback for the remove button action
    private val onAddToCartClick: (ItemsModel) -> Unit  // Callback for the add-to-cart button action
) : RecyclerView.Adapter<WishlistAdapter.ViewHolder>() {

    // ViewHolder class to hold and manage the views for each item
    class ViewHolder(val binding: ViewholderWishlistBinding) : RecyclerView.ViewHolder(binding.root)

    // Creates new ViewHolder instances
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        // Inflate the item layout for the ViewHolder
        val binding = ViewholderWishlistBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    // Binds data to the ViewHolder
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = wishlistItems[position]  // Get the item at the current position

        // Set item data to the views
        holder.binding.titleTxt.text = item.title
        holder.binding.priceTxt.text = "$${item.price}"

        // Configure Glide to load the image from the URL
        val requestOptions = RequestOptions().transform(CenterCrop())  // CenterCrop transformation to fit image in the ImageView
        Glide.with(holder.itemView.context)
            .load(item.picUrl[0])  // Load the first image URL
            .apply(requestOptions)  // Apply the request options
            .into(holder.binding.pic)  // Set the image into the ImageView

        // Set up the click listener for the remove button
        holder.binding.removeWishlistBtn.setOnClickListener {
            onRemoveClick(item)  // Trigger the remove action callback
        }

        // Set up the click listener for the add-to-cart button
        holder.binding.addToCartBtn.setOnClickListener {
            onAddToCartClick(item)  // Trigger the add-to-cart action callback
        }
    }

    // Returns the number of items in the wishlist
    override fun getItemCount(): Int = wishlistItems.size

    // Removes an item from the wishlist and updates the RecyclerView
    fun removeItem(item: ItemsModel) {
        val position = wishlistItems.indexOf(item)  // Find the position of the item
        if (position >= 0) {
            wishlistItems.removeAt(position)  // Remove the item from the list
            notifyItemRemoved(position)  // Notify RecyclerView that an item was removed
        } else {
            Toast.makeText(context, "Item not found in wishlist", Toast.LENGTH_SHORT).show()  // Show a Toast message if the item was not found
        }
    }
}
