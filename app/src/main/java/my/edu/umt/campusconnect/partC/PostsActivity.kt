package my.edu.umt.campusconnect.partC

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import kotlinx.coroutines.launch
import my.edu.umt.campusconnect.databinding.ActivityPostsBinding

class PostsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPostsBinding
    private val adapter = PostAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPostsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.rvPosts.layoutManager = LinearLayoutManager(this)
        binding.rvPosts.adapter = adapter

        binding.btnLoadAll.setOnClickListener { fetchPosts(null) }
        binding.btnUser1.setOnClickListener { fetchPosts(1) }
        binding.btnCreate.setOnClickListener { sendNewPost() }
    }

    private fun fetchPosts(userId: Int?) {
        lifecycleScope.launch {
            binding.progressBar.visibility = View.VISIBLE
            binding.tvStatus.text = "Loading..."
            try {
                val posts = RetrofitClient.api.getPosts(userId)
                adapter.submitList(posts)
                binding.tvStatus.text = "Loaded ${posts.size} posts"
            } catch (e: Exception) {
                binding.tvStatus.text = "Error: ${e.javaClass.simpleName} - ${e.message}"
            } finally {
                binding.progressBar.visibility = View.GONE
            }
        }
    }

    private fun sendNewPost() {
        lifecycleScope.launch {
            binding.progressBar.visibility = View.VISIBLE
            binding.tvStatus.text = "Sending POST..."
            try {
                val created = RetrofitClient.api.createPost(
                    Post(
                        userId = 1,
                        title = "CampusConnect Lab C1",
                        content = "Testing Retrofit POST from UMT!"
                    )
                )
                binding.tvStatus.text = "Created post #${created.id}: ${created.title}"
            } catch (e: Exception) {
                binding.tvStatus.text = "POST failed: ${e.message}"
            } finally {
                binding.progressBar.visibility = View.GONE
            }
        }
    }
}