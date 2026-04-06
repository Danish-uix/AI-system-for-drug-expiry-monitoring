package com.example.drugexpiry2

import android.os.Bundle
import android.widget.Toast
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
import java.util.Date
import java.util.Locale

class Expired : AppCompatActivity() {
    lateinit var userid:String
    lateinit var list:ArrayList<MediData>
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_expired)
        userid=intent.getStringExtra("uid").toString()
        lifecycleScope.launch {
            try {
                // 1. ASYNCHRONOUSLY fetch the data. 'await()' makes this line blocking
                //    *only* within the coroutine block.
                val dataList = getData()

                // 2. THIS CODE ONLY RUNS *AFTER* getData() IS FINISHED AND dataList IS POPULATED.
                val recyclerView = findViewById<RecyclerView>(R.id.recyclerview)

                // 3. Create and set the adapter with the loaded data

                recyclerView.layoutManager= LinearLayoutManager(this@Expired)
                recyclerView.adapter = MyAdapter(this@Expired, dataList)



            } catch (e: Exception) {
                // 4. Handle any exceptions during data loading (e.g., network error, Firestore error)
                Toast.makeText(
                    this@Expired,
                    "Error loading data: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
                e.printStackTrace()
            }

        }
    }
    private suspend fun getData(): ArrayList<MediData>{
        val db= Firebase.firestore
        val list=ArrayList<MediData>()
        val sdf= SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        val today=sdf.format(Date())
        val todayy=sdf.parse(today)
        val ref=db.collection("User").document(userid).collection("Medicine").get().await()
        for(doc in ref.documents)
        {
            val medref=db.collection("User").document(userid).collection("Medicine").document(doc.id).collection("Batches").get().await()
            for(med in medref.documents){
                val current=med.toObject<MediData>()
                if(current!=null){

                    val expiry=sdf.parse(current.expiryDate)
                    if(todayy.after(expiry)) {
                        list.add(current)
                    }
                }
            }

        }
        return list
    }
}