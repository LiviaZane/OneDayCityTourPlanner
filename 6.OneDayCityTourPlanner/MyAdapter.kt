package com.example.onedaycitytourplanner

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.onedaycitytourplanner.ThirdActivity.Companion.list

class MyAdapter : RecyclerView.Adapter<MyAdapter.MyViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val layout = LayoutInflater.from(parent.context).inflate(R.layout.item_list,
            parent, false)
        val holder = MyViewHolder(layout)
        holder.row.setOnClickListener {
            // Do something on click
        }

        return holder
    }


    inner class MyViewHolder(val row: View) : RecyclerView.ViewHolder(row) {
        val textView = row.findViewById<TextView>(R.id.attractionName)!!
        val textView1 = row.findViewById<TextView>(R.id.attractionType)!!
        val textView3 = row.findViewById<TextView>(R.id.reviews_no)!!
        val textView4 = row.findViewById<TextView>(R.id.reviews_score)!!
        val checkBox = row.findViewById<CheckBox>(R.id.checkbox)!!

        init{
            checkBox.setOnClickListener{
                if(!list[adapterPosition].isChecked){
                    checkBox.isChecked = true
                    list[adapterPosition].isChecked = true
                } else {
                    checkBox.isChecked = false
                    list[adapterPosition].isChecked = false
                }
            }
        }
    }



    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        //holder.checkBox.isChecked = checkBoxStateArray.get(position, false)
        holder.checkBox.isChecked = list[position].isChecked
        holder.textView.text = list[position].attraction
        holder.textView1.text = list[position].attraction_type
        holder.textView3.text = list[position].attraction_reviews_no.toString()
        holder.textView4.text = (list[position].reviews_score*100).toInt().toString()

        // Updating the background color according
        // to the odd/even positions in list.
        if (position % 2 == 0) {
            holder.row.setBackgroundColor(
                ContextCompat.getColor(
                    holder.row.context,
                    R.color.white
                )
            )
        } else {
            holder.row.setBackgroundColor(ContextCompat.getColor(holder.row.context, R.color.lite_gray))
        }
    }


    override fun getItemCount(): Int = list.size

}