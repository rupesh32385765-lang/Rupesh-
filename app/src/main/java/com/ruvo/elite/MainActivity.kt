package com.ruvo.elite.next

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
import org.json.JSONArray

class MainActivity : Activity() {

    private val scope = CoroutineScope(Dispatchers.Main)
    private lateinit var model: com.google.firebase.ai.GenerativeModel
    private lateinit var chat: LinearLayout
    private lateinit var input: EditText
    private lateinit var send: Button

    private val conversation = mutableListOf<String>()
    private val memories = mutableListOf<String>()

    private val prefs by lazy {
        getSharedPreferences("ruvo_memory", MODE_PRIVATE)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        loadMemory()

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
            hint = "Talk to RUVO..."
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

        if (conversation.isEmpty()) {
            addMessage("RUVO", "Hello Sir! I am ready.")
        } else {
            conversation.forEach { line ->
                val split = line.indexOf(": ")
                if (split > 0) {
                    addMessage(
                        line.substring(0, split),
                        line.substring(split + 2)
                    )
                }
            }
        }

        addMessage("RUVO", "Long-term memory is ready, Sir.")
    }

    private fun loadMemory() {
        try {
            val chats = JSONArray(
                prefs.getString("conversation", "[]")
            )
            for (i in 0 until chats.length()) {
                conversation.add(chats.getString(i))
            }

            val saved = JSONArray(
                prefs.getString("memories", "[]")
            )
            for (i in 0 until saved.length()) {
                memories.add(saved.getString(i))
            }
        } catch (e: Exception) {
            conversation.clear()
            memories.clear()
        }
    }

    private fun saveMemory() {
        val chats = JSONArray()
        conversation.takeLast(200).forEach {
            chats.put(it)
        }

        val saved = JSONArray()
        memories.forEach {
            saved.put(it)
        }

        prefs.edit()
            .putString("conversation", chats.toString())
            .putString("memories", saved.toString())
            .apply()
    }

    private fun askRuvo() {
        val prompt = input.text.toString().trim()
        if (prompt.isEmpty()) return

        input.text.clear()
        addMessage("YOU", prompt)
        send.isEnabled = false

        conversation.add("Sir: $prompt")

        val lower = prompt.lowercase()

        if (
            lower.startsWith("remember that") ||
            lower.startsWith("remember ") ||
            lower.startsWith("याद रखना") ||
            lower.startsWith("याद रखो")
        ) {
            val fact = prompt
                .replace(Regex("(?i)^remember that\\s*"), "")
                .replace(Regex("(?i)^remember\\s*"), "")
                .replace("याद रखना", "")
                .replace("याद रखो", "")
                .trim()

            if (fact.isNotEmpty()) {
                memories.add(fact)
                saveMemory()
                reply("Of course, Sir. I have saved this in my long-term memory.")
            } else {
                reply("What should I remember, Sir?")
            }
            send.isEnabled = true
            return
        }

        if (
            lower == "forget my memory" ||
            lower == "clear my memory" ||
            lower == "मेरी मेमोरी भूल जाओ"
        ) {
            memories.clear()
            saveMemory()
            reply("Sir, your saved long-term memories have been cleared.")
            send.isEnabled = true
            return
        }

        if (
            lower == "what do you remember" ||
            lower == "show my memory" ||
            lower == "तुम्हें क्या याद है"
        ) {
            val answer = if (memories.isEmpty()) {
                "Sir, I have no saved long-term memories yet."
            } else {
                "Sir, here is what I remember:\n" +
                    memories.joinToString("\n") { "• $it" }
            }
            reply(answer)
            send.isEnabled = true
            return
        }

        scope.launch {
            try {
                val fullPrompt = """
                    You are RUVO ELITE, a capable personal AI assistant.

                    Always address the user respectfully as Sir.
                    Never use the user's personal name.
                    Speak naturally in Hindi or English.
                    Match the user's language.
                    Be helpful, intelligent and concise.
                    Understand the full context before answering.
                    Never invent facts. Admit uncertainty.

                    LONG-TERM MEMORY:
                    ${memories.joinToString("\n")}

                    RECENT CONVERSATION:
                    ${conversation.takeLast(20).joinToString("\n")}

                    Answer the latest message naturally.
                """.trimIndent()

                val response = withContext(Dispatchers.IO) {
                    model.generateContent(fullPrompt)
                }

                val answer = response.text
                    ?: "Sorry Sir, no response received."

                reply(answer)

            } catch (e: Exception) {
                reply("Sorry Sir, connection failed: ${e.message}")
            } finally {
                send.isEnabled = true
            }
        }
    }

    private fun reply(message: String) {
        conversation.add("RUVO: $message")
        saveMemory()
        addMessage("RUVO", message)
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
        saveMemory()
        scope.cancel()
        super.onDestroy()
    }
}
