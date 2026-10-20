
package com.example.bitfitwatertracker

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment

class DashboardFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(
            R.layout.fragment_dashboard,
            container,
            false
        )
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        val totalGlassesText =
            view.findViewById<TextView>(R.id.totalGlassesText)

        val totalEntriesText =
            view.findViewById<TextView>(R.id.totalEntriesText)

        val database =
            WaterDatabase.getDatabase(requireContext())

        database.waterEntryDao()
            .getAllEntries()
            .observe(viewLifecycleOwner) { entries ->

                val totalGlasses = entries.sumOf { it.glasses }
                val totalEntries = entries.size

                totalGlassesText.text =
                    "Total Glasses: $totalGlasses"

                totalEntriesText.text =
                    "Total Entries: $totalEntries"
            }
    }
}
