package com.example.drugexpiry2

import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.ListView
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

class Inventory : AppCompatActivity() {
    lateinit var userid: String
   lateinit var  recyclerView: RecyclerView
    override fun onCreate(savedInstanceState: Bundle?) {
        userid=intent.getStringExtra("uid").toString()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_inventory)
        val recyclerView = findViewById<RecyclerView>(R.id.list)
        var loadingLayout=findViewById<LinearLayout>(R.id.loadingLayout)
        recyclerView.visibility= View.GONE

        loadingLayout.visibility=View.VISIBLE

        lifecycleScope.launch {
            try {
                // 1. ASYNCHRONOUSLY fetch the data. 'await()' makes this line blocking
                //    *only* within the coroutine block.
                val dataList = getData()
                loadingLayout.visibility = View.GONE
                recyclerView.visibility = View.VISIBLE
                // 2. THIS CODE ONLY RUNS *AFTER* getData() IS FINISHED AND dataList IS POPULATED.
                val recyclerView = findViewById<RecyclerView>(R.id.list)

                // 3. Create and set the adapter with the loaded data

                recyclerView.layoutManager= LinearLayoutManager(this@Inventory)
                recyclerView.adapter = MyAdapter(this@Inventory, dataList)

                Toast.makeText(this@Inventory, "Loaded ${dataList.size} items", Toast.LENGTH_SHORT)
                    .show()

            } catch (e: Exception) {
                // 4. Handle any exceptions during data loading (e.g., network error, Firestore error)
                Toast.makeText(
                    this@Inventory,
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
        val ref=db.collection("User").document(userid).collection("Medicine").get().await()
        for(doc in ref.documents)
        {
            val medref=db.collection("User").document(userid).collection("Medicine").document(doc.id).collection("Batches").get().await()
            for(med in medref.documents){
                val current=med.toObject<MediData>()
                if(current!=null){
                    list.add(current)
                }
            }

        }
     return list
    }
}