package com.example.drugexpiry2

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.drugexpiry2.databinding.ActivityMainBinding
import com.example.drugexpiry2.ui.theme.DrugExpiry2Theme
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import com.google.firebase.firestore.toObject
import java.util.Calendar
import java.util.concurrent.TimeUnit

class MainActivity : AppCompatActivity(){
    lateinit var binding: ActivityMainBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        val userid =intent.getStringExtra("uid")
        super.onCreate(savedInstanceState)
        binding= ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.adding.setOnClickListener {
            val  intent= Intent(this, AddingInvetory::class.java)
            intent.putExtra("uid",userid)

            startActivity(intent)
        }
        binding.selling.setOnClickListener {
            val intent=Intent(this, Selling_Activity::class.java)
            intent.putExtra("uid",userid)
            startActivity(intent)
        }
        binding.view.setOnClickListener {
            val intent=Intent(this, Inventory::class.java)
            intent.putExtra("uid",userid)
            startActivity(intent)
        }
        binding.expiredbutton.setOnClickListener {
            var intent=Intent(this,Expired::class.java)
            intent.putExtra("uid",userid)
            startActivity(intent)

        }
        binding.goingExpired.setOnClickListener {
            var intent=Intent(this,goingToExpire::class.java)
            intent.putExtra("uid",userid)
            startActivity(intent)
        }

    }
}

