package com.example.AksApp.Helper

import android.content.Context
import com.example.AksApp.Model.ItemsModel
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

/**
 * Manages operations related to the wishlist, including adding, removing, and checking items.
 */
class ManagmentWishlist(private val context: Context) {

    /**
     * Adds an item to the wishlist.
     * @param item The item to be added.
     */
    fun addToWishlist(item: ItemsModel) {
        val wishlist = getWishlist()
        wishlist.add(item)
        saveWishlist(wishlist)
    }

    /**
     * Removes an item from the wishlist based on the item title.
     * @param title The title of the item to be removed.
     */
    fun removeFromWishlist(title: String) {
        val wishlist = getWishlist()
        wishlist.removeAll { it.title == title }
        saveWishlist(wishlist)
    }

    /**
     * Checks if an item is in the wishlist.
     * @param title The title of the item to check.
     * @return True if the item is in the wishlist, false otherwise.
     */
    fun isItemInWishlist(title: String): Boolean {
        val wishlist = getWishlist()
        return wishlist.any { it.title == title }
    }

    /**
     * Retrieves the current wishlist.
     * @return A list of items currently in the wishlist.
     */
    fun getWishlist(): MutableList<ItemsModel> {
        val sharedPref = context.getSharedPreferences("wishlist", Context.MODE_PRIVATE)
        val gson = Gson()
        val json = sharedPref.getString("wishlist_items", null)
        val type = object : TypeToken<MutableList<ItemsModel>>() {}.type
        // Deserialize the JSON string to a list of ItemsModel objects
        return if (json != null) {
            gson.fromJson(json, type) ?: mutableListOf()
        } else {
            mutableListOf()
        }
    }

    /**
     * Saves the current wishlist to SharedPreferences.
     * @param wishlist The list of items to be saved.
     */
    private fun saveWishlist(wishlist: MutableList<ItemsModel>) {
        val sharedPref = context.getSharedPreferences("wishlist", Context.MODE_PRIVATE)
        val editor = sharedPref.edit()
        val gson = Gson()
        val json = gson.toJson(wishlist)
        // Serialize the list of ItemsModel objects to a JSON string
        editor.putString("wishlist_items", json)
        editor.apply()
    }
}