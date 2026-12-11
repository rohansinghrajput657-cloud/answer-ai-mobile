package com.rohan.answerai

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import kotlin.concurrent.thread

/**
 * Ye activity 2 jagah se khulti hai:
 * 1) Select text -> "Answer" menu (ACTION_PROCESS_TEXT)
 * 2) Floating bubble pe tap (EXTRA_QUESTION ke saath)
 *
 * Dialog theme me khulti hai, isliye poori app khole bina popup jaisi lagti hai.
 */
class AnswerActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_answer)

        val questionView = findViewById<TextView>(R.id.tvQuestion)
        val answerView = findViewById<TextView>(R.id.tvAnswer)
        val progress = findViewById<ProgressBar>(R.id.progress)
        val copyBtn = findViewById<Button>(R.id.btnCopy)
        val closeBtn = findViewById<Button>(R.id.btnClose)

        // PROCESS_TEXT se aaya question, ya bubble se bheja gaya question
        val question = intent.getCharSequenceExtra(Intent.EXTRA_PROCESS_TEXT)?.toString()
            ?: intent.getStringExtra("EXTRA_QUESTION")
            ?: ""

        if (question.isBlank()) {
            answerView.text = "Koi question nahi mila. Question select karke dobara try karo."
            progress.visibility = View.GONE
            return
        }
        questionView.text = question

        val prefs = getSharedPreferences("answer_ai", Context.MODE_PRIVATE)
        val apiKey = prefs.getString("gemini_key", "") ?: ""

        if (apiKey.isBlank()) {
            progress.visibility = View.GONE
            answerView.text = "Pehle Answer AI app me Gemini API key daalo.\n" +
                "Free key: aistudio.google.com/apikey"
            return
        }

        copyBtn.isEnabled = false
        thread {
            val result = GeminiClient.ask(apiKey, question)
            runOnUiThread {
                progress.visibility = View.GONE
                result.onSuccess {
                    answerView.text = it
                    copyBtn.isEnabled = true
                    copyBtn.setOnClickListener {
                        val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        cm.setPrimaryClip(ClipData.newPlainText("Answer", it))
                        Toast.makeText(this, "Answer copy ho gaya", Toast.LENGTH_SHORT).show()
                    }
                }.onFailure {
                    answerView.text = "Answer nahi aaya: ${it.message}\n\n" +
                        "Check karo: internet ON hai? API key sahi hai? " +
                        "Agar 'API key not valid' likha hai to nayi key banao."
                }
            }
        }
        closeBtn.setOnClickListener { finish() }
    }
}
