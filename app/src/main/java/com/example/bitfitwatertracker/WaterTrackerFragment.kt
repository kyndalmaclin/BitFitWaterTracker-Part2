
package com.example.bitfitwatertracker

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class WaterTrackerFragment : Fragment() {

    private lateinit var database: WaterDatabase
    private lateinit var adapter: WaterAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(
            R.layout.fragment_water_tracker,
            container,
            false
        )
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        val glassesInput =
            view.findViewById<EditText>(R.id.glassesInput)

        val saveButton =
            view.findViewById<Button>(R.id.saveButton)

        val recyclerView =
            view.findViewById<RecyclerView>(R.id.waterRecyclerView)

        database = WaterDatabase.getDatabase(requireContext())

        adapter = WaterAdapter(emptyList())

        recyclerView.layoutManager =
            LinearLayoutManager(requireContext())

        recyclerView.adapter = adapter

        database.waterEntryDao()
            .getAllEntries()
            .observe(viewLifecycleOwner) { entries ->
                adapter.updateEntries(entries)
            }

        saveButton.setOnClickListener {

            val glasses =
                glassesInput.text.toString().toIntOrNull()

            if (glasses == null || glasses <= 0) {
                Toast.makeText(
                    requireContext(),
                    "Please enter a valid number",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            val date = SimpleDateFormat(
                "MMM dd, yyyy",
                Locale.getDefault()
            ).format(Date())

            val entry = WaterEntry(
                glasses = glasses,
                date = date
            )

            viewLifecycleOwner.lifecycleScope.launch {
                withContext(Dispatchers.IO) {
                    database.waterEntryDao().insert(entry)
                }

                glassesInput.text.clear()

                Toast.makeText(
                    requireContext(),
                    "Water entry saved!",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
}
