package com.borabor.movieapp.presentation.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.borabor.movieapp.data.remote.dto.RecommendedMovieDTO
import com.borabor.movieapp.databinding.ItemRecommendationBinding

class RecommendationAdapter(
    private val isGrid: Boolean = false,
    private val onMovieClick: ((RecommendedMovieDTO) -> Unit)? = null
) : ListAdapter<RecommendedMovieDTO, RecommendationAdapter.RecommendationViewHolder>(DiffCallback) {

    inner class RecommendationViewHolder(
        private val binding: ItemRecommendationBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: RecommendedMovieDTO) {
            binding.movie = item
            binding.isGrid = this@RecommendationAdapter.isGrid

            binding.root.setOnClickListener {
                onMovieClick?.invoke(item)
            }

            binding.executePendingBindings()
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecommendationViewHolder {
        val binding = ItemRecommendationBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return RecommendationViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RecommendationViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    object DiffCallback : DiffUtil.ItemCallback<RecommendedMovieDTO>() {
        override fun areItemsTheSame(
            oldItem: RecommendedMovieDTO,
            newItem: RecommendedMovieDTO
        ): Boolean {
            return oldItem.movieId == newItem.movieId
        }

        override fun areContentsTheSame(
            oldItem: RecommendedMovieDTO,
            newItem: RecommendedMovieDTO
        ): Boolean {
            return oldItem == newItem
        }
    }
}