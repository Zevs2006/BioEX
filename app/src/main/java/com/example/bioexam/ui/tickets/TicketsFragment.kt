package com.example.bioexam.ui.tickets

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.bioexam.R
import com.example.bioexam.data.TicketsRepository
import com.example.bioexam.databinding.FragmentTicketsBinding

class TicketsFragment : Fragment() {

    private var _binding: FragmentTicketsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTicketsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val tickets = TicketsRepository.getTickets(requireContext())

        // Проверяем, что данные есть
        android.util.Log.d("TicketsFragment", "Загружено билетов: ${tickets.size}")
        tickets.forEach {
            android.util.Log.d("TicketsFragment", "Билет ${it.id}: ${it.title}, вопросов: ${it.questions.size}")
        }

        binding.ticketsRecyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = TicketsAdapter(tickets) { ticket ->
                val bundle = Bundle()
                bundle.putInt("ticketId", ticket.id)
                findNavController().navigate(R.id.ticketDetailFragment, bundle)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}