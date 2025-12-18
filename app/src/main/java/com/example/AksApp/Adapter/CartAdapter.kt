package com.example.AksApp.Adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.request.RequestOptions
import com.example.AksApp.Model.ItemsModel
import com.example.AksApp.databinding.ViewholderCartBinding
import com.example.Helper.ManagmentCart
import com.example.AksApp.Helper.ChangeNumberItemsListener

class CartAdapter(
    private val listItemSelected: ArrayList<ItemsModel>,  // List of items in the cart
    context: Context,
    var changeNumberItemsListener: ChangeNumberItemsListener? = null  // Callback for changes in item numbers
) : RecyclerView.Adapter<CartAdapter.ViewHolder>() {

    class ViewHolder(val binding: ViewholderCartBinding) : RecyclerView.ViewHolder(binding.root)  // ViewHolder for cart item

    private val managementCart = ManagmentCart(context)  // Manages cart operations

    // Inflate the layout and create ViewHolder
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartAdapter.ViewHolder {
        val binding = ViewholderCartBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    // Bind data to the ViewHolder
    override fun onBindViewHolder(holder: CartAdapter.ViewHolder, position: Int) {
        val item = listItemSelected[position]

        holder.binding.titleTxt.text = item.title  // Set item title
        holder.binding.feeEachItem.text = "$${item.price}"  // Set item price
        holder.binding.totalEachItem.text = "$${Math.round(item.numberInCart * item.price)}"  // Set total price for the item
        holder.binding.numberItemTxt.text = item.numberInCart.toString()  // Set item quantity

        // Load item image
        Glide.with(holder.itemView.context)
            .load(item.picUrl[0])
            .apply(RequestOptions().transform(CenterCrop()))
            .into(holder.binding.pic)

        // Increase item quantity
        holder.binding.plusCartBtn.setOnClickListener {
            managementCart.plusItem(
                listItemSelected,
                position,
                object : ChangeNumberItemsListener {
                    override fun onChanged() {
                        notifyDataSetChanged()  // Refresh RecyclerView
                        changeNumberItemsListener?.onChanged()  // Notify changes to listener
                    }
                }
            )
        }

        // Decrease item quantity
        holder.binding.minusCartBtn.setOnClickListener {
            managementCart.minusItem(
                listItemSelected,
                position,
                object : ChangeNumberItemsListener {
                    override fun onChanged() {
                        notifyDataSetChanged()  // Refresh RecyclerView
                        changeNumberItemsListener?.onChanged()  // Notify changes to listener
                    }
                }
            )
        }
    }

    // Return the number of items in the list
    override fun getItemCount(): Int = listItemSelected.size
}
