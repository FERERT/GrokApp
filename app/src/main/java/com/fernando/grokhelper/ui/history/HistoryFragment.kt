package com.fernando.grokhelper.ui.history

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.fernando.grokhelper.R
import com.fernando.grokhelper.databinding.FragmentHistoryBinding
import com.fernando.grokhelper.ui.chat.ChatViewModel
import kotlinx.coroutines.launch

class HistoryFragment : Fragment() {

    private var _binding: FragmentHistoryBinding? = null
    private val binding get() = _binding!!

    // shared ViewModel with ChatFragment
    private val viewModel: ChatViewModel by activityViewModels()

    private lateinit var adapter: HistoryAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHistoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = HistoryAdapter {updateSharedButtonState()}
        binding.recyclerHistory.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerHistory.adapter = adapter

        setupSwipeToDelete()

        binding.fabNewChat.setOnClickListener {
            // Navigate to the ChatFragment or clear the current input for a new chat
            val navController = findNavController()
            navController.navigate(R.id.action_historyFragment_to_chatFragment)
        }

        binding.buttonClearHistory.setOnClickListener {
            viewModel.clearHistory()
        }

        //Add click listener to share button
        binding.buttonShare.setOnClickListener {
            shareSelectedMessages()
        }

        // Use viewModel.history
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.history.collect { list ->
                    adapter.submitList(list)
                }
            }
        }
    }

    private fun setupSwipeToDelete() {
        val itemTouchHelperCallback = object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.RIGHT) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean = false

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.adapterPosition
                val message = adapter.currentList[position]
                viewModel.deleteMessage(message)
            }
        }

        val itemTouchHelper = ItemTouchHelper(itemTouchHelperCallback)
        itemTouchHelper.attachToRecyclerView(binding.recyclerHistory)
    }

    private fun updateSharedButtonState() {
        binding.buttonShare.isEnabled = adapter.getSelectedItems().isNotEmpty()
    }

    private fun shareSelectedMessages(){
        val selectedMessages = adapter.getSelectedItems()
        val shareContent = selectedMessages.joinToString("\n\n") { message ->
            "Q: ${message.question}\nA: ${message.answer}"
        }

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shareContent)
        }
        android.util.Log.d("HistoryFragment", "Sharing messages: $shareContent")
        startActivity(Intent.createChooser(intent, "Share via"))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}