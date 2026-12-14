package my.edu.umt.campusconnect.partB

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.Bundle
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.Message
import android.os.Messenger
import android.os.Process
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import my.edu.umt.campusconnect.databinding.ActivityMessengerBinding

class MessengerActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMessengerBinding
    private var outgoing: Messenger? = null
    private var bound = false

    private val replyInbox = Messenger(object : Handler(Looper.getMainLooper()) {
        override fun handleMessage(msg: Message) {
            if (msg.what == RemoteCounterService.MSG_REPLY) {
                binding.tvReply.text =
                    "Value: ${msg.arg1} | remote pid = ${msg.arg2}, my pid = ${Process.myPid()}"
            }
        }
    })

    private val connection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName, binder: IBinder) {
            Log.d("LAB", "remote binder class = ${binder.javaClass.name}")
            outgoing = Messenger(binder) // wraps the BinderProxy
            bound = true
            binding.tvStatus.text = "Bound to :remote"
        }

        override fun onServiceDisconnected(name: ComponentName) {
            outgoing = null
            bound = false
            binding.tvStatus.text = "Disconnected"
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMessengerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnInc.setOnClickListener {
            outgoing?.send(Message.obtain(null, RemoteCounterService.MSG_INCREMENT))
        }

        binding.btnGet.setOnClickListener {
            val m = Message.obtain(null, RemoteCounterService.MSG_GET).apply {
                replyTo = replyInbox // attach return address
            }
            outgoing?.send(m)
        }

        binding.btnLoop.setOnClickListener {
            val out = outgoing ?: return@setOnClickListener
            val t0 = System.nanoTime()
            repeat(1000) {
                out.send(Message.obtain(null, RemoteCounterService.MSG_INCREMENT))
            }
            binding.tvReply.text =
                "1000 IPC sends: ${(System.nanoTime() - t0) / 1000} microseconds"
        }
    }

    override fun onStart() {
        super.onStart()
        bindService(
            Intent(this, RemoteCounterService::class.java),
            connection,
            Context.BIND_AUTO_CREATE
        )
    }

    override fun onStop() {
        super.onStop()
        if (bound) {
            unbindService(connection)
            bound = false
        }
    }
}