package my.edu.umt.campusconnect.partB

import android.app.Service
import android.content.Intent
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.Message
import android.os.Messenger
import android.os.Process
import android.util.Log

class RemoteCounterService : Service() {

    companion object {
        const val MSG_INCREMENT = 1
        const val MSG_GET = 2
        const val MSG_REPLY = 3
    }

    private var counter = 0

    private val incoming = Messenger(object : Handler(Looper.getMainLooper()) {
        override fun handleMessage(msg: Message) {
            when (msg.what) {
                MSG_INCREMENT -> {
                    counter++
                    Log.d("LAB", "Remote counter = $counter in pid ${Process.myPid()}")
                }
                MSG_GET -> {
                    val reply = Message.obtain(null, MSG_REPLY, counter, Process.myPid())
                    msg.replyTo?.send(reply) // send the reply back across processes
                }
                else -> super.handleMessage(msg)
            }
        }
    })

    override fun onBind(intent: Intent): IBinder = incoming.binder // a BinderProxy on the client
}