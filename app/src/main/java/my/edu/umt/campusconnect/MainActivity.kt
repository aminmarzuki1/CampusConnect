package my.edu.umt.campusconnect

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import my.edu.umt.campusconnect.databinding.ActivityMainBinding
import my.edu.umt.campusconnect.partA.ExplicitSenderActivity
import my.edu.umt.campusconnect.partA.ImplicitActivity
import my.edu.umt.campusconnect.partA.ParcelSenderActivity
import my.edu.umt.campusconnect.partA.ResultApiActivity
import my.edu.umt.campusconnect.partA.FragmentLabActivity
import my.edu.umt.campusconnect.partA.BroadcastActivity
import my.edu.umt.campusconnect.partB.BoundServiceActivity
import my.edu.umt.campusconnect.partB.MessengerActivity
import my.edu.umt.campusconnect.partC.PostsActivity



data class Lab(
    val code: String,
    val title: String,
    val slide: String,
    val target: Class<*>
)

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val labs = listOf(
        Lab("A1", "Explicit Intent", "5.2", ExplicitSenderActivity::class.java),
        Lab("A2", "Implicit Intent", "5.2", ImplicitActivity::class.java),
        Lab("A3", "Parcelable and size limit", "5.3", ParcelSenderActivity::class.java),
        Lab("A4", "Activity Result API", "5.4", ResultApiActivity::class.java),
        Lab("A5", "Fragments and ViewModel", "5.5", FragmentLabActivity::class.java),
        Lab("A6", "Broadcast", "5.6", BroadcastActivity::class.java),
        Lab("B1", "Bound Service", "5.8", BoundServiceActivity::class.java),
        Lab("B2", "Messenger across processes", "5.8", MessengerActivity::class.java),
        Lab("B3", "Foreground Service", "5.9", ForegroundLabActivity::class.java),
        Lab("C1", "REST API (Retrofit)", "6.1", PostsActivity::class.java),
    )


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        title = "CampusConnect Labs"

        labs.forEach { lab ->
            val button = MaterialButton(this).apply {
                val line1 = "${lab.code} ${lab.title}"
                val line2 = "Slide ${lab.slide}"
                val spannable = android.text.SpannableString("$line1\n$line2").apply {
                    setSpan(
                        android.text.style.RelativeSizeSpan(0.8f),
                        line1.length + 1,
                        length,
                        android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                    )
                }
                text = spannable
                isAllCaps = false
                setOnClickListener {
                    startActivity(Intent(this@MainActivity, lab.target))
                }
            }
            binding.labList.addView(button)
        }
    }
}