package com.example.AksApp.Adapter

import android.content.Context
import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.ImageViewCompat
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.AksApp.Model.BrandModel
import com.example.AksApp.R
import com.example.AksApp.databinding.ViewholderBrandBinding

class BrandAdapter(
    val items: List<BrandModel>,
    private val onBrandSelected: (BrandModel?) -> Unit // Callback for brand selection
) : RecyclerView.Adapter<BrandAdapter.Viewholder>() {

    private var selectedPosition: Int? = null  // Tracks the selected item position
    private lateinit var context: Context

    // ViewHolder class for individual items
    class Viewholder(val binding: ViewholderBrandBinding) : RecyclerView.ViewHolder(binding.root)

    // Inflate the layout and create ViewHolder
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Viewholder {
        context = parent.context
        val binding = ViewholderBrandBinding.inflate(LayoutInflater.from(context), parent, false)
        return Viewholder(binding)
    }

    // Bind data to the ViewHolder
    override fun onBindViewHolder(holder: Viewholder, position: Int) {
        val item = items[position]

        holder.binding.title.text = item.title  // Set brand title

        Glide.with(holder.itemView.context)  // Load brand image
            .load(item.picUrl)
            .into(holder.binding.pic)

        // Handle item clicks
        holder.binding.root.setOnClickListener {
            if (selectedPosition == position) {
                // Deselect if the same item is clicked
                selectedPosition = null
                onBrandSelected(null)  // Notify no brand is selected
            } else {
                // Select a new item
                selectedPosition = position
                onBrandSelected(item)  // Notify the selected brand
            }
            notifyDataSetChanged()  // Refresh the RecyclerView
        }

        // Update UI based on whether this item is selected
        if (selectedPosition == position) {
            holder.binding.pic.setBackgroundResource(0)  // Remove background from image
            holder.binding.mainLayout.setBackgroundResource(R.drawable.purple_bg)  // Set selected background
            ImageViewCompat.setImageTintList(
                holder.binding.pic,
                ColorStateList.valueOf(context.getColor(R.color.white))  // Set image tint to white
            )
            holder.binding.title.visibility = View.VISIBLE  // Show title
        } else {
            holder.binding.pic.setBackgroundResource(R.drawable.grey_bg)  // Set background for unselected items
            holder.binding.mainLayout.setBackgroundResource(0)  // Remove selected background
            ImageViewCompat.setImageTintList(
                holder.binding.pic,
                ColorStateList.valueOf(context.getColor(R.color.black))  // Set image tint to black
            )
            holder.binding.title.visibility = View.GONE  // Hide title
        }
    }

    // Return the number of items
    override fun getItemCount(): Int = items.size
}
