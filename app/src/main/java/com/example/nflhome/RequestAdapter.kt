package com.example.nflhome

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class RequestAdapter(private val requestList: List<Request>) :
    RecyclerView.Adapter<RequestAdapter.RequestViewHolder>() {

    class RequestViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val username: TextView = itemView.findViewById(R.id.requestUsername)
        val serviceType: TextView = itemView.findViewById(R.id.requestService)
        val maintenanceType: TextView = itemView.findViewById(R.id.requestType)
        val description: TextView = itemView.findViewById(R.id.requestDescription)
        val urgency: TextView = itemView.findViewById(R.id.requestUrgency)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RequestViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_request, parent, false)
        return RequestViewHolder(view)
    }

    override fun onBindViewHolder(holder: RequestViewHolder, position: Int) {
        val request = requestList[position]
        holder.username.text = "User: ${request.username}"
        holder.serviceType.text = "Service: ${request.serviceType}"
        holder.maintenanceType.text = "Type: ${request.maintenanceType}"
        holder.description.text = "Problem: ${request.description}"
        holder.urgency.text = "Urgency: ${request.urgency}"
    }

    override fun getItemCount(): Int = requestList.size
}
