package com.example.flashcardproj

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager


class LearnActivity : AppCompatActivity(), SensorEventListener

{
    private lateinit var sensorManager: SensorManager
    private var accelCurrent = 0f
    private var accelLast = 0f
    private var shakeThreshold = 12f
    private lateinit var progressBar: ProgressBar
    private var cardList = mutableListOf<Flashcard>()
    private var cardIndex = 0
    private var question : String = ""
    private var answer: String = ""
    var showingQuestion = true

    override fun onCreate(savedInstanceState : Bundle?)
    {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.learn)


        val cardsCreated = intent.getIntExtra("EXTRA_CARDS_CREATED", 0)
        findViewById<TextView>(R.id.someTextView).text = "Cards created so far: $cardsCreated"

        // 1) find the progress bar
        progressBar = findViewById(R.id.progressBar)



        // 2) after you load cards for a quiz, set the max
        //loadCardsForQuiz(1)  // or whatever your startup quiz is
        loadCardsFromDatabase()

        //NEEDS TO BE IMPLEMENTED
        //val flipButton = findViewById<Button>(R.id.buttonFlip)
        val database = FirebaseDatabase.getInstance("https://flashcardproj-36e21-default-rtdb.firebaseio.com/")
        val flashcardRef = database.getReference("flashcards")


        val backButton = findViewById<Button>(R.id.learnBackButton)


        val shareButton = findViewById<ImageButton>(R.id.shareButton)

        shareButton.setOnClickListener {
            sendEmail(question, answer)
        }

        bannerAd()

        val prefs = getSharedPreferences("flashcard_prefs", Context.MODE_PRIVATE)
        val newStatCount = prefs.getInt("sessions_created", 0) + 1


        //shareButton.setOnClickListener()


        backButton.setOnClickListener {
            val newStatCount = prefs.getInt("sessions_created", 0) + 1
            prefs.edit().putInt("sessions_created", newStatCount).apply()

            finish()
        }
        //shake feature
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)?.also {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
            accelCurrent = SensorManager.GRAVITY_EARTH
            accelLast = SensorManager.GRAVITY_EARTH
        }


        // Flip button
        val flipButton = findViewById<Button>(R.id.buttonFlip)
        flipButton.setOnClickListener {
            flipCard()
        }
        // Previous Button
        val previousButton = findViewById<Button>(R.id.buttonPrev)
        previousButton.setOnClickListener {
            onPreviousTapped()
        }

        // Next button
        val nextButton = findViewById<Button>(R.id.buttonNext)
        nextButton.setOnClickListener {
            onNextTapped()
        }
    }
    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    override fun onResume() {
        super.onResume()
        sensorManager.registerListener(
            this,
            sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER),
            SensorManager.SENSOR_DELAY_UI
        )

        val cardsCreated = intent.getIntExtra("EXTRA_CARDS_CREATED", 0)
        findViewById<TextView>(R.id.someTextView).text = "Cards created so far: $cardsCreated"
    }
