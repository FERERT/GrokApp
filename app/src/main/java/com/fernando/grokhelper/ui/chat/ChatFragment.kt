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
import com.fernando.grokhelper.databinding.FragmentChatBinding
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class ChatFragment : Fragment() {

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

        // 1. Button click -> ViewModel
        binding.buttonAsk.setOnClickListener {
            val question = binding.editQuestion.text.toString()
            if (question.isNotBlank()) {
                viewModel.askGrok(question)
            }
        }

        // 2. Observe answer text
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                // Collect answer
                viewModel.response.collectLatest { answer ->
                    binding.testAnswer.text = answer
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

