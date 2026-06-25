package com.example.youtubesearch

import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.youtubesearch.databinding.ActivityMainBinding
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val api = YouTubeApi.create()
    private val adapter = VideoAdapter(mutableListOf())

    // API key provided in the assignment
    private val apiKey = "AIzaSyAEk7F_bbhTFUWxwJXDn5fzxviwCJYk7EY"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.recycler.layoutManager = LinearLayoutManager(this)
        binding.recycler.adapter = adapter

        binding.searchButton.setOnClickListener { doSearch() }

        binding.searchInput.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                doSearch()
                true
            } else {
                false
            }
        }
    }

    private fun doSearch() {
        val q = binding.searchInput.text.toString().trim()
        if (q.isEmpty()) {
            Toast.makeText(this, "Please enter a search term", Toast.LENGTH_SHORT).show()
            return
        }
        binding.progress.visibility = View.VISIBLE
        binding.emptyText.visibility = View.GONE
        adapter.update(emptyList())

        lifecycleScope.launch {
            try {
                val res = api.search(query = q, maxResults = 25, key = apiKey)
                val items = res.items.filter { it.snippet != null }
                adapter.update(items)
                if (items.isEmpty()) {
                    binding.emptyText.text = "No results found"
                    binding.emptyText.visibility = View.VISIBLE
                }
            } catch (e: Exception) {
                binding.emptyText.text = "Error: ${e.localizedMessage}"
                binding.emptyText.visibility = View.VISIBLE
            } finally {
                binding.progress.visibility = View.GONE
            }
        }
    }
}
