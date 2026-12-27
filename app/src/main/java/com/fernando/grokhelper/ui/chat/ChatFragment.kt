package com.fernando.grokhelper.ui.chat

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.fernando.grokhelper.databinding.FragmentChatBinding
import com.fernando.grokhelper.model.ChatMessage
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class ChatFragment : Fragment() {

    private lateinit var chatAdapter: ChatAdapter
    private val viewModel: ChatViewModel by viewModels()

    // view binding
    private var _binding: FragmentChatBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentChatBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        chatAdapter = ChatAdapter()
        binding.recyclerChat.apply {
            adapter = chatAdapter
            layoutManager = LinearLayoutManager(requireContext())
        }

        // 1. Button click -> ViewModel
        binding.buttonAsk.setOnClickListener {
            val question = binding.editQuestion.text.toString()
            if (question.isNotBlank()) {
                viewModel.askGrok(question)
                binding.editQuestion.text.clear()
            }
        }

        // 2. Observe answer text
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {

                // Collect full conversation list
                viewModel.conversation.collectLatest { messages: List<ChatMessage> ->

                    val bubbles: List<ChatBubble> = messages.flatMap { msg ->
                        listOf(
                            ChatBubble(text = msg.question, isUser = true, timestamp = msg.timestamp),
                            ChatBubble(text = msg.answer, isUser = false, timestamp = msg.timestamp)
                        )
                    }

                    chatAdapter.submitList(bubbles)

                    // Auto-scroll to bottom on new messages
                    if (bubbles.isNotEmpty()) {
                        binding.recyclerChat.post {
                            binding.recyclerChat.smoothScrollToPosition(bubbles.size - 1)
                        }
                    }
                }
            }
        }
        // 3. Observe loading state
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                // Collect loading state
                viewModel.isLoading.collectLatest { isLoading ->
                    binding.shimmerLayout.visibility =
                        if (isLoading) View.VISIBLE else View.GONE

                    binding.answerCard.visibility =
                        if (isLoading) View.GONE else View.VISIBLE
                }
            }
        }
    }

        override fun onDestroyView() {
            super.onDestroyView()
            _binding = null   // avoid memory leaks
        }
    }

