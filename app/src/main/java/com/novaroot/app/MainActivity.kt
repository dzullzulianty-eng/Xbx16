package com.novaroot.app

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.os.Build
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import java.util.concurrent.Executors

class MainActivity : Activity() {
    private val executor = Executors.newSingleThreadExecutor()
    private val catalogUrl =
        "https://raw.githubusercontent.com/dzullzulianty-eng/Xbx16/main/catalog/devices.json"
    private val magiskGuideUrl = "https://topjohnwu.github.io/Magisk/install.html"

    private lateinit var brandSpinner: Spinner
    private lateinit var regionSpinner: Spinner
    private lateinit var modelInput: EditText
    private lateinit var codenameInput: EditText
    private lateinit var buildInput: EditText
    private lateinit var searchButton: Button
    private lateinit var statusText: TextView
    private lateinit var resultContainer: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        renderScreen()
    }

    private fun renderScreen() {
        val scroll = ScrollView(this).apply {
            setBackgroundColor(Color.rgb(245, 247, 251))
            isFillViewport = true
        }
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(28))
        }
        scroll.addView(page)

        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(22), dp(20), dp(22))
            background = rounded(Color.rgb(17, 29, 57), 24)
        }
        hero.addView(label("NOVAROOT  •  ONLINE DEVICE CHECK", 11, Color.rgb(164, 195, 255), true))
        hero.addView(label("Temukan firmware yang tepat.", 25, Color.WHITE, true), marginParams(top = 10))
        hero.addView(label(
            "Pencocokan perangkat dan build sebelum menyiapkan root. Koneksi internet diperlukan.",
            14, Color.rgb(218, 226, 242), false
        ), marginParams(top = 6))
        page.addView(hero, marginParams(bottom = 16))

        val form = card()
        form.addView(label("Informasi perangkat", 19, Color.rgb(24, 35, 58), true))
        form.addView(label(
            "Isi nilai persis seperti di Setelan > Tentang ponsel. Nilai otomatis hanya petunjuk dan harus diperiksa.",
            13, Color.rgb(91, 105, 128), false
        ), marginParams(top = 6, bottom = 14))

        form.addView(fieldLabel("Merek"))
        brandSpinner = spinner(listOf(
            "Xiaomi", "Samsung", "Google", "Motorola", "OnePlus",
            "OPPO", "vivo", "realme", "ASUS", "Lainnya"
        ))
        form.addView(brandSpinner, marginParams(bottom = 10))

        form.addView(fieldLabel("Nomor model"))
        modelInput = input(Build.MODEL.orEmpty(), "Contoh: 21121119SG / nomor model lengkap")
        form.addView(modelInput, marginParams(bottom = 10))

        form.addView(fieldLabel("Codename perangkat"))
        codenameInput = input(Build.DEVICE.orEmpty(), "Contoh: codename perangkat")
        form.addView(codenameInput, marginParams(bottom = 10))

        form.addView(fieldLabel("Wilayah firmware"))
        regionSpinner = spinner(listOf(
            "Pilih wilayah", "Global", "Indonesia", "EEA", "India",
            "China", "Russia", "Turkey", "Taiwan", "Japan", "Lainnya"
        ))
        form.addView(regionSpinner, marginParams(bottom = 10))

        form.addView(fieldLabel("Nomor build lengkap"))
        buildInput = input(Build.DISPLAY.orEmpty(), "Nomor build lengkap dari Tentang ponsel")
        form.addView(buildInput, marginParams(bottom = 14))

        searchButton = Button(this).apply {
            text = "CARI KECOCOKAN ONLINE"
            isAllCaps = false
            textSize = 14f
            setTextColor(Color.WHITE)
            setPadding(dp(16), dp(12), dp(16), dp(12))
            background = rounded(Color.rgb(37, 99, 235), 14)
            setOnClickListener { searchCatalog() }
        }
        form.addView(searchButton, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ))
        page.addView(form, marginParams(bottom = 16))

        val resultCard = card()
        resultCard.addView(label("Hasil pencarian", 19, Color.rgb(24, 35, 58), true))
        statusText = label(
            "Belum ada pencarian. Hubungkan internet lalu periksa data perangkat.",
            14, Color.rgb(91, 105, 128), false
        )
        resultCard.addView(statusText, marginParams(top = 10))
        resultContainer = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        resultCard.addView(resultContainer)
        page.addView(resultCard, marginParams(bottom = 16))

        val safety = card()
        safety.addView(label("Penting sebelum melakukan root", 17, Color.rgb(24, 35, 58), true))
        safety.addView(label(
            "NovaRoot tahap awal hanya memeriksa katalog dan membuka sumber resmi. Aplikasi belum membuka bootloader, mem-patch image, atau melakukan flashing otomatis. Jangan flash firmware dari model, wilayah, atau nomor build yang berbeda.",
            13, Color.rgb(76, 89, 112), false
        ), marginParams(top = 8))
        safety.addView(actionButton("BACA PANDUAN RESMI MAGISK", Color.rgb(235, 241, 255)) {
            openExternal(magiskGuideUrl)
        }, marginParams(top = 12))
        page.addView(safety)
        setContentView(scroll)
    }

    private fun searchCatalog() {
        val brand = brandSpinner.selectedItem.toString()
        val model = modelInput.text.toString().trim()
        val codename = codenameInput.text.toString().trim()
        val region = regionSpinner.selectedItem.toString()
        val build = buildInput.text.toString().trim()

        if (model.isBlank() || codename.isBlank() || build.isBlank() || region == "Pilih wilayah") {
            Toast.makeText(this, "Lengkapi nomor model, codename, wilayah, dan nomor build.", Toast.LENGTH_LONG).show()
            return
        }

        searchButton.isEnabled = false
        searchButton.alpha = 0.65f
        statusText.text = "Menghubungi katalog NovaRoot melalui HTTPS…"
        resultContainer.removeAllViews()

        executor.execute {
            try {
                val catalog = downloadCatalog()
                if (catalog.optInt("schemaVersion", -1) != 1) {
                    throw IllegalStateException("Versi format katalog tidak didukung.")
                }
                val devices = catalog.optJSONArray("devices") ?: JSONArray()
                val device = findDevice(devices, brand, model, codename)
                runOnUiThread {
                    searchButton.isEnabled = true
                    searchButton.alpha = 1f
                    if (device == null) showNotFound() else showDeviceResult(device, region, build)
                }
            } catch (error: Exception) {
                runOnUiThread {
                    searchButton.isEnabled = true
                    searchButton.alpha = 1f
                    statusText.text = "Katalog online tidak dapat dibaca. Periksa koneksi lalu coba lagi."
                    addResultText("Detail: ${error.message ?: "koneksi gagal"}", Color.rgb(180, 55, 55))
                }
            }
        }
    }

    private fun downloadCatalog(): JSONObject {
        val connection = (URL(catalogUrl).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 15000
            readTimeout = 15000
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "NovaRoot-Android/0.1")
            instanceFollowRedirects = true
        }
        try {
            val code = connection.responseCode
            if (code !in 200..299) throw IllegalStateException("Server katalog merespons HTTP $code")
            val body = connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            if (body.length > 2_000_000) throw IllegalStateException("Ukuran katalog melewati batas keamanan.")
            return JSONObject(body)
        } finally {
            connection.disconnect()
        }
    }

    private fun findDevice(devices: JSONArray, brand: String, model: String, codename: String): JSONObject? {
        for (index in 0 until devices.length()) {
            val item = devices.optJSONObject(index) ?: continue
            if (!item.optString("brand").equals(brand, ignoreCase = true)) continue
            if (!item.optString("codename").equals(codename, ignoreCase = true)) continue
            val models = item.optJSONArray("modelNumbers") ?: JSONArray()
            val exactModel = (0 until models.length()).any { position ->
                models.optString(position).equals(model, ignoreCase = true)
            }
            if (exactModel) return item
        }
        return null
    }

    private fun showNotFound() {
        statusText.text = "Tidak ditemukan kecocokan perangkat yang persis."
        addResultText(
            "Katalog belum mengenali kombinasi merek, nomor model, dan codename ini. Jangan memilih firmware dari perangkat yang hanya namanya mirip. Data baru harus diverifikasi sebelum ditambahkan.",
            Color.rgb(180, 75, 55)
        )
    }

    private fun showDeviceResult(device: JSONObject, region: String, build: String) {
        val identityVerified = device.optString("identityStatus").equals("verified", ignoreCase = true)
        val builds = device.optJSONArray("builds") ?: JSONArray()
        val match = if (identityVerified) findVerifiedBuild(builds, region, build) else null

        if (match == null) {
            statusText.text = if (identityVerified) {
                "Perangkat dikenali, tetapi belum ada firmware terverifikasi untuk build ini."
            } else {
                "Catatan perangkat ditemukan, tetapi identitasnya masih berstatus referensi."
            }
            addResultText(
                "Perangkat: ${device.optString("marketingName", "Nama belum tersedia")}\n" +
                    "Codename: ${device.optString("codename")}\n" +
                    "Nomor model: ${modelInput.text.toString().trim()}\n" +
                    "Wilayah: $region\nBuild: $build\n\n" +
                    "Katalog belum memiliki entri yang lolos pemeriksaan. NovaRoot sengaja tidak menyarankan paket generik.",
                Color.rgb(145, 93, 20)
            )
            val note = device.optString("note")
            if (note.isNotBlank()) addResultText(note, Color.rgb(91, 105, 128))
            return
        }

        statusText.text = "Kecocokan terverifikasi ditemukan di katalog."
        addResultText(
            "Perangkat: ${device.optString("marketingName")}\n" +
                "Build: ${match.optString("buildCode")}\n" +
                "Android: ${match.optString("androidVersion")}\n" +
                "Paket: ${match.optString("packageType")}\n" +
                "Image target: ${match.optString("partition")}.img\n" +
                "SHA-256: ${match.optString("sha256")}\n" +
                "Ditinjau: ${match.optString("reviewedAt")}",
            Color.rgb(24, 115, 75)
        )

        val sourceUrl = match.optString("sourceUrl")
        val downloadUrl = match.optString("downloadUrl")
        if (isHttps(sourceUrl)) {
            resultContainer.addView(actionButton("BUKA SUMBER VERIFIKASI", Color.rgb(235, 241, 255)) {
                openExternal(sourceUrl)
            }, marginParams(top = 8))
        }
        if (isHttps(downloadUrl)) {
            resultContainer.addView(actionButton("BUKA PAKET FIRMWARE", Color.rgb(235, 241, 255)) {
                openExternal(downloadUrl)
            }, marginParams(top = 8))
        }
        addResultText(
            "Cocokkan kembali nomor build dan bandingkan SHA-256 file secara terpisah. NovaRoot 0.1.0 belum menghitung hash file otomatis. Patch image di perangkat yang akan di-root; jangan memakai patched image dari orang lain.",
            Color.rgb(91, 105, 128)
        )
    }

    private fun findVerifiedBuild(builds: JSONArray, region: String, build: String): JSONObject? {
        for (index in 0 until builds.length()) {
            val item = builds.optJSONObject(index) ?: continue
            if (!item.optBoolean("verified", false)) continue
            if (!item.optString("buildCode").equals(build, ignoreCase = true)) continue
            if (!item.optString("region").equals(region, ignoreCase = true)) continue
            if (!isHttps(item.optString("sourceUrl")) || !isHttps(item.optString("downloadUrl"))) continue
            val partition = item.optString("partition").lowercase(Locale.ROOT)
            if (partition !in setOf("boot", "init_boot", "vendor_boot", "recovery")) continue
            if (!item.optString("sha256").matches(Regex("[A-Fa-f0-9]{64}"))) continue
            if (item.optString("reviewedAt").isBlank()) continue
            return item
        }
        return null
    }

    private fun isHttps(value: String): Boolean = value.startsWith("https://", ignoreCase = true)

    private fun addResultText(message: String, color: Int) {
        resultContainer.addView(label(message, 13, color, false), marginParams(top = 8))
    }

    private fun actionButton(title: String, backgroundColor: Int, action: () -> Unit): Button {
        return Button(this).apply {
            text = title
            isAllCaps = false
            textSize = 13f
            setTextColor(Color.rgb(29, 78, 216))
            background = rounded(backgroundColor, 12)
            setOnClickListener { action() }
        }
    }

    private fun openExternal(url: String) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (_: Exception) {
            Toast.makeText(this, "Tidak ada aplikasi untuk membuka tautan.", Toast.LENGTH_LONG).show()
        }
    }

    private fun card(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(17), dp(17), dp(17), dp(17))
        background = rounded(Color.WHITE, 20, Color.rgb(229, 234, 243))
    }

    private fun spinner(values: List<String>): Spinner = Spinner(this).apply {
        adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_item, values).also {
            it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
        background = rounded(Color.rgb(248, 250, 253), 12, Color.rgb(222, 228, 238))
    }

    private fun input(value: String, hintText: String): EditText = EditText(this).apply {
        setText(value)
        hint = hintText
        textSize = 14f
        setSingleLine(true)
        setTextColor(Color.rgb(29, 41, 63))
        setHintTextColor(Color.rgb(139, 150, 169))
        setPadding(dp(13), dp(11), dp(13), dp(11))
        background = rounded(Color.rgb(248, 250, 253), 12, Color.rgb(222, 228, 238))
    }

    private fun fieldLabel(value: String): TextView = label(value, 13, Color.rgb(48, 61, 84), true).apply {
        setPadding(0, dp(2), 0, dp(5))
    }

    private fun label(value: String, size: Int, color: Int, bold: Boolean): TextView =
        TextView(this).apply {
            text = value
            textSize = size.toFloat()
            setTextColor(color)
            if (bold) typeface = Typeface.DEFAULT_BOLD
            setLineSpacing(dp(2).toFloat(), 1.05f)
        }

    private fun rounded(color: Int, radius: Int, strokeColor: Int? = null): GradientDrawable =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
            if (strokeColor != null) setStroke(dp(1), strokeColor)
        }

    private fun marginParams(top: Int = 0, bottom: Int = 0): LinearLayout.LayoutParams =
        LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            topMargin = dp(top)
            bottomMargin = dp(bottom)
        }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    override fun onDestroy() {
        executor.shutdownNow()
        super.onDestroy()
    }
}
