package com.example.nflhome

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore

class ViewRequestsActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: RequestAdapter
    private val requestList = mutableListOf<Request>()
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_view_requests)

        recyclerView = findViewById(R.id.recyclerViewRequests)
        recyclerView.layoutManager = LinearLayoutManager(this)

        adapter = RequestAdapter(requestList)
        recyclerView.adapter = adapter

        fetchRequests()
    }

    private fun fetchRequests() {
        db.collection("electricalRequests") // change collection for other types
            .orderBy("timestamp")
            .addSnapshotListener { snapshots, error ->
                if (error != null) return@addSnapshotListener

                requestList.clear()
                for (doc in snapshots!!) {
                    val request = doc.toObject(Request::class.java)
                    requestList.add(request)
                }
                adapter.notifyDataSetChanged()
            }
    }
}
