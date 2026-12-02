package com.example.fittrackai.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.fittrackai.data.SessionItem
import com.example.fittrackai.databinding.ItemSessionHistoryBinding

class HistoryAdapter(private val sessions: List<SessionItem>) :
    RecyclerView.Adapter<HistoryAdapter.HistoryViewHolder>() {

    inner class HistoryViewHolder(private val binding: ItemSessionHistoryBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(item: SessionItem) {
            binding.tvSessionTitle.text = item.title
            binding.tvSessionDate.text = item.date
            binding.tvSessionSteps.text = item.steps
            binding.tvSessionDistance.text = item.distance
            binding.tvSessionCalories.text = item.calories
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HistoryViewHolder {
        val binding = ItemSessionHistoryBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return HistoryViewHolder(binding)
    }

    override fun onBindViewHolder(holder: HistoryViewHolder, position: Int) {
        holder.bind(sessions[position])
    }

    override fun getItemCount(): Int = sessions.size
}
