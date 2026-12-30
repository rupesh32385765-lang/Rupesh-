package com.ruvo.elite

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.*
import com.google.firebase.Firebase
import com.google.firebase.initialize
import com.google.firebase.appcheck.appCheck
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import kotlinx.coroutines.*

class MainActivity : Activity() {

    private val scope = CoroutineScope(Dispatchers.Main)
    private lateinit var model: com.google.firebase.ai.GenerativeModel
    private lateinit var chat: LinearLayout
    private lateinit var input: EditText
    private lateinit var send: Button
    private val conversation = mutableListOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Firebase.initialize(context = this)

        Firebase.appCheck.installAppCheckProviderFactory(
            DebugAppCheckProviderFactory.getInstance()
        )

        model = Firebase.ai(
            backend = GenerativeBackend.googleAI()
        ).generativeModel("gemini-4-hydrogen")

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 25, 18, 15)
            setBackgroundColor(Color.rgb(8, 13, 24))
        }

        val title = TextView(this).apply {
            text = "RUVO ELITE"
            textSize = 28f
            setTextColor(Color.CYAN)
            gravity = Gravity.CENTER
        }

        chat = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        val scroll = ScrollView(this)
        scroll.addView(chat)

        input = EditText(this).apply {
            hint = "Ask RUVO anything..."
            setTextColor(Color.WHITE)
            setHintTextColor(Color.GRAY)
            setSingleLine(true)
        }

        send = Button(this).apply {
            text = "SEND"
            setOnClickListener { askRuvo() }
        }

        root.addView(title)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(input)
        root.addView(send)

        setContentView(root)
        addMessage("RUVO", "Hello! I am ready. Ask me anything.")
    }

    private fun askRuvo() {
        val prompt = input.text.toString().trim()
        if (prompt.isEmpty()) return

        input.text.clear()
        addMessage("YOU", prompt)
        send.isEnabled = false

        scope.launch {
            try {
                conversation.add("Sir: $prompt")

                val fullPrompt = """
                    You are RUVO ELITE, a personal AI assistant.
                    Always address the user respectfully as Sir.
                    Never call the user by their personal name.
                    Understand and reply in Hindi or English,
                    matching the language used by the user.
                    Keep replies natural, helpful and concise.
                    Remember the recent conversation context.
                    Never invent facts. Admit when you are unsure.

                    Recent conversation:
                    ${conversation.takeLast(12).joinToString("\n")}

                    RUVO ELITE:
                """.trimIndent()

                val response = withContext(Dispatchers.IO) {
                    model.generateContent(fullPrompt)
                }

                val answer = response.text ?: "Sorry Sir, no response received."
                conversation.add("RUVO: $answer")
                addMessage("RUVO", answer)
            } catch (e: Exception) {
                addMessage("ERROR", e.message ?: "Connection failed")
            }
            send.isEnabled = true
        }
    }

    private fun addMessage(name: String, message: String) {
        val view = TextView(this).apply {
            text = "$name:\n$message"
            textSize = 16f
            setTextColor(Color.WHITE)
            setPadding(12, 15, 12, 15)
        }
        chat.addView(view)
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }
}
