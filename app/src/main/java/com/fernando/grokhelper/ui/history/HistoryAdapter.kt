package com.fernando.grokhelper.ui.history

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.fernando.grokhelper.R
import com.fernando.grokhelper.databinding.ItemChatHistoryBinding
import com.fernando.grokhelper.model.ChatMessage

class HistoryAdapter (
    private val onItemSelected: (ChatMessage) -> Unit
) : ListAdapter<ChatMessage, HistoryAdapter.HistoryViewHolder>(Diff) {

    private val selectedItems = mutableSetOf<ChatMessage>()

    object Diff : DiffUtil.ItemCallback<ChatMessage>() {
        override fun areItemsTheSame(oldItem: ChatMessage, newItem: ChatMessage): Boolean =
            oldItem === newItem   // same instance is fine for now

        override fun areContentsTheSame(oldItem: ChatMessage, newItem: ChatMessage): Boolean =
            oldItem == newItem
    }

    inner class HistoryViewHolder(
        private val binding: ItemChatHistoryBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: ChatMessage) {
            binding.textQuestion.text = item.question
            binding.textAnswer.text = item.answer
            binding.textTimestamp.text = item.getFormattedTimestamp()

            //Highlight selected items
            val backgroundColor = if (selectedItems.contains((item))) {
                ContextCompat.getColor(binding.root.context, R.color.teal_200)
            } else {
                ContextCompat.getColor(binding.root.context, R.color.black)
            }
            binding.root.setBackgroundColor(backgroundColor)

            //Toggle selection on click
            binding.root.setOnClickListener {
                if (selectedItems.contains(item)) {
                    selectedItems.remove(item)
                } else {
                    selectedItems.add(item)
                }
                notifyItemChanged(adapterPosition)
                onItemSelected(item)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HistoryViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = ItemChatHistoryBinding.inflate(inflater, parent, false)
        return HistoryViewHolder(binding)
    }

    override fun onBindViewHolder(holder: HistoryViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    fun getSelectedItems(): List<ChatMessage> = selectedItems.toList()
}
