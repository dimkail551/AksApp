package com.example.AksApp.Adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterInside
import com.bumptech.glide.request.RequestOptions
import com.example.AksApp.Model.SliderModel
import com.example.AksApp.R

class SliderAdapter(
    private var sliderItems: List<SliderModel>,  // List of slider items
    private val viewPager2: ViewPager2  // ViewPager2 to automatically scroll
) : RecyclerView.Adapter<SliderAdapter.SliderViewHolder>() {

    private lateinit var context: Context  // Context for loading resources
    private val runnable = Runnable {
        // Recreate the runnable to keep the viewPager2 scrolling
        viewPager2.currentItem = 0  // Reset to the first item
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SliderViewHolder {
        context = parent.context  // Initialize context
        val view = LayoutInflater.from(context).inflate(R.layout.slider_item_container, parent, false)  // Inflate the item layout
        return SliderViewHolder(view)  // Return new ViewHolder
    }

    override fun onBindViewHolder(holder: SliderViewHolder, position: Int) {
        holder.setImage(sliderItems[position], context)  // Bind data to the ViewHolder
        if (position == sliderItems.lastIndex - 1) {
            // Schedule runnable to keep the ViewPager2 scrolling
            viewPager2.post(runnable)
        }
    }

    override fun getItemCount(): Int = sliderItems.size  // Return the number of slider items

    class SliderViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val imageView: ImageView = itemView.findViewById(R.id.imageSlide)  // ImageView for slider item

        fun setImage(sliderItem: SliderModel, context: Context) {
            val requestOptions = RequestOptions().transform(CenterInside())  // Request options for image
            Glide.with(context)
                .load(sliderItem.url)  // Load image from URL
                .apply(requestOptions)
                .into(imageView)  // Set image into ImageView
        }
    }
}
