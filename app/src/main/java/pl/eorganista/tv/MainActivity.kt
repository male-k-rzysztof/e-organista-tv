package pl.eorganista.tv

import android.annotation.SuppressLint
import android.content.Context
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.KeyEvent
import android.view.View
import android.view.WindowManager
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

/**
 * Główny ekran odbiornika E-ORGANISTA na Android TV.
 * - Utrzymuje ekran stale włączony (FLAG_KEEP_SCREEN_ON).
 * - Ukrywa paski systemowe (tryb pełnoekranowy / kiosk).
 * - Zapamiętuje adres serwera i kod pokoju w SharedPreferences.
 * - Obsługuje pilota TV (przycisk MENU lub dwukrotne Wstecz otwiera ustawienia).
 */
class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private lateinit var settingsPanel: LinearLayout
    private lateinit var statusOverlay: TextView
    private lateinit var inputServerUrl: EditText
    private lateinit var inputRoomCode: EditText
    private lateinit var checkAutostart: CheckBox
    private lateinit var btnConnect: Button
    private lateinit var btnCloseSettings: Button

    private val handler = Handler(Looper.getMainLooper())
    private var lastBackPressTime = 0L

    companion object {
        const val PREFS_NAME = "eorganista_tv_prefs"
        const val KEY_SERVER_URL = "server_url"
        const val KEY_ROOM_CODE = "room_code"
        const val KEY_AUTOSTART = "autostart_on_boot"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Nigdy nie wygaszaj ekranu telewizora podczas liturgii
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        setContentView(R.layout.activity_main)
        enableFullscreen()

        webView = findViewById(R.id.tv_webview)
        settingsPanel = findViewById(R.id.settings_panel)
        statusOverlay = findViewById(R.id.tv_status_overlay)
        inputServerUrl = findViewById(R.id.input_server_url)
        inputRoomCode = findViewById(R.id.input_room_code)
        checkAutostart = findViewById(R.id.check_autostart)
        btnConnect = findViewById(R.id.btn_connect)
        btnCloseSettings = findViewById(R.id.btn_close_settings)

        configureWebView()
        loadSavedSettingsAndStart()

        btnConnect.setOnClickListener {
            saveSettingsAndConnect()
        }

        btnCloseSettings.setOnClickListener {
            settingsPanel.visibility = View.GONE
            webView.requestFocus()
        }
    }

    private fun enableFullscreen() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.hide(WindowInsetsCompat.Type.systemBars())
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun configureWebView() {
        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            cacheMode = WebSettings.LOAD_DEFAULT
            mediaPlaybackRequiresUserGesture = false
            useWideViewPort = true
            loadWithOverviewMode = true
        }
        webView.isVerticalScrollBarEnabled = false
        webView.isHorizontalScrollBarEnabled = false

        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                statusOverlay.visibility = View.GONE
            }

            override fun onReceivedError(
                view: WebView?,
                request: WebResourceRequest?,
                error: WebResourceError?
            ) {
                super.onReceivedError(view, request, error)
                if (request?.isForMainFrame == true) {
                    statusOverlay.text = "Brak połączenia z serwerem. Ponawiam za 5 s...\n(Naciśnij MENU na pilocie, aby zmienić adres)"
                    statusOverlay.visibility = View.VISIBLE
                    handler.postDelayed({
                        if (settingsPanel.visibility != View.VISIBLE) {
                            view?.reload()
                        }
                    }, 5000)
                }
            }
        }
    }

    private fun loadSavedSettingsAndStart() {
        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val savedUrl = prefs.getString(KEY_SERVER_URL, "") ?: ""
        val savedRoom = prefs.getString(KEY_ROOM_CODE, "parafia") ?: "parafia"
        val autostart = prefs.getBoolean(KEY_AUTOSTART, true)

        inputServerUrl.setText(savedUrl)
        inputRoomCode.setText(savedRoom)
        checkAutostart.isChecked = autostart

        if (savedUrl.isBlank()) {
            showSettings()
        } else {
            openProjectorUrl(savedUrl, savedRoom)
        }
    }

    private fun saveSettingsAndConnect() {
        var url = inputServerUrl.text.toString().trim()
        val room = inputRoomCode.text.toString().trim().ifEmpty { "parafia" }

        if (url.isEmpty()) {
            inputServerUrl.error = "Wpisz adres serwera, np. https://twojadomena.pl"
            return
        }
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            url = "https://$url"
        }

        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putString(KEY_SERVER_URL, url)
            .putString(KEY_ROOM_CODE, room)
            .putBoolean(KEY_AUTOSTART, checkAutostart.isChecked)
            .apply()

        settingsPanel.visibility = View.GONE
        openProjectorUrl(url, room)
    }

    private fun openProjectorUrl(baseUrl: String, room: String) {
        val cleanBase = baseUrl.trimEnd('/')
        val target = if (cleanBase.endsWith("projector.html")) {
            "$cleanBase?room=$room&tv=1"
        } else {
            "$cleanBase/projector.html?room=$room&tv=1"
        }

        statusOverlay.text = "Łączenie z rzutnikiem ($room)..."
        statusOverlay.visibility = View.VISIBLE
        webView.loadUrl(target)
    }

    private fun showSettings() {
        settingsPanel.visibility = View.VISIBLE
        inputServerUrl.requestFocus()
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_MENU || keyCode == KeyEvent.KEYCODE_SETTINGS) {
            if (settingsPanel.visibility == View.VISIBLE) {
                settingsPanel.visibility = View.GONE
            } else {
                showSettings()
            }
            return true
        }

        if (keyCode == KeyEvent.KEYCODE_BACK) {
            if (settingsPanel.visibility == View.VISIBLE) {
                settingsPanel.visibility = View.GONE
                return true
            }
            val now = System.currentTimeMillis()
            if (now - lastBackPressTime < 1500) {
                showSettings()
            } else {
                lastBackPressTime = now
                statusOverlay.text = "Naciśnij WSTECZ jeszcze raz, aby otworzyć ustawienia"
                statusOverlay.visibility = View.VISIBLE
                handler.postDelayed({ statusOverlay.visibility = View.GONE }, 2000)
            }
            return true
        }

        return super.onKeyDown(keyCode, event)
    }
}
