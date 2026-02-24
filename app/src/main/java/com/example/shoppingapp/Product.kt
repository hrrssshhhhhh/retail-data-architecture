package com.example.shoppingapp

import android.os.Parcel
import android.os.Parcelable

data class Product(
    val name: String,
    val price: Int,
    val imageRes: Int,
    var isFavorite: Boolean = false,
    var inCart: Boolean = false,
    val description: String = "",
    val discountPercent: Int = 0,       // ✅ renamed to match usage
    val originalPrice: Int = price      // ✅ optional MRP (defaults to current price)
) : Parcelable {
    constructor(parcel: Parcel) : this(
        parcel.readString() ?: "",
        parcel.readInt(),
        parcel.readInt(),
        parcel.readByte() != 0.toByte(),
        parcel.readByte() != 0.toByte(),
        parcel.readString() ?: "",
        parcel.readInt(),
        parcel.readInt()
    )

    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeString(name)
        parcel.writeInt(price)
        parcel.writeInt(imageRes)
        parcel.writeByte(if (isFavorite) 1 else 0)
        parcel.writeByte(if (inCart) 1 else 0)
        parcel.writeString(description)
        parcel.writeInt(discountPercent)
        parcel.writeInt(originalPrice)
    }

    override fun describeContents(): Int = 0

    companion object CREATOR : Parcelable.Creator<Product> {
        override fun createFromParcel(parcel: Parcel): Product = Product(parcel)
        override fun newArray(size: Int): Array<Product?> = arrayOfNulls(size)
    }
}

