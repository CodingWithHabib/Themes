package com.example.themes

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.example.themes.adapter.WallpaperAdapter
import com.example.themes.model.ApiResponse
import com.example.themes.network.ApiService
import com.example.themes.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: WallpaperAdapter
    private lateinit var progressBar: ProgressBar
    private lateinit var searchView: SearchView
    private lateinit var swipeRefreshLayout: SwipeRefreshLayout

    private var currentPage = 1
    private var isLoading = false
    private var isSearchMode = false
    private var currentQuery: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Initialize views
        recyclerView = findViewById(R.id.recyclerWallpapers)
        progressBar = findViewById(R.id.progressBar)
        searchView = findViewById(R.id.searchView)
        swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout)

        // RecyclerView setup
        recyclerView.layoutManager = GridLayoutManager(this, 2)
        adapter = WallpaperAdapter(this)
        recyclerView.adapter = adapter

        // Fetch curated wallpapers initially
        fetchWallpapers(page = currentPage)

        // Pull-to-refresh listener
        swipeRefreshLayout.setOnRefreshListener {
            currentPage = 1
            adapter.clearWallpapers()
            if (isSearchMode) {
                searchWallpapers(currentQuery, currentPage)
            } else {
                fetchWallpapers(currentPage)
            }
        }

        // SearchView listener
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                if (!query.isNullOrBlank()) {
                    currentQuery = query
                    isSearchMode = true
                    currentPage = 1
                    adapter.clearWallpapers()
                    searchWallpapers(query, currentPage)
                }
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                return false
            }
        })

        // Endless Scroll Listener
        recyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(rv: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(rv, dx, dy)
                val layoutManager = rv.layoutManager as GridLayoutManager
                val totalItemCount = layoutManager.itemCount
                val lastVisibleItem = layoutManager.findLastVisibleItemPosition()

                if (!isLoading && lastVisibleItem >= totalItemCount - 4) {
                    currentPage++
                    if (isSearchMode) {
                        searchWallpapers(currentQuery, currentPage)
                    } else {
                        fetchWallpapers(currentPage)
                    }
                }
            }
        })
    }

    private fun fetchWallpapers(page: Int) {
        isLoading = true
        if (!swipeRefreshLayout.isRefreshing) {
            progressBar.visibility = View.VISIBLE
        }

        val apiService = RetrofitClient.instance.create(ApiService::class.java)
        val call: Call<ApiResponse> = apiService.getWallpapers(page, 30)

        call.enqueue(object : Callback<ApiResponse> {
            override fun onResponse(call: Call<ApiResponse>, response: Response<ApiResponse>) {
                isLoading = false
                progressBar.visibility = View.GONE
                swipeRefreshLayout.isRefreshing = false

                if (response.isSuccessful) {
                    val body = response.body()
                    if (body != null && body.photos.isNotEmpty()) {
                        if (page == 1) adapter.clearWallpapers()
                        adapter.addWallpapers(body.photos)
                    } else if (page == 1) {
                        Toast.makeText(this@MainActivity, "No wallpapers found", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(this@MainActivity, "Failed to load wallpapers", Toast.LENGTH_SHORT).show()
                    Log.e("MainActivity", "Response code: ${response.code()}")
                }
            }

            override fun onFailure(call: Call<ApiResponse>, t: Throwable) {
                isLoading = false
                progressBar.visibility = View.GONE
                swipeRefreshLayout.isRefreshing = false
                Toast.makeText(this@MainActivity, "Error: ${t.localizedMessage}", Toast.LENGTH_SHORT).show()
                t.printStackTrace()
            }
        })
    }

    private fun searchWallpapers(query: String, page: Int) {
        isLoading = true
        if (!swipeRefreshLayout.isRefreshing) {
            progressBar.visibility = View.VISIBLE
        }

        val apiService = RetrofitClient.instance.create(ApiService::class.java)
        val call: Call<ApiResponse> = apiService.searchWallpapers(query, page, 30)

        call.enqueue(object : Callback<ApiResponse> {
            override fun onResponse(call: Call<ApiResponse>, response: Response<ApiResponse>) {
                isLoading = false
                progressBar.visibility = View.GONE
                swipeRefreshLayout.isRefreshing = false

                if (response.isSuccessful) {
                    val body = response.body()
                    if (body != null && body.photos.isNotEmpty()) {
                        if (page == 1) adapter.clearWallpapers()
                        adapter.addWallpapers(body.photos)
                    } else if (page == 1) {
                        Toast.makeText(this@MainActivity, "No results for \"$query\"", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(this@MainActivity, "Search failed", Toast.LENGTH_SHORT).show()
                    Log.e("MainActivity", "Response code: ${response.code()}")
                }
            }

            override fun onFailure(call: Call<ApiResponse>, t: Throwable) {
                isLoading = false
                progressBar.visibility = View.GONE
                swipeRefreshLayout.isRefreshing = false
                Toast.makeText(this@MainActivity, "Error: ${t.localizedMessage}", Toast.LENGTH_SHORT).show()
                t.printStackTrace()
            }
        })
    }
}
