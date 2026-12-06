package com.hakkuh.kagimaps

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.webkit.GeolocationPermissions
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import android.widget.ImageView
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

class MainActivity : ComponentActivity() {

    private lateinit var webView: WebView
    private lateinit var splashView: View

    private var pendingGeo: GeolocationPermissions.Callback? = null
    private var pendingGeoOrigin: String? = null

    private val splashHandler = Handler(Looper.getMainLooper())
    private var minimumSplashTimeElapsed = false
    private var pageReady = false
    private var splashDismissed = false

    private val locationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
            val granted = permissions.values.any { it }
            pendingGeo?.invoke(pendingGeoOrigin, granted, false)
            pendingGeo = null
            pendingGeoOrigin = null
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Keep the app immersive while the splash and map are displayed.
        WindowCompat.setDecorFitsSystemWindows(window, false)
        hideSystemBars()

        webView = WebView(this)
        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            databaseEnabled = true
            loadsImagesAutomatically = true
            javaScriptCanOpenWindowsAutomatically = true
            setGeolocationEnabled(true)
        }

        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                val uri = request.url
                return if (
                    uri.scheme == "https" &&
                    uri.host?.let { it == "kagi.com" || it.endsWith(".kagi.com") } == true
                ) {
                    false
                } else if (uri.scheme == "http" || uri.scheme == "https") {
                    startActivity(Intent(Intent.ACTION_VIEW, uri))
                    true
                } else {
                    true
                }
            }

            override fun onPageFinished(view: WebView, url: String?) {
                super.onPageFinished(view, url)
                pageReady = true
                dismissSplashIfReady()
            }
        }

        webView.webChromeClient = object : WebChromeClient() {
            override fun onGeolocationPermissionsShowPrompt(
                origin: String,
                callback: GeolocationPermissions.Callback
            ) {
                if (Uri.parse(origin).host != "kagi.com") {
                    callback.invoke(origin, false, false)
                    return
                }

                val fine = ContextCompat.checkSelfPermission(
                    this@MainActivity, Manifest.permission.ACCESS_FINE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
                val coarse = ContextCompat.checkSelfPermission(
                    this@MainActivity, Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED

                if (fine || coarse) {
                    callback.invoke(origin, true, false)
                } else {
                    pendingGeo = callback
                    pendingGeoOrigin = origin
                    locationPermissionLauncher.launch(
                        arrayOf(
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        )
                    )
                }
            }
        }

        val root = FrameLayout(this).apply {
            setBackgroundColor(Color.rgb(8, 9, 13))
        }
        root.addView(
            webView,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        )

        // Native fullscreen splash: centred artwork on the same near-black background.
        splashView = FrameLayout(this).apply {
            setBackgroundColor(Color.rgb(8, 9, 13))
            val logo = ImageView(this@MainActivity).apply {
                setImageResource(R.drawable.kagi_maps_splash)
                scaleType = ImageView.ScaleType.FIT_CENTER
                contentDescription = "Kagi Maps"
            }
            val logoSize = (resources.displayMetrics.widthPixels * 0.78f).toInt()
            addView(
                logo,
                FrameLayout.LayoutParams(logoSize, logoSize, Gravity.CENTER)
            )
        }
        root.addView(
            splashView,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        )
        setContentView(root)

        // Hold the splash for at least 2.5 seconds, and until the map has rendered.
        if (savedInstanceState == null) {
            webView.loadUrl("https://kagi.com/maps")
        } else {
            webView.restoreState(savedInstanceState)
        }
        splashHandler.postDelayed({
            minimumSplashTimeElapsed = true
            dismissSplashIfReady()
        }, 2_500L)

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (webView.canGoBack()) webView.goBack() else finish()
            }
        })
    }

    private fun dismissSplashIfReady() {
        if (!minimumSplashTimeElapsed || !pageReady || splashDismissed || isFinishing) return
        splashDismissed = true
        splashView.animate()
            .alpha(0f)
            .setDuration(300L)
            .withEndAction {
                (splashView.parent as? FrameLayout)?.removeView(splashView)
            }
            .start()
    }

    private fun hideSystemBars() {
        WindowInsetsControllerCompat(window, window.decorView).apply {
            hide(WindowInsetsCompat.Type.systemBars())
            systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideSystemBars()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        webView.saveState(outState)
        super.onSaveInstanceState(outState)
    }

    override fun onDestroy() {
        splashHandler.removeCallbacksAndMessages(null)
        webView.destroy()
        super.onDestroy()
    }
}
