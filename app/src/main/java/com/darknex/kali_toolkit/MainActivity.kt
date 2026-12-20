package com.darknex.kali_toolkit

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.view.ViewGroup
import android.widget.*
import android.text.InputType
import java.net.InetAddress
import java.net.Socket
import java.net.URL
import javax.net.ssl.HttpsURLConnection
import kotlin.concurrent.thread

class MainActivity : Activity() {
    private val bg = Color.rgb(9, 14, 12)
    private val panel = Color.rgb(20, 31, 26)
    private val neon = Color.rgb(83, 255, 145)
    private lateinit var output: TextView
    private lateinit var target: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val scroll = ScrollView(this)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 28, 22, 28)
            setBackgroundColor(bg)
        }
        scroll.addView(layout)
        setContentView(scroll)

        layout.addView(TextView(this).apply {
            text = "KALI LINUX TOOLKIT"
            textSize = 25f
            setTextColor(neon)
            gravity = Gravity.CENTER
            setPadding(0, 10, 0, 4)
        })
        layout.addView(TextView(this).apply {
            text = "UNOFFICIAL • ANDROID CYBERSECURITY LAB"
            textSize = 11f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 22)
        })

        target = EditText(this).apply {
            hint = "নিজের domain / private IP লিখুন"
            setHintTextColor(Color.GRAY)
            setTextColor(Color.WHITE)
            textSize = 16f
            setSingleLine(true)
            setPadding(14, 12, 14, 12)
            setBackgroundColor(panel)
        }
        layout.addView(target, matchWrap())

        addButton(layout, "DNS LOOKUP") { runDns() }
        addButton(layout, "WEBSITE HTTPS CHECK") { runHttpsCheck() }
        addButton(layout, "PRIVATE NETWORK PORT CHECK") { runPrivatePortCheck() }

        val password = EditText(this).apply {
            hint = "পাসওয়ার্ড লিখুন (শুধু ডিভাইসে পরীক্ষা হবে)"
            setHintTextColor(Color.GRAY)
            setTextColor(Color.WHITE)
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            setPadding(14, 12, 14, 12)
            setBackgroundColor(panel)
        }
        layout.addView(password, matchWrap())
        addButton(layout, "PASSWORD STRENGTH") {
            val p = password.text.toString()
            val score = listOf(p.length >= 12, p.any { it.isLowerCase() },
                p.any { it.isUpperCase() }, p.any { it.isDigit() },
                p.any { !it.isLetterOrDigit() }).count { it }
            show("Password strength: " + when {
                p.isEmpty() -> "কোনো পাসওয়ার্ড দেওয়া হয়নি"
                score <= 2 -> "দুর্বল"
                score <= 4 -> "মাঝারি"
                else -> "শক্তিশালী"
            } + "\nদৈর্ঘ্য: ${p.length} • পরীক্ষাটি শুধু ফোনে হয়; পাসওয়ার্ড কোথাও পাঠানো হয় না।")
        }

        addButton(layout, "CLEAR OUTPUT") { output.text = "ফলাফল এখানে দেখা যাবে।" }
        output = TextView(this).apply {
            text = "ফলাফল এখানে দেখা যাবে।"
            textSize = 14f
            setTextColor(Color.WHITE)
            setPadding(16, 18, 16, 18)
            setBackgroundColor(panel)
        }
        layout.addView(output, matchWrap())

        layout.addView(TextView(this).apply {
            text = "\nনিরাপত্তা নোট: শুধু নিজের বা লিখিত অনুমতিপ্রাপ্ত সিস্টেম পরীক্ষা করুন। এই প্রাথমিক সংস্করণে exploit, password cracking বা অননুমোদিত Wi‑Fi access নেই।"
            textSize = 12f
            setTextColor(Color.LTGRAY)
        })
    }

    private fun matchWrap() = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
    ).apply { bottomMargin = 12 }

    private fun addButton(parent: LinearLayout, label: String, action: () -> Unit) {
        parent.addView(Button(this).apply {
            text = label
            setTextColor(Color.BLACK)
            setBackgroundColor(neon)
            textSize = 13f
            setOnClickListener { action() }
        }, matchWrap())
    }

    private fun show(message: String) {
        runOnUiThread { output.text = message }
    }

    private fun runDns() {
        val host = target.text.toString().trim().removePrefix("https://").removePrefix("http://").substringBefore("/")
        if (host.isBlank() || host.contains(" ")) { show("একটি সঠিক domain লিখুন।"); return }
        show("DNS lookup চলছে…")
        thread {
            try {
                val addresses = InetAddress.getAllByName(host).joinToString("\n") { it.hostAddress ?: "" }
                show("DNS ফলাফল: $host\n$addresses")
            } catch (e: Exception) { show("DNS lookup ব্যর্থ: ${e.message}") }
        }
    }

    private fun runHttpsCheck() {
        var raw = target.text.toString().trim()
        if (raw.isBlank()) { show("নিজের website URL লিখুন।"); return }
        if (!raw.startsWith("https://")) raw = "https://$raw"
        show("HTTPS পরীক্ষা চলছে…")
        thread {
            try {
                val conn = (URL(raw).openConnection() as HttpsURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 7000
                    readTimeout = 7000
                    instanceFollowRedirects = true
                }
                conn.connect()
                val result = "HTTPS connection: সফল\nHTTP status: ${conn.responseCode}\nTLS cipher: ${conn.cipherSuite}\nSecurity headers:\n" +
                    listOf("Strict-Transport-Security", "Content-Security-Policy",
                        "X-Content-Type-Options", "X-Frame-Options", "Referrer-Policy")
                        .joinToString("\n") { "$it: ${conn.getHeaderField(it) ?: "পাওয়া যায়নি"}" }
                conn.disconnect()
                show(result)
            } catch (e: Exception) { show("HTTPS পরীক্ষা ব্যর্থ: ${e.message}") }
        }
    }

    private fun runPrivatePortCheck() {
        val host = target.text.toString().trim()
        if (!isPrivateIpv4(host)) {
            show("এই ফিচারটি শুধু private IPv4 address (যেমন 192.168.1.10) গ্রহণ করে। নিজের নেটওয়ার্কে অনুমতি নিয়ে ব্যবহার করুন।")
            return
        }
        show("নিজস্ব private IP-তে সীমিত port check চলছে…")
        thread {
            val ports = listOf(22, 53, 80, 443, 445, 8080, 8443)
            val found = mutableListOf<Int>()
            for (port in ports) {
                try {
                    Socket().use { it.connect(java.net.InetSocketAddress(host, port), 500) }
                    found.add(port)
                } catch (_: Exception) {}
            }
            show("Target: $host\nপরীক্ষিত সাধারণ TCP port: ${ports.joinToString()}\nOpen / reachable: " +
                if (found.isEmpty()) "কোনো port সাড়া দেয়নি" else found.joinToString())
        }
    }

    private fun isPrivateIpv4(ip: String): Boolean {
        val parts = ip.split(".")
        if (parts.size != 4 || parts.any { it.toIntOrNull() == null }) return false
        val n = parts.map { it.toInt() }
        if (n.any { it !in 0..255 }) return false
        return n[0] == 10 ||
            (n[0] == 172 && n[1] in 16..31) ||
            (n[0] == 192 && n[1] == 168)
    }
}
