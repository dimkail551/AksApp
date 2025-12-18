package com.example.AksApp.Adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.AksApp.R
import com.example.AksApp.databinding.ViewholderSizeBinding

class SizeAdapter(val items: MutableList<String>) :
    RecyclerView.Adapter<SizeAdapter.Viewholder>() {

    private var selectedPosition = -1  // Position of the currently selected item
    private var lastSelectedPosition = -1  // Position of the previously selected item
    private lateinit var context: Context  // Context for accessing resources

    inner class Viewholder(val binding: ViewholderSizeBinding) : RecyclerView.ViewHolder(binding.root)  // ViewHolder for item views

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Viewholder {
        context = parent.context  // Initialize context
        val binding = ViewholderSizeBinding.inflate(LayoutInflater.from(context), parent, false)  // Inflate item layout
        return Viewholder(binding)  // Return new ViewHolder
    }

    override fun onBindViewHolder(holder: Viewholder, position: Int) {
        holder.binding.sizeTxt.text = items[position]  // Set the text for size

        // Handle item click events
        holder.binding.root.setOnClickListener {
            lastSelectedPosition = selectedPosition  // Update last selected position
            selectedPosition = position  // Set the new selected position
            notifyItemChanged(lastSelectedPosition)  // Notify item change for previous selected item
            notifyItemChanged(selectedPosition)  // Notify item change for the new selected item
        }

        // Update the appearance based on selection
        if (selectedPosition == position) {
            holder.binding.colorLayout.setBackgroundResource(R.drawable.grey_bg_selected)  // Highlight selected item
            holder.binding.sizeTxt.setTextColor(context.resources.getColor(R.color.purple_500))  // Change text color for selected item
        } else {
            holder.binding.colorLayout.setBackgroundResource(R.drawable.grey_bg)  // Default background for unselected item
            holder.binding.sizeTxt.setTextColor(context.resources.getColor(R.color.black))  // Default text color for unselected item
        }
    }

    override fun getItemCount(): Int = items.size  // Return the number of items
}
