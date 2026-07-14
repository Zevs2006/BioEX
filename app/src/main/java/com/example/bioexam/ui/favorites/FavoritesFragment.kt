package com.example.bioexam.ui.favorites

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.bioexam.R
import com.example.bioexam.data.ProgressManager
import com.example.bioexam.data.TicketsRepository
import com.example.bioexam.data.model.Question
import com.example.bioexam.databinding.FragmentFavoritesBinding

class FavoritesFragment : Fragment() {

    private var _binding: FragmentFavoritesBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFavoritesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        loadFavorites()
    }

    private fun loadFavorites() {
        val allQuestions = mutableListOf<Question>()
        TicketsRepository.getTickets(requireContext()).forEach { ticket ->
            allQuestions.addAll(ticket.questions)
        }

        val favoriteIds = ProgressManager.getFavoriteQuestionIds()
        val favorites = allQuestions.filter { it.id in favoriteIds }

        binding.tvCount.text = "${favorites.size} вопросов в избранном"

        if (favorites.isEmpty()) {
            binding.tvEmpty.visibility = View.VISIBLE
            binding.favoritesRecyclerView.visibility = View.GONE
        } else {
            binding.tvEmpty.visibility = View.GONE
            binding.favoritesRecyclerView.visibility = View.VISIBLE
            binding.favoritesRecyclerView.layoutManager = LinearLayoutManager(requireContext())
            binding.favoritesRecyclerView.adapter = FavoritesAdapter(favorites) {
                loadFavorites() // Обновляем после удаления
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    inner class FavoritesAdapter(
        private val questions: List<Question>,
        private val onUpdate: () -> Unit
    ) : RecyclerView.Adapter<FavoritesAdapter.ViewHolder>() {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_favorite, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            holder.bind(questions[position])
        }

        override fun getItemCount(): Int = questions.size

        inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            private val tvQuestion: TextView = itemView.findViewById(R.id.tvFavoriteQuestion)
            private val tvAnswer: TextView = itemView.findViewById(R.id.tvFavoriteAnswer)
            private val btnRemove: View = itemView.findViewById(R.id.btnRemoveFavorite)

            fun bind(question: Question) {
                tvQuestion.text = question.text
                tvAnswer.text = "Ответ: ${question.answer}"

                btnRemove.setOnClickListener {
                    ProgressManager.toggleFavorite(question.id)
                    Toast.makeText(itemView.context, "Удалено из избранного", Toast.LENGTH_SHORT).show()
                    onUpdate()
                }
            }
        }
    }
}