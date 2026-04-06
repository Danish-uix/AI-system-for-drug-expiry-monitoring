package com.example.drugexpiry2



import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.drugexpiry2.databinding.ActivitySellingBinding

import com.google.firebase.Firebase
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.firestore

class Selling_Activity : AppCompatActivity() {
    lateinit var binding: ActivitySellingBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        var userid=intent.getStringExtra("uid")
        binding= ActivitySellingBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.sell.setOnClickListener {
            var name=binding.medicineName.text.toString().trim()
            var batch=binding.batch.text.toString().trim()
            var quantity=binding.quantity.text.toString().trim()
            var db= Firebase.firestore

            //for update the database
            db.collection("User").document(userid.toString()).collection("Medicine").document(name).collection("Batches").document(batch)
                .update("quantity", FieldValue.increment(-quantity.toLong())).addOnFailureListener {
                    Toast.makeText(this,"Somtehing Went wrong", Toast.LENGTH_SHORT)
                }.addOnSuccessListener {
                    if(quantity.toLong()==0L){
                        db.collection("Medicine").document(name).collection("Batches").document(batch).delete()
                    }
                    Toast.makeText(this,"Sold Successfully", Toast.LENGTH_SHORT)
                }

            //for texting clear
            binding.medicineName.text?.clear()
            binding.batch.text?.clear()
            binding.quantity.text?.clear()

        }

    }
}