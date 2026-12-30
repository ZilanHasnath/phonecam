package com.phonecam.server

import java.net.ServerSocket
import java.net.Socket
import java.util.concurrent.Executors
import kotlin.concurrent.thread

class FrameServer(private val code: String, private val port: Int = 8080) {
    private val lock = Object()
    private val failLock = Any()
    private var frame: ByteArray? = null
    private var seq = 0L
    private var socket: ServerSocket? = null
    private val pool = Executors.newFixedThreadPool(8)

    fun push(jpeg: ByteArray) = synchronized(lock) {
        frame = jpeg
        seq++
        lock.notifyAll()
    }

    fun start() {
        thread {
            try {
                val server = ServerSocket(port).also { socket = it }
                while (true) {
                    val client = server.accept()
                    pool.execute { handle(client) }
                }
            } catch (_: Exception) { }
        }
    }

    fun stop() {
        socket?.close()
        pool.shutdownNow()
    }

    private fun handle(client: Socket) {
        try {
            client.use {
                it.soTimeout = 3000
                val input = it.getInputStream().bufferedReader()
                val request = input.readLine() ?: return
                while (!input.readLine().isNullOrEmpty()) { }
                val out = it.getOutputStream()

                fun send(status: String, body: ByteArray = ByteArray(0), extra: String = "") {
                    out.write(("HTTP/1.1 $status\r\nContent-Length: ${body.size}\r\n" +
                        "Cache-Control: no-store\r\nConnection: close\r\n$extra\r\n").toByteArray())
                    out.write(body)
                    out.flush()
                }

                if (Regex("[?&]code=(\\d+)").find(request)?.groupValues?.get(1) != code) {
                    synchronized(failLock) { Thread.sleep(500) }
                    send("403 Forbidden")
                    return
                }
                val after = Regex("[?&]after=(\\d+)").find(request)?.groupValues?.get(1)?.toLong() ?: 0L
                val (jpeg, n) = synchronized(lock) {
                    if (seq == after) lock.wait(1000)
                    frame to seq
                }
                if (jpeg == null) send("503 Unavailable")
                else send("200 OK", jpeg, "Content-Type: image/jpeg\r\nX-Seq: $n\r\n")
            }
        } catch (_: Exception) { }
    }
}
