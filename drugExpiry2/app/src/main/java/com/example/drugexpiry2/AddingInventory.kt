package com.example.drugexpiry2

import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity

import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.drugexpiry2.databinding.ActivityAddingInventoryBinding


import java.time.LocalDate
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.Firebase
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import android.graphics.ImageDecoder
import android.provider.MediaStore
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.core.content.FileProvider
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Calendar
import kotlin.math.exp




class AddingInvetory : ComponentActivity() {
    lateinit var bindingsell: ActivityAddingInventoryBinding
    lateinit var imageuri: Bitmap
    private lateinit var resultTextView: TextView
     lateinit var userid:String
    var answer=""
    private  val pickmedia=registerForActivityResult(
         ActivityResultContracts.GetContent()) { uri: Uri? ->
         uri?.let {
             imageuri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                 val source = ImageDecoder.createSource(this.contentResolver, it)
                 ImageDecoder.decodeBitmap(source)
             } else {
                 MediaStore.Images.Media.getBitmap(this.contentResolver, it)
             }
         }
     }
    // Define this at the class level
    private var latestImageUri: Uri? = null

    private val takePictureLauncher = registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success) {
            latestImageUri?.let { uri ->
                // Convert the Uri to a Bitmap
                val bitmap = if (Build.VERSION.SDK_INT < 28) {
                    MediaStore.Images.Media.getBitmap(this.contentResolver, uri)
                } else {
                    val source = ImageDecoder.createSource(this.contentResolver, uri)
                    ImageDecoder.decodeBitmap(source)
                }

                // Assign it to your variable
                imageuri = bitmap
                Toast.makeText(this, "Photo Captured & Converted!", Toast.LENGTH_SHORT).show()
            }
        }
    }
    private fun createImageUri(): Uri? {
        val imageFile = File(filesDir, "camera_photo_${System.currentTimeMillis()}.jpg")
        return FileProvider.getUriForFile(
            this,
            "${applicationContext.packageName}.fileprovider",
            imageFile
        )
    }
    private fun callGeminiAI(bitmap: Bitmap) {
        val generativeModel = GenerativeModel(
            modelName = "gemini-2.5-flash",
            apiKey = "AIzaSyDF4SlNPJddqvQO8dqRytkMnHQPwEV1Oh0" // Apni asli key yahan dalein
        )

        val prompt = "Extract Medicine Name,Expiry Date and Batch Number from this medicine image. Just give me the values in format name expirydate  " +
                "batch number just 3 words of string  date should be in format dd/mm/yyyy .If any detail is not present then return NA in the place of that deatil "

        // Background thread mein AI call karna (Coroutines)
        lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    generativeModel.generateContent(
                        content {
                            image(bitmap)
                            text(prompt)
                        }
                    )
                }


               resultTextView.text=""
                answer=response.text.toString()
                var ans=answer.split(" ")

                if(ans.isNotEmpty() && ans.size>=3) {
                    bindingsell.medicineName.setText(ans[0])
                    bindingsell.expiry.setText(ans[1])
                    bindingsell.batch.setText(ans[2])

                }
            } catch (e: Exception) {
                resultTextView.text = "Error: ${e.localizedMessage}"
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val spinner: Spinner = findViewById(R.id.spinner)
        val items = listOf("Apple", "Banana", "Cherry")

// Create an adapter
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, items)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

// Apply to spinner
        spinner.adapter = adapter

// Handle selection
        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val selectedItem = items[position]
                // Do something with selectedItem
            }

            override fun onNothingSelected(parent: AdapterView<*>?) { }
        }
        userid= intent.getStringExtra("uid").toString()
        bindingsell= ActivityAddingInventoryBinding.inflate(layoutInflater)
        setContentView(bindingsell.root)
        bindingsell.get.setOnClickListener {
            val uri = createImageUri()
            if (uri != null) {
                latestImageUri = uri
                takePictureLauncher.launch(uri)
            }
        }
        resultTextView=findViewById<TextView>(R.id.result)
        // Upload/Process Button
        bindingsell.upload.setOnClickListener {
            if (imageuri != null) {
                resultTextView.text = "AI process kar raha hai..."
                callGeminiAI(imageuri!!)
            } else {
                Toast.makeText(this, "Pehle photo select karein", Toast.LENGTH_SHORT).show()
            }

        }


        var db= Firebase.firestore
        bindingsell.save.setOnClickListener {

            val name=bindingsell.medicineName.text.toString().trim().lowercase()
            val quality=bindingsell.quantity.text.toString().trim().toInt()
            val batch=bindingsell.batch.text.toString().trim()
            val expiry=bindingsell.expiry.text.toString().trim()
            val data= MediData(name,batch,quality,expiry)
            addData(data,db)
            bindingsell.medicineName.text?.clear()
            bindingsell.quantity.text?.clear()
            bindingsell.batch.text?.clear()
            bindingsell.expiry.text?.clear()


        }



    }




    private fun addData(data: MediData, db: FirebaseFirestore) {
        // 1. Define the references directly. No need for initial GET calls.
        val userDoc=db.collection("User").document(userid)
        val medicineDocRef = userDoc.collection("Medicine").document(data.medicineName)
        val batchesCollectionRef = medicineDocRef.collection("Batches")

        // --- TRANSACTION START ---
        // Perform both operations within a runTransaction block for safety if possible,
        // but for simple checks/updates like this, a standard chain is also fine.

        // 2. Guarantee the parent document exists (Efficiently writes ONLY the parent document).
        // SetOptions.merge() only writes the 'name' field and won't overwrite other fields if the document exists.
        medicineDocRef.set(mapOf("name" to data.medicineName), SetOptions.merge())
            .addOnSuccessListener {
                // 3. Check for the specific batch document's existence.
                batchesCollectionRef.document(data.batchnumber).get()
                    .addOnSuccessListener { batchSnapshot ->
                        if (batchSnapshot.exists()) {
                            // Batch exists: Increment the quantity.
                            batchesCollectionRef.document(data.batchnumber)
                                .update("quantity", FieldValue.increment(data.quantity.toLong()))
                                .addOnSuccessListener {
                                    Toast.makeText(this, "Quantity updated successfully for ${data.medicineName}", Toast.LENGTH_SHORT).show()
                                }
                        } else {
                            // New batch: Set the full batch data.
                            batchesCollectionRef.document(data.batchnumber).set(data)
                                .addOnSuccessListener {
                                    Toast.makeText(this, "New batch added successfully for ${data.medicineName}", Toast.LENGTH_SHORT).show()
                                }
                        }
                    }
                    .addOnFailureListener { e ->
                        Toast.makeText(this, "Error checking batch: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error adding medicine document: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }







}