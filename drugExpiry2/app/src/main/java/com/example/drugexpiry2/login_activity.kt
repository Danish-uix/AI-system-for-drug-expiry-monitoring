package com.example.drugexpiry2

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth

class login_activity : AppCompatActivity() {
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_login)
        auth = FirebaseAuth.getInstance()
        var email=findViewById<TextInputEditText>(R.id.id)
        var pass=findViewById<TextInputEditText>(R.id.password)
        var btn=findViewById<Button>(R.id.button)
        btn.setOnClickListener {
            var emaill=email.text.toString().trim()
            var passs=pass.text.toString().trim()
            loginUser(emaill,passs)
        }
        var signin=findViewById<TextView>(R.id.textView4)
        signin.setOnClickListener {
            val intent= Intent(this, sign_up_activity::class.java)
            startActivity(intent)
        }


    }
    private fun loginUser(email: String, pass: String) {
        auth.signInWithEmailAndPassword(email, pass)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    val user = auth.currentUser
                    val userid=user?.uid
                    if(userid!=null){
                        val intent= Intent(this, MainActivity::class.java)
                        intent.putExtra("uid",userid)
                        startActivity(intent)
                        finish()
                    }
                } else {
                    Toast.makeText(this, "Login failed: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                }
            }
    }
}