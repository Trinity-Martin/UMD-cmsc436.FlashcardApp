package com.example.flashcardproj

import android.content.Context
import android.media.SoundPool
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.FirebaseDatabase


class CreateActivity : AppCompatActivity()
{
    override fun onCreate(savedInstanceState : Bundle?)
    {

        super.onCreate(savedInstanceState)
        setContentView(R.layout.create)


        val prefs = getSharedPreferences("flashcard_prefs", Context.MODE_PRIVATE)
        val newStatCount = prefs.getInt("cards_created", 0) + 1 //if flashcard is saved


        val question = findViewById<EditText>(R.id.editTextQuestion)
        val answer = findViewById<EditText>(R.id.editTextAnswer)
        val save = findViewById<Button>(R.id.buttonSaveFlashcard)
        val back = findViewById<Button>(R.id.backButton)


        save.setOnClickListener {
            val newStatCount = prefs.getInt("cards_created", 0) + 1
            prefs.edit().putInt("cards_created", newStatCount).apply()

            val flashcard = Flashcard(question.text.toString(), answer.text.toString())
            Log.d("CreateActivity", "Flashcard question : " + flashcard.getQuestion() + "/// answer : " + flashcard.getAnswer())

            //update database here
            val database = FirebaseDatabase.getInstance("https://flashcardproj-36e21-default-rtdb.firebaseio.com/")
            val flashcardRef = database.getReference("flashcards")
            flashcardRef.child(flashcard.getQuestion()).setValue(flashcard.getAnswer())
                .addOnSuccessListener {
                    Log.d("CreateActivity", "Flashcard saved to Firebase!")
                    Toast.makeText(this, "Saved!", Toast.LENGTH_SHORT).show()
                }
                .addOnFailureListener {
                    Log.e("CreateActivity", "Failed to save flashcard", it)
                    Toast.makeText(this, "Failed to save card.", Toast.LENGTH_SHORT).show()
                }

            finish()
        }

        back.setOnClickListener {
            finish()
        }


    }


}