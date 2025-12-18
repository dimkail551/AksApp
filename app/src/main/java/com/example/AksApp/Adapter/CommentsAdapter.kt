package com.example.AksApp.Adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.AksApp.Model.CommentModel
import com.example.AksApp.databinding.CommentItemBinding

class CommentsAdapter(private val comments: List<CommentModel>) :  // Adapter for a list of comments
    RecyclerView.Adapter<CommentsAdapter.CommentViewHolder>() {

    inner class CommentViewHolder(private val binding: CommentItemBinding) :  // ViewHolder for each comment
        RecyclerView.ViewHolder(binding.root) {
        fun bind(comment: CommentModel) {  // Bind comment data to views
            binding.commentUserName.text = comment.userName  // Set username
            binding.commentText.text = comment.text  // Set comment text
            binding.commentDate.text = comment.date  // Set comment date
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CommentViewHolder {
        val binding = CommentItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)  // Inflate comment item layout
        return CommentViewHolder(binding)  // Create and return ViewHolder
    }

    override fun onBindViewHolder(holder: CommentViewHolder, position: Int) {
        val comment = comments[position]  // Get comment at position
        holder.bind(comment)  // Bind comment to ViewHolder
    }

    override fun getItemCount(): Int {
        return comments.size  // Return the number of comments
    }
}
