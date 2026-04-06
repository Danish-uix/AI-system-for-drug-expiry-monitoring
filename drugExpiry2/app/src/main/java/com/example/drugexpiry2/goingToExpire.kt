package com.example.drugexpiry2

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.LinearLayout
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import com.google.firebase.firestore.toObject
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.exp

class goingToExpire : AppCompatActivity() {
    lateinit var userid:String
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        lifecycleScope.launch {
            setContentView(R.layout.activity_going_to_expire)
            userid=intent.getStringExtra("uid").toString()
            var loadingLayout = findViewById<LinearLayout>(R.id.loadingLayout)
            var recyclerView = findViewById<RecyclerView>(R.id.recycler)
            recyclerView.visibility=View.GONE
            loadingLayout.visibility = View.VISIBLE
            recyclerView.layoutManager = LinearLayoutManager(this@goingToExpire)
            recyclerView.adapter = expiredAdapter(getdata(), this@goingToExpire)
            loadingLayout.visibility = View.GONE
            recyclerView.visibility = View.VISIBLE

        }


    }
    private suspend fun getdata():ArrayList<MediData>{
        var db= Firebase.firestore
        val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        var list =ArrayList<MediData>()
        val ref=db.collection("User").document(userid).collection("Medicine").get().await()
        for(doc in ref.documents)
        {
            val medref=db.collection("User").document(userid).collection("Medicine").document(doc.id).collection("Batches").get().await()
            for(med in medref.documents){
                val current=med.toObject<MediData>()
                if(current!=null){

                    val expiry=formatter.parse(current.expiryDate)
                    val time= expiry.time- System.currentTimeMillis()
                    val days=time/(1000*60*60*24)
                    if(days<15 && days>0){
                        current.status="Red"
                        list.add(current)
                    }
                    else if(days<30  && days>0){
                        current.status="Yellow"
                        list.add(current)
                    }
                    else if(days<45 && days>0){
                        current.status="Green"
                        list.add(current)
                    }
                    Log.d("TAG", "getdata: $days")

                }
            }

        }
        return list
    }
} 