//shake funtionality
override fun onSensorChanged(event: SensorEvent)
{
    val x = event.values[0]
    val y = event.values[1]
    val z = event.values[2]

    accelLast = accelCurrent
    accelCurrent = Math.sqrt((x * x + y * y + z * z).toDouble()).toFloat()
    val delta = accelCurrent - accelLast

    if (delta > shakeThreshold)
    {
        Log.d("Shake", "Shake detected! Flipping card.")
        flipCard()
    }
}

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int)
    {
        // not needed
    }

    // SHOWS CURRENT CARD
    private fun showCurrentCard()
    {
        if (cardList.isEmpty())
        {
            findViewById<TextView>(R.id.textFlashcard).text = "No cards!"
            progressBar.progress = 0
            return
        }
        // show question
        findViewById<TextView>(R.id.textFlashcard).text = cardList[cardIndex].getQuestion()
        // update progress: index is zero-based, so +1
        progressBar.progress = cardIndex + 1

        question = cardList[cardIndex].getQuestion()
        answer = cardList[cardIndex].getAnswer()

    }

    // celled when “Next” is tapped
    private fun onNextTapped()
    {
        if (cardList.isEmpty()) return
        // only move forward if we haven’t hit the last card yet
        if (cardIndex < cardList.size - 1) {
            cardIndex++
            showingQuestion = true
            showCurrentCard()
        }
        else {
            // let the user know they’re done
            Toast.makeText(this, "You’ve reached the last card!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun onPreviousTapped() {
        if (cardList.isEmpty()) return

        cardIndex = if (cardIndex - 1 < 0) cardList.size - 1 else cardIndex - 1
        showingQuestion = true
        showCurrentCard()
    }

    //TO BE IMPLEMENTED BY TRINITY IN ALLMAN STYLE PLEASE THIS IS VERY IMPORTANT TO ME BE ON THE RIGHT SIDE OF HISTORY
    private fun loadCardsFromDatabase()
    {
        Log.d("LearnActivity", "loadCardsFromDatabase() called")

        val dbRef = FirebaseDatabase.getInstance("https://flashcardproj-36e21-default-rtdb.firebaseio.com/")
            .getReference("flashcards")

        dbRef.addListenerForSingleValueEvent(object : ValueEventListener
        {
            override fun onDataChange(snapshot: DataSnapshot)
            {
                Log.d("LearnActivity", "onDataChange triggered")
                Log.d("LearnActivity", "Snapshot has ${snapshot.childrenCount} children")

                if (!snapshot.exists())
                {
                    findViewById<TextView>(R.id.textFlashcard).text = "No flashcards found"
                    return
                }

                // Clear and repopulate cardList
                cardList.clear()

                for (child in snapshot.children)
                {
                    val question = child.key ?: continue
                    val answer = child.getValue(String::class.java) ?: continue
                    cardList.add(Flashcard(question, answer))
                }

                if (cardList.isNotEmpty())
                {

                    // Tell the ProgressBar how many steps there are
                    progressBar.max = cardList.size
                    cardIndex = 0
                    showingQuestion = true
                    showCurrentCard()
                }
                else
                {
                    findViewById<TextView>(R.id.textFlashcard).text = "No valid flashcards found"
                }
            }

            override fun onCancelled(error: DatabaseError)
            {
                Log.e("LearnActivity", "Firebase error: ${error.message}")
                Toast.makeText(this@LearnActivity, "Failed to load flashcards: ${error.message}", Toast.LENGTH_LONG).show()
            }
        })
    }


// FLIP FUNCTIONALITY
    fun flipCard()
    {
        val flashcardView = findViewById<TextView>(R.id.textFlashcard)

        if (cardList.isEmpty())
        {
            flashcardView.text = "No cards!"
            return
        }

        if (showingQuestion)
        {
            flashcardView.text = cardList[cardIndex].getAnswer()
        }
        else
        {
            flashcardView.text = cardList[cardIndex].getQuestion()
        }

        showingQuestion = !showingQuestion
    }

    //Load card for quiz

    private fun loadCardsForQuiz(quizNumber: Int)
    {
        val dbRef = FirebaseDatabase.getInstance()
            .getReference("quizzes/quiz$quizNumber")
        dbRef.addListenerForSingleValueEvent(object: ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                cardList.clear()
                snapshot.children.mapNotNull { it.getValue(Flashcard::class.java) }
                    .forEach { cardList.add(it) }
                cardIndex = 0

                // set ProgressBar max to number of cards
                progressBar.max = cardList.size

                showCurrentCard()
            }
            override fun onCancelled(err: DatabaseError) { /*…*/ }
        })
    }
// SEND EMAIL BUTTON
    private fun sendEmail(question: String, answer: String)
    {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "message/rfc822" // ensures email-only apps are shown
            putExtra(Intent.EXTRA_EMAIL, arrayOf("exampleEmail@pleaseGiveGoodGrade.com"))
            putExtra(Intent.EXTRA_SUBJECT, "Flashcard")
            putExtra(Intent.EXTRA_TEXT, "Question: $question\nAnswer: $answer")
        }

        startActivity(Intent.createChooser(intent, "Send Email"))

        if (intent.resolveActivity(packageManager) != null)
        {
            startActivity(intent)
        }
        else
        {
            Toast.makeText(this, "No email app found", Toast.LENGTH_SHORT).show()
        }
    }

// AD
    fun bannerAd()
    {
        val adView = AdView(this)
        val adSize = AdSize(AdSize.FULL_WIDTH, AdSize.AUTO_HEIGHT)
        adView.setAdSize(adSize)

        val id : String = "ca-app-pub-3940256099942544/6300978111" //test ID from google
        adView.adUnitId = id

        //AdRequest: tailor ad to user and for loading ad

        val builder = AdRequest.Builder()
        builder.addKeyword("college") //this wont matter since we have a test ad but you never know

        val request : AdRequest = builder.build()

        val adLayout = findViewById<LinearLayout>(R.id.learnAd)
        adLayout.addView(adView)
        adView.loadAd(request)
    }
}
