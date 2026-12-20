package com.darknex.kali_toolkit

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*
import android.text.InputType
import java.net.InetAddress
import java.net.Socket
import java.net.URL
import javax.net.ssl.HttpsURLConnection
import kotlin.concurrent.thread

class MainActivity : Activity() {
    private val bg = Color.rgb(7, 11, 20)
    private val panel = Color.rgb(17, 25, 42)
    private val panel2 = Color.rgb(23, 34, 56)
    private val blue = Color.rgb(54, 151, 255)
    private val cyan = Color.rgb(69, 220, 255)
    private val white = Color.rgb(235, 242, 255)
    private val muted = Color.rgb(145, 162, 190)
    private lateinit var output: TextView
    private lateinit var target: EditText
    private lateinit var password: EditText
    private lateinit var content: LinearLayout
    private lateinit var homeTab: TextView
    private lateinit var toolsTab: TextView
    private lateinit var terminalTab: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
        }
        val scroll = ScrollView(this)
        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 22, 20, 24)
            setBackgroundColor(bg)
        }
        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(bottomNav())
        setContentView(root)
        showHome()
    }

    private fun showHome() {
        content.removeAllViews()
        val brandRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val emblem = TextView(this).apply {
            text = "K"
            textSize = 30f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            background = rounded(blue, 18)
        }
        brandRow.addView(emblem, LinearLayout.LayoutParams(54, 54))
        val brandText = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(13, 0, 0, 0) }
        brandText.addView(label("KALI LINUX", 20f, white, true))
        brandText.addView(label("ANDROID SECURITY LAB", 10f, muted, true))
        brandRow.addView(brandText)
        content.addView(brandRow)

        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 20, 18, 20)
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(20, 53, 91), Color.rgb(13, 25, 46))).apply { cornerRadius = dp(20).toFloat() }
        }
        hero.addView(label("WELCOME TO YOUR", 11f, cyan, true))
        hero.addView(label("Cybersecurity Toolkit", 24f, white, true))
        hero.addView(label("Learn • Inspect • Secure", 13f, Color.rgb(190, 211, 239), false))
        content.addView(hero, matchWrap(0, 18))

        content.addView(sectionTitle("QUICK TOOLS", "AUTHORIZED TESTING ONLY"))
        val grid = GridLayout(this).apply { columnCount = 2 }
        addToolTile(grid, "⌕", "DNS Lookup", "Resolve domain names") { showTools(); runDns() }
        addToolTile(grid, "▣", "HTTPS Check", "TLS & security headers") { showTools(); runHttpsCheck() }
        addToolTile(grid, "⌘", "Network Check", "Private IP only") { showTools(); runPrivatePortCheck() }
        addToolTile(grid, "✳", "Password Audit", "On-device strength test") { showTools() }
        content.addView(grid, matchWrap(0, 18))

        content.addView(sectionTitle("ENVIRONMENT", "ANDROID"))
        val status = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(15, 14, 15, 14)
            background = rounded(panel, 16)
        }
        status.addView(View(this).apply { background = rounded(Color.rgb(69, 220, 145), 50) },
            LinearLayout.LayoutParams(9, 9))
        val statusText = label("  Toolkit ready  •  Safe mode enabled", 13f, white, true)
        status.addView(statusText)
        content.addView(status, matchWrap(0, 16))
        content.addView(label("Note: Unofficial educational app. Not affiliated with Kali Linux / Offensive Security. Full Kali Rootless environment is installed separately through the official NetHunter instructions.", 11f, muted, false))
    }

    private fun showTools() {
        content.removeAllViews()
        content.addView(label("SECURITY TOOLS", 23f, white, true))
        content.addView(label("Use only on systems you own or have permission to test.", 12f, muted, false))
        content.addView(label("TARGET / DOMAIN", 11f, cyan, true).apply { setPadding(0, 18, 0, 7) })
        target = EditText(this).apply {
            hint = "example.com or 192.168.1.10"
            setHintTextColor(muted)
            setTextColor(white)
            textSize = 14f
            setSingleLine(true)
            setPadding(14, 13, 14, 13)
            background = rounded(panel2, 12)
        }
        content.addView(target, matchWrap(0, 14))
        toolButton("DNS LOOKUP", "Find public DNS records") { runDns() }
        toolButton("HTTPS / TLS INSPECTOR", "Check HTTPS response and security headers") { runHttpsCheck() }
        toolButton("PRIVATE NETWORK PORT CHECK", "Limited common ports on RFC1918 IPv4 only") { runPrivatePortCheck() }

        content.addView(label("PASSWORD STRENGTH AUDIT", 11f, cyan, true).apply { setPadding(0, 16, 0, 7) })
        password = EditText(this).apply {
            hint = "Enter password (stays on this device)"
            setHintTextColor(muted)
            setTextColor(white)
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            setPadding(14, 13, 14, 13)
            background = rounded(panel2, 12)
        }
        content.addView(password, matchWrap(0, 10))
        toolButton("CHECK PASSWORD", "Local-only estimate; never uploaded") {
            val p = password.text.toString()
            val score = listOf(p.length >= 12, p.any { it.isLowerCase() },
                p.any { it.isUpperCase() }, p.any { it.isDigit() },
                p.any { !it.isLetterOrDigit() }).count { it }
            showResult("PASSWORD AUDIT", when {
                p.isEmpty() -> "কোনো পাসওয়ার্ড দেওয়া হয়নি"
                score <= 2 -> "দুর্বল"
                score <= 4 -> "মাঝারি"
                else -> "শক্তিশালী"
            } + "\nLength: ${p.length}\nThis check runs locally on your phone.")
        }
        resultPanel()
    }

    private fun showTerminalInfo() {
        content.removeAllViews()
        content.addView(label("LINUX ENVIRONMENT", 23f, white, true))
        content.addView(label("Kali NetHunter Rootless", 17f, cyan, true).apply { setPadding(0, 18, 0, 8) })
        content.addView(label("এই Toolkit নিজে সম্পূর্ণ Kali Linux distro নয়। Android-এ Rootless Kali চালাতে Termux এবং official NetHunter Rootless setup ব্যবহার করুন।", 13f, white, false))
        toolButton("OFFICIAL NETHUNTER GUIDE", "Installation instructions") {
            try { startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse("https://www.kali.org/docs/nethunter/nethunter-rootless/"))) } catch (_: Exception) {}
        }
        toolButton("NETHUNTER STORE", "Official app store") {
            try { startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse("https://store.nethunter.com/"))) } catch (_: Exception) {}
        }
        content.addView(label("Terminal commands can be run inside the separately installed Termux / NetHunter environment. This app does not execute shell commands or request root access.", 12f, muted, false).apply { setPadding(0, 16, 0, 0) })
    }

    private fun bottomNav(): View {
        val nav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(8, 9, 8, 9)
            setBackgroundColor(Color.rgb(12, 19, 32))
        }
        homeTab = navItem("⌂\nHOME") { showHome() }
        toolsTab = navItem("⚒\nTOOLS") { showTools() }
        terminalTab = navItem("›_\nLINUX") { showTerminalInfo() }
        nav.addView(homeTab, LinearLayout.LayoutParams(0, dp(55), 1f))
        nav.addView(toolsTab, LinearLayout.LayoutParams(0, dp(55), 1f))
        nav.addView(terminalTab, LinearLayout.LayoutParams(0, dp(55), 1f))
        return nav
    }

    private fun navItem(text: String, action: () -> Unit): TextView = TextView(this).apply {
        this.text = text
        textSize = 11f
        gravity = Gravity.CENTER
        setTextColor(muted)
        setOnClickListener { action() }
    }

    private fun sectionTitle(title: String, subtitle: String): View {
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL; setPadding(0, 4, 0, 10) }
        row.addView(label(title, 14f, white, true), LinearLayout.LayoutParams(0, -2, 1f))
        row.addView(label(subtitle, 9f, muted, true))
        return row
    }

    private fun addToolTile(parent: GridLayout, symbol: String, title: String, desc: String, action: () -> Unit) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(14, 15, 12, 15)
            background = rounded(panel, 16)
            setOnClickListener { action() }
        }
        card.addView(label(symbol, 24f, cyan, true))
        card.addView(label(title, 14f, white, true).apply { setPadding(0, 7, 0, 3) })
        card.addView(label(desc, 10f, muted, false))
        val params = GridLayout.LayoutParams().apply {
            width = 0
            height = dp(122)
            columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
            setMargins(dp(4), dp(4), dp(4), dp(4))
        }
        parent.addView(card, params)
    }

    private fun toolButton(title: String, subtitle: String, action: () -> Unit) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(15, 13, 15, 13)
            background = rounded(panel, 14)
            setOnClickListener { action() }
        }
        card.addView(label(title, 13f, cyan, true))
        card.addView(label(subtitle, 11f, muted, false).apply { setPadding(0, 4, 0, 0) })
        content.addView(card, matchWrap(0, 9))
    }

    private fun resultPanel() {
        output = label("Results will appear here.", 13f, white, false)
        output.setPadding(15, 15, 15, 15)
        output.background = rounded(panel, 14)
        content.addView(output, matchWrap(0, 12))
    }

    private fun showResult(title: String, message: String) {
        runOnUiThread {
            if (!::output.isInitialized) resultPanel()
            output.text = "$title\n\n$message"
        }
    }

    private fun label(text: String, size: Float, color: Int, bold: Boolean): TextView =
        TextView(this).apply {
            this.text = text
            textSize = size
            setTextColor(color)
            if (bold) typeface = Typeface.DEFAULT_BOLD
        }

    private fun rounded(color: Int, radius: Int): GradientDrawable =
        GradientDrawable().apply { setColor(color); cornerRadius = dp(radius).toFloat() }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private fun matchWrap(top: Int = 0, bottom: Int = 0) =
        LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
            topMargin = dp(top); bottomMargin = dp(bottom)
        }

    private fun runDns() {
        val host = target.text.toString().trim().removePrefix("https://").removePrefix("http://").substringBefore("/")
        if (host.isBlank() || host.contains(" ")) { showResult("DNS LOOKUP", "একটি সঠিক domain লিখুন।"); return }
        showResult("DNS LOOKUP", "Resolving $host …")
        thread {
            try {
                val addresses = InetAddress.getAllByName(host).joinToString("\n") { it.hostAddress ?: "" }
                showResult("DNS LOOKUP", "Target: $host\n\n$addresses")
            } catch (e: Exception) { showResult("DNS LOOKUP", "Lookup failed: ${e.message}") }
        }
    }

    private fun runHttpsCheck() {
        var raw = target.text.toString().trim()
        if (raw.isBlank()) { showResult("HTTPS CHECK", "নিজের website URL লিখুন।"); return }
        if (!raw.startsWith("https://")) raw = "https://$raw"
        showResult("HTTPS CHECK", "Connecting …")
        thread {
            try {
                val conn = (URL(raw).openConnection() as HttpsURLConnection).apply {
                    requestMethod = "GET"; connectTimeout = 7000; readTimeout = 7000
                    instanceFollowRedirects = true
                }
                conn.connect()
                val result = "HTTPS: Connected\nHTTP status: ${conn.responseCode}\nTLS cipher: ${conn.cipherSuite}\n\nSecurity headers:\n" +
                    listOf("Strict-Transport-Security", "Content-Security-Policy", "X-Content-Type-Options",
                        "X-Frame-Options", "Referrer-Policy").joinToString("\n") { "$it: ${conn.getHeaderField(it) ?: "Not found"}" }
                conn.disconnect()
                showResult("HTTPS CHECK", result)
            } catch (e: Exception) { showResult("HTTPS CHECK", "Check failed: ${e.message}") }
        }
    }

    private fun runPrivatePortCheck() {
        val host = target.text.toString().trim()
        if (!isPrivateIpv4(host)) {
            showResult("NETWORK CHECK", "শুধু private IPv4 address (যেমন 192.168.1.10) গ্রহণ করা হয়। নিজের নেটওয়ার্কে অনুমতি নিয়ে ব্যবহার করুন।")
            return
        }
        showResult("NETWORK CHECK", "Checking limited common ports on $host …")
        thread {
            val ports = listOf(22, 53, 80, 443, 445, 8080, 8443)
            val found = mutableListOf<Int>()
            for (port in ports) {
                try { Socket().use { it.connect(java.net.InetSocketAddress(host, port), 500) }; found.add(port) }
                catch (_: Exception) {}
            }
            showResult("NETWORK CHECK", "Target: $host\nChecked ports: ${ports.joinToString()}\nReachable: " +
                if (found.isEmpty()) "No response" else found.joinToString())
        }
    }

    private fun isPrivateIpv4(ip: String): Boolean {
        val parts = ip.split(".")
        if (parts.size != 4 || parts.any { it.toIntOrNull() == null }) return false
        val n = parts.map { it.toInt() }
        if (n.any { it !in 0..255 }) return false
        return n[0] == 10 || (n[0] == 172 && n[1] in 16..31) || (n[0] == 192 && n[1] == 168)
    }
}
