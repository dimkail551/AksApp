package com.example.AksApp.Model

import android.os.Parcel
import android.os.Parcelable

// Data model for an item in the e-commerce application
class ItemsModel (
    var title: String = "",  // Title of the item
    var description: String = "",  // Description of the item
    var picUrl: ArrayList<String> = ArrayList(),  // List of URLs for the item images
    var size: ArrayList<String> = ArrayList(),  // List of available sizes for the item
    var price: Double = 0.0,  // Price of the item
    var rating: Double = 0.0,  // Rating of the item
    var numberInCart: Int = 0  // Number of items in the cart
) : Parcelable {  // Implements Parcelable interface for inter-component data transfer

    // Constructor to recreate the object from a Parcel
    constructor(parcel: Parcel): this(
        // Read data from the Parcel and initialize properties
        parcel.readString().toString(),
        parcel.readString().toString(),
        parcel.createStringArrayList() as ArrayList<String>,
        parcel.createStringArrayList() as ArrayList<String>,
        parcel.readDouble(),
        parcel.readDouble(),
        parcel.readInt()
    )

    // Describe the contents of the Parcelable object (usually returns 0)
    override fun describeContents(): Int {
        return 0
    }

    // Write the object's data to the Parcel
    override fun writeToParcel(dest: Parcel, flags: Int) {
        // Write properties to the Parcel
        dest.writeString(title)
        dest.writeString(description)
        dest.writeStringList(picUrl)  // Write the list of image URLs
        dest.writeStringList(size)  // Write the list of available sizes
        dest.writeDouble(price)  // Write the price
        dest.writeDouble(rating)  // Write the rating
        dest.writeInt(numberInCart)  // Write the number of items in the cart
    }

    // Companion object to create instances of ItemsModel from a Parcel
    companion object CREATOR : Parcelable.Creator<ItemsModel> {
        // Create a new instance from a Parcel
        override fun createFromParcel(parcel: Parcel): ItemsModel {
            return ItemsModel(parcel)
        }

        // Create a new array of ItemsModel
        override fun newArray(size: Int): Array<ItemsModel?> {
            return arrayOfNulls(size)
        }
    }
}
