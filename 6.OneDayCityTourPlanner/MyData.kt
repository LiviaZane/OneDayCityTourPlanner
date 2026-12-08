package com.example.onedaycitytourplanner

import android.os.Parcel
import android.os.Parcelable

data class MyData(
    var id: Int,
    var city: String,
    var attraction: String,
    var attraction_type: String,
    var attraction_reviews_no: Int,
    var reviews_no: Int,
    var reviews_score: Double,
    var latitude: Double,
    var longitude: Double,
    var isChecked: Boolean = false
) : Parcelable {
    constructor(parcel: Parcel) : this(
        parcel.readInt(),
        parcel.readString()!!,
        parcel.readString()!!,
        parcel.readString()!!,
        parcel.readInt(),
        parcel.readInt(),
        parcel.readDouble(),
        parcel.readDouble(),
        parcel.readDouble()
    )


    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeInt(id)
        parcel.writeString(city)
        parcel.writeString(attraction)
        parcel.writeString(attraction_type)
        parcel.writeInt(attraction_reviews_no)
        parcel.writeInt(reviews_no)
        parcel.writeDouble(reviews_score)
        parcel.writeDouble(latitude)
        parcel.writeDouble(longitude)
    }

    override fun describeContents(): Int {
        return 0
    }

    companion object CREATOR : Parcelable.Creator<MyData> {
        override fun createFromParcel(parcel: Parcel): MyData {
            return MyData(parcel)
        }

        override fun newArray(size: Int): Array<MyData?> {
            return arrayOfNulls(size)
        }
    }
}
