package com.fernando.grokhelper.ui.chat

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.fernando.grokhelper.databinding.ItemChatMessageBinding

class ChatAdapter(
    private var items: List<ChatBubble> = emptyList()
) : RecyclerView.Adapter<ChatAdapter.ChatViewHolder>() {

    inner class ChatViewHolder(
        val binding: ItemChatMessageBinding
    ) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChatViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = ItemChatMessageBinding.inflate(inflater, parent, false)
        return ChatViewHolder(binding)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: ChatViewHolder, position: Int) {
        val bubble = items[position]
        val context = holder.binding.root.context

        with(holder.binding) {
            textMessage.text = bubble.text

            val params = textMessage.layoutParams as ViewGroup.MarginLayoutParams
            if (bubble.isUser) {
                params.marginStart = 64
                params.marginEnd = 8
                textMessage.layoutParams = params
                textMessage.background = context.getDrawable(
                    com.fernando.grokhelper.R.drawable.bg_chat_bubble_user
                )
            } else {
                params.marginStart = 8
                params.marginEnd = 64
                textMessage.layoutParams = params
                textMessage.background = context.getDrawable(
                    com.fernando.grokhelper.R.drawable.bg_chat_bubble_ai
                )
            }
        }
    }

    fun submitList(newItems: List<ChatBubble>) {
        items = newItems
        notifyDataSetChanged()
    }
}
