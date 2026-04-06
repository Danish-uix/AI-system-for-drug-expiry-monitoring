package com.example.drugexpiry2

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

import java.util.ArrayList

class expiredAdapter(var data: ArrayList<MediData>,var context: Context): RecyclerView.Adapter<expiredAdapter.MyViewHolder>() {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): expiredAdapter.MyViewHolder {
        val layoutInflater= LayoutInflater.from(context).inflate(R.layout.view2,parent,false)
        return MyViewHolder(layoutInflater)
    }

    override fun onBindViewHolder(holder: expiredAdapter.MyViewHolder, position: Int) {
        holder.name.text=data[position].medicineName
        holder.expirydate.text=data[position].expiryDate
        if(data[position].status=="Red"){
            holder.image.setImageResource(R.drawable.red)

        }
        else if(data[position].status=="Green")
            holder.image.setImageResource(R.drawable.green)
        else if(data[position].status=="Yellow")
            holder.image.setImageResource(R.drawable.yellow)

        holder.batchnumber.text=data[position].batchnumber
    }

    override fun getItemCount(): Int {
        return data.size

    }
    class MyViewHolder(item: View): RecyclerView.ViewHolder(item){
           val name=item.findViewById<TextView>(R.id.name)
         val expirydate=item.findViewById<TextView>(R.id.date)
        val batchnumber=item.findViewById<TextView>(R.id.batchnumber)
        val image=item.findViewById<ImageView>(R.id.image)


    }

}