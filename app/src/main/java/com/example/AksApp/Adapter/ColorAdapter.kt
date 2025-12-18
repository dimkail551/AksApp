package com.example.AksApp.Adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.AksApp.R
import com.example.AksApp.databinding.ViewholderColorBinding

class ColorAdapter(val items: MutableList<String>) : RecyclerView.Adapter<ColorAdapter.Viewholder>() {

    private var selectedPosition = -1  // Track the currently selected item position
    private var lastSelectedPosition = -1  // Track the previously selected item position
    private lateinit var context: Context

    inner class Viewholder(val binding: ViewholderColorBinding) : RecyclerView.ViewHolder(binding.root)  // ViewHolder for color item

    // Create new ViewHolder instances
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ColorAdapter.Viewholder {
        context = parent.context
        val binding = ViewholderColorBinding.inflate(LayoutInflater.from(context), parent, false)
        return Viewholder(binding)
    }

    // Bind data to the ViewHolder
    override fun onBindViewHolder(holder: ColorAdapter.Viewholder, position: Int) {
        // Load color image
        Glide.with(holder.itemView.context)
            .load(items[position])
            .into(holder.binding.pic)

        // Handle item click
        holder.binding.root.setOnClickListener {
            lastSelectedPosition = selectedPosition  // Store previous selection
            selectedPosition = position  // Update current selection
            notifyItemChanged(lastSelectedPosition)  // Refresh previous item
            notifyItemChanged(selectedPosition)  // Refresh current item
        }

        // Update background based on selection state
        if (selectedPosition == position) {
            holder.binding.colorLayout.setBackgroundResource(R.drawable.grey_bg_selected)  // Selected item background
        } else {
            holder.binding.colorLayout.setBackgroundResource(R.drawable.grey_bg)  // Unselected item background
        }
    }

    // Return the total number of items
    override fun getItemCount(): Int = items.size
}
