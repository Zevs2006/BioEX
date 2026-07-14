package com.example.bioexam.ui.tickets

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.example.bioexam.R
import com.example.bioexam.data.model.Ticket

class TicketsAdapter(
    private val tickets: List<Ticket>,
    private val onItemClick: (Ticket) -> Unit
) : RecyclerView.Adapter<TicketsAdapter.TicketViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TicketViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_ticket, parent, false)
        return TicketViewHolder(view)
    }

    override fun onBindViewHolder(holder: TicketViewHolder, position: Int) {
        holder.bind(tickets[position], onItemClick)
    }

    override fun getItemCount(): Int = tickets.size

    class TicketViewHolder(itemView: android.view.View) : RecyclerView.ViewHolder(itemView) {
        private val cardView: CardView = itemView.findViewById(R.id.cardTicket)
        private val tvTicketNumber: TextView = itemView.findViewById(R.id.tvTicketNumber)
        private val tvQuestionsCount: TextView = itemView.findViewById(R.id.tvQuestionsCount)

        fun bind(ticket: Ticket, onItemClick: (Ticket) -> Unit) {
            tvTicketNumber.text = ticket.title
            tvQuestionsCount.text = "${ticket.questions.size} вопросов"
            cardView.setOnClickListener { onItemClick(ticket) }
        }
    }
}