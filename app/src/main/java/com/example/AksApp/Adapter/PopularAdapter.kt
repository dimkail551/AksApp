package com.example.AksApp.Adapter

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.request.RequestOptions
import com.example.AksApp.Model.ItemsModel
import com.example.AksApp.activity.DetailActivity
import com.example.AksApp.databinding.ViewholderRecommendedBinding

class PopularAdapter(private val originalItems: MutableList<ItemsModel>) :
    RecyclerView.Adapter<PopularAdapter.ViewHolder>() {

    private var filteredItems: MutableList<ItemsModel> = ArrayList(originalItems)  // Filtered list of items
    private var context: Context? = null  // Context for starting activities

    class ViewHolder(val binding: ViewholderRecommendedBinding) : RecyclerView.ViewHolder(binding.root)  // ViewHolder for item views

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        context = parent.context  // Initialize context
        val binding = ViewholderRecommendedBinding.inflate(LayoutInflater.from(context), parent, false)  // Inflate item layout
        return ViewHolder(binding)  // Return new ViewHolder
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = filteredItems[position]  // Get the item at the current position
        holder.binding.titleTxt.text = item.title  // Set item title
        holder.binding.priceTxt.text = "$" + item.price.toString()  // Set item price
        holder.binding.ratingTxt.text = item.rating.toString()  // Set item rating

        // Load item image
        val requestOptions = RequestOptions().transform(CenterCrop())
        Glide.with(holder.itemView.context)
            .load(item.picUrl[0])
            .apply(requestOptions)
            .into(holder.binding.pic)

        // Set item click listener to open DetailActivity
        holder.itemView.setOnClickListener {
            val intent = Intent(holder.itemView.context, DetailActivity::class.java)
            intent.putExtra("object", item)  // Pass the item to DetailActivity
            holder.itemView.context.startActivity(intent)  // Start DetailActivity
        }
    }

    override fun getItemCount(): Int = filteredItems.size  // Return the number of filtered items

    fun filterByText(query: String) {
        filteredItems.clear()  // Clear the filtered items list
        if (query.isEmpty()) {
            filteredItems.addAll(originalItems)  // Show all items if query is empty
        } else {
            val filteredResults = originalItems.filter { it.title.contains(query, ignoreCase = true) }
            filteredItems.addAll(filteredResults)  // Filter items by text query
        }
        notifyDataSetChanged()  // Notify adapter of data changes
    }

    fun filterByBrand(brandTitle: String?) {
        filteredItems.clear()  // Clear the filtered items list
        if (brandTitle == null) {
            filteredItems.addAll(originalItems)  // Show all items if no brand is selected
        } else {
            val filteredResults = originalItems.filter { it.title.contains(brandTitle, ignoreCase = true) }
            filteredItems.addAll(filteredResults)  // Filter items by brand
        }
        notifyDataSetChanged()  // Notify adapter of data changes
    }
}
