package com.example.drugexpiry2

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth

class sign_up_activity : AppCompatActivity() {
    private lateinit var auth: FirebaseAuth
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_sign_up)
        auth= FirebaseAuth.getInstance()
        var pass=findViewById<TextInputEditText>(R.id.password)
        var email=findViewById<TextInputEditText>(R.id.emailid)
        var butn=findViewById<Button>(R.id.signupbutton)
        butn.setOnClickListener {
            var emaill=email.text.toString().trim()
            var passs=pass.text.toString().trim()
            signUpUser(emaill,passs)
        }

    }
    fun signUpUser(email: String, pass: String) {


        auth.createUserWithEmailAndPassword(email, pass)
            .addOnCompleteListener(this) { task ->

                if (task.isSuccessful) {
                    // User is created! Now we have a UID
                    val user = auth.currentUser
                  val userid=user?.uid

                    if(userid!=null){
                        val intent= Intent(this, MainActivity::class.java)
                        intent.putExtra("uid",userid)
                        startActivity(intent)

                        finish()
                    }

                } else {
                    Toast.makeText(this, "Sign up failed: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                }
            }
    }
}