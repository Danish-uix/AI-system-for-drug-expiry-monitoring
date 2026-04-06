package com.example.drugexpiry2

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class MyAdapter(var context: Context, val user: ArrayList<MediData>):
    RecyclerView.Adapter<MyAdapter.MyViewHolder>() {


    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): MyAdapter.MyViewHolder {
       val layoutInflater= LayoutInflater.from(context).inflate(R.layout.viewid,parent,false)
        return MyViewHolder(layoutInflater)
    }

    override fun onBindViewHolder(holder: MyAdapter.MyViewHolder, position: Int) {
        holder.name.text=user[position].medicineName
        holder.quantity.text=user[position].quantity.toString()
        holder.expiredate.text=user[position].expiryDate
        holder.batchnumber.text=user[position].batchnumber
    }

    override fun getItemCount(): Int {
        return user.size
    }
    class MyViewHolder(item:View): RecyclerView.ViewHolder(item){
        val name=item.findViewById<TextView>(R.id.name)
        val quantity=item.findViewById<TextView>(R.id.quantity)
        val expiredate=item.findViewById<TextView>(R.id.expiredate)
        val batchnumber=item.findViewById<TextView>(R.id.batchnumber)


    }
}