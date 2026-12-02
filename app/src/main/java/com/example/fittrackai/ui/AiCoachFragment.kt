package com.example.fittrackai.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.fittrackai.BuildConfig
import com.example.fittrackai.data.ChatMessage
import com.example.fittrackai.databinding.FragmentAiCoachBinding
import com.google.ai.client.generativeai.Chat
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AiCoachFragment : Fragment() {
    private var _binding: FragmentAiCoachBinding? = null
    private val binding get() = _binding!!

    private val chatMessages = mutableListOf<ChatMessage>()
    private lateinit var chatAdapter: ChatAdapter

    private var generativeModel: GenerativeModel? = null
    private var chatSession: Chat? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAiCoachBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        if (chatMessages.isEmpty()) {
            chatMessages.add(
                ChatMessage(
                    "Hi Alex! I'm your AI Fitness Coach powered by Gemini. You've hit 6,842 steps today. How can I help you improve your fitness routine?",
                    false
                )
            )
        }

        chatAdapter = ChatAdapter(chatMessages)
        binding.rvChatMessages.layoutManager = LinearLayoutManager(requireContext())
        binding.rvChatMessages.adapter = chatAdapter

        if (chatSession == null) {
            setupGeminiModel()
        }

        binding.btnSend.setOnClickListener {
            val query = binding.etMessageInput.text.toString().trim()
            if (query.isNotEmpty()) {
                sendQueryToGemini(query)
            }
        }

        binding.chipAnalyze.setOnClickListener {
            sendQueryToGemini("Analyze my current physical activity metrics and give me tips.")
        }
        binding.chipGoal.setOnClickListener {
            sendQueryToGemini("How can I reach my daily goal of 10,000 steps today?")
        }
        binding.chipWalk.setOnClickListener {
            sendQueryToGemini("Give me a walking recommendation for today.")
        }
    }

    private fun setupGeminiModel() {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isBlank()) {
            chatMessages.add(
                ChatMessage("⚠️ GEMINI_API_KEY is not configured in local.properties. Please add your API key.", false)
            )
            chatAdapter.notifyItemInserted(chatMessages.size - 1)
            return
        }

        try {
            generativeModel = GenerativeModel(
                modelName = "gemini-3.8-flash",
                apiKey = apiKey
            )
            chatSession = generativeModel?.startChat(
                history = listOf(
                    content(role = "user") { text("You are a professional, encouraging personal fitness coach for the FitTrack AI app. Context: User Alex has 6,842 steps today (goal 10,000), 5.2 km distance, 420 kcal burned, and a 14-day active streak.") },
                    content(role = "model") { text("Understood! I'm your AI Fitness Coach. Alex is doing fantastic with a 14-day streak and 6,842 steps today. I am ready to give expert, motivating training advice.") }
                )
            )
        } catch (e: Exception) {
            chatMessages.add(
                ChatMessage("Error initializing AI model: ${e.localizedMessage ?: "Unknown error"}", false)
            )
            chatAdapter.notifyItemInserted(chatMessages.size - 1)
        }
    }

    private fun cleanMarkdown(text: String): String {
        return text
            .replace(Regex("###+\\s*"), "")
            .replace(Regex("\\*\\*"), "")
            .replace(Regex("\\*"), "")
            .replace(Regex("- "), "• ")
            .trim()
    }

    private fun sendQueryToGemini(prompt: String) {
        if (prompt.isBlank()) return

        chatMessages.add(ChatMessage(prompt, true))
        chatAdapter.notifyItemInserted(chatMessages.size - 1)
        binding.rvChatMessages.scrollToPosition(chatMessages.size - 1)
        binding.etMessageInput.setText("")

        binding.progressBarAi.visibility = View.VISIBLE
        binding.btnSend.isEnabled = false

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val rawResponse = withContext(Dispatchers.IO) {
                    val session = chatSession
                    if (session != null) {
                        var attempt = 0
                        var primaryFailed = false
                        while (attempt < 3) {
                            try {
                                val response = session.sendMessage(prompt)
                                return@withContext response.text ?: "I couldn't generate a response right now. Please try again."
                            } catch (e: Exception) {
                                val msg = e.localizedMessage ?: e.message ?: ""
                                val isUnavailable = msg.contains("503") || msg.contains("UNAVAILABLE") ||
                                        msg.contains("high demand") || msg.contains("MissingFieldException") ||
                                        msg.contains("SerializationException")
                                if (isUnavailable && attempt < 2) {
                                    attempt++
                                    delay(1500L * attempt)
                                } else if (isUnavailable) {
                                    primaryFailed = true
                                    break
                                } else {
                                    throw e
                                }
                            }
                        }

                        // Fallback to backup model "gemini-3.5-flash-lite"
                        if (primaryFailed) {
                            try {
                                val backupModel = GenerativeModel(
                                    modelName = "gemini-3.5-flash-lite",
                                    apiKey = BuildConfig.GEMINI_API_KEY
                                )
                                val backupSession = backupModel.startChat(
                                    history = listOf(
                                        content(role = "user") { text("You are a professional, encouraging personal fitness coach for the FitTrack AI app. Context: User Alex has 6,842 steps today (goal 10,000), 5.2 km distance, 420 kcal burned, and a 14-day active streak.") },
                                        content(role = "model") { text("Understood! I'm your AI Fitness Coach. Alex is doing fantastic with a 14-day streak and 6,842 steps today. I am ready to give expert, motivating training advice.") }
                                    )
                                )
                                val backupResponse = backupSession.sendMessage(prompt)
                                return@withContext backupResponse.text ?: "I couldn't generate a response right now. Please try again."
                            } catch (backupEx: Exception) {
                                throw backupEx
                            }
                        }

                        throw Exception("Max retry attempts reached")
                    } else {
                        "AI Coach is not initialized properly. Please check your GEMINI_API_KEY."
                    }
                }
                val responseText = cleanMarkdown(rawResponse)
                chatMessages.add(ChatMessage(responseText, false))
            } catch (e: Exception) {
                val rawMessage = e.localizedMessage ?: e.message ?: "Please check your connection."
                val friendlyMessage = when {
                    rawMessage.contains("503") || rawMessage.contains("UNAVAILABLE") || rawMessage.contains("high demand") ->
                        "Layanan AI sedang sibuk (503). Silakan coba beberapa saat lagi."
                    rawMessage.contains("MissingFieldException") || rawMessage.contains("SerializationException") ->
                        "Respons server AI sedang sibuk atau tidak stabil. Silakan coba kirim ulang pesanmu."
                    rawMessage.contains("404") || rawMessage.contains("NOT_FOUND") || rawMessage.contains("no longer available") ->
                        "Model AI tidak tersedia (404). Silakan periksa konfigurasi model."
                    rawMessage.contains("403") || rawMessage.contains("API_KEY_INVALID") ->
                        "API key tidak valid (403). Periksa GEMINI_API_KEY di local.properties."
                    rawMessage.contains("429") ->
                        "Terlalu banyak permintaan ke server AI (429). Coba lagi beberapa saat."
                    else ->
                        "Gagal terhubung ke AI Coach. Silakan coba kembali."
                }
                chatMessages.add(ChatMessage(friendlyMessage, false))
            } finally {
                if (_binding != null) {
                    binding.progressBarAi.visibility = View.GONE
                    binding.btnSend.isEnabled = true
                    chatAdapter.notifyItemInserted(chatMessages.size - 1)
                    binding.rvChatMessages.scrollToPosition(chatMessages.size - 1)
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
