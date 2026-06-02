package com.example.flashcardproj

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.media.SoundPool
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity

/*
* PARTICIPATION PERCENTAGE :
* LUCAS GUTIERREZ - 25%
* TRINITY MARTIN - 25%
* ANTHONY ROSARIO - 25%
* MEBA TADESSE - 25%
* */

class HomeActivity : AppCompatActivity()
{
    override fun onCreate(savedInstanceState: Bundle?)
    {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.home_page)

        val pool = SoundPool.Builder().setMaxStreams(1).build()
        val introSoundId = pool.load(this, R.raw.intro, 1)

        pool.setOnLoadCompleteListener { soundPool, sampleId, status ->
            if (status == 0 && sampleId == introSoundId) {
                pool.play(introSoundId, 1f, 1f, 1, 0, 1f)
            }
        }


        val prefs = getSharedPreferences("flashcard_prefs", Context.MODE_PRIVATE)

        val cardStats = findViewById<TextView>(R.id.StatsCards)
        val cardCounts = prefs.getInt("cards_created", 0)
        cardStats.text = "Cards created : $cardCounts"

        val statsSessions = findViewById<TextView>(R.id.StatsSessions)
        val sessionCount = prefs.getInt("sessions_created", 0)
        statsSessions.text = "Sessions Created : $sessionCount"






        val createButton : Button = findViewById<Button>(R.id.createButton)
        val learnButton : Button = findViewById<Button>(R.id.learnButton)

        val createIntent = Intent(this, CreateActivity::class.java)
        val learnIntent = Intent(this, LearnActivity::class.java)

        learnIntent.putExtra("EXTRA_CARDS_CREATED", cardCounts)


        createButton.setOnClickListener{
            startActivity(createIntent)
        }

        learnButton.setOnClickListener{
            val prefs = getSharedPreferences("flashcard_prefs", Context.MODE_PRIVATE)
            val latestCount = prefs.getInt("cards_created", 0)

            val intent = Intent(this, LearnActivity::class.java).apply {
                putExtra("EXTRA_CARDS_CREATED", latestCount)
            }
            //Log.d("HomeActivity", "Putting EXTRA_CARDS_CREATED = $latestCount")
            startActivity(intent)
        }

    }

    override fun onResume()
    {
        super.onResume()

        val prefs = getSharedPreferences("flashcard_prefs", Context.MODE_PRIVATE)

        val stats = findViewById<TextView>(R.id.StatsCards)
        val counts = prefs.getInt("cards_created", 0)



        stats.text = "Cards created : $counts"

        val statsSessions = findViewById<TextView>(R.id.StatsSessions)
        val sessionCount = prefs.getInt("sessions_created", 0)

        statsSessions.text = "Sessions Created : $sessionCount"
    }




}