package com.example.Helper

import android.content.Context
import android.util.Log
import android.widget.Toast
import com.example.AksApp.Model.ItemsModel
import com.example.AksApp.Helper.ChangeNumberItemsListener

class ManagmentCart(val context: Context) {

    private val tinyDB = TinyDB(context)  // TinyDB instance for data storage

    // Add or update a food item in the cart
    fun insertFood(item: ItemsModel) {
        var listFood = getListCart()
        val existAlready = listFood.any { it.title == item.title }
        val index = listFood.indexOfFirst { it.title == item.title }

        if (existAlready) {
            listFood[index].numberInCart = item.numberInCart
        } else {
            listFood.add(item)
        }
        tinyDB.putListObject("CartList", listFood)  // Save updated list to TinyDB
        Toast.makeText(context, "Added to your Cart", Toast.LENGTH_SHORT).show()  // Notify user
    }

    // Retrieve the list of items in the cart
    fun getListCart(): ArrayList<ItemsModel> {
        return tinyDB.getListObject("CartList") ?: arrayListOf()  // Get list or return empty
    }

    // Decrease the item count or remove the item from the cart
    fun minusItem(listFood: ArrayList<ItemsModel>, position: Int, listener: ChangeNumberItemsListener) {
        if (listFood[position].numberInCart == 1) {
            listFood.removeAt(position)  // Remove item if count is 1
        } else {
            listFood[position].numberInCart--  // Decrease item count
        }
        tinyDB.putListObject("CartList", listFood)  // Save updated list to TinyDB
        listener.onChanged()  // Notify listener of change
    }

    // Increase the item count in the cart
    fun plusItem(listFood: ArrayList<ItemsModel>, position: Int, listener: ChangeNumberItemsListener) {
        listFood[position].numberInCart++  // Increase item count
        tinyDB.putListObject("CartList", listFood)  // Save updated list to TinyDB
        listener.onChanged()  // Notify listener of change
    }

    // Calculate the total fee for all items in the cart
    fun getTotalFee(): Double {
        val listFood = getListCart()
        var fee = 0.0
        for (item in listFood) {
            fee += item.price * item.numberInCart  // Sum up the total fee
        }
        return fee  // Return the total fee
    }

    // Clear all items from the cart
    fun clearCart() {
        tinyDB.putListObject("CartList", arrayListOf<ItemsModel>())  // Clear cart list
        Log.d("ManagementCart", "Cart has been cleared")  // Log clearing action
    }
}
