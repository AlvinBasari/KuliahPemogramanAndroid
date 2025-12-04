package com.mercusuar.alvinbasari;

import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.net.http.SslError;
import android.os.Bundle;
import android.view.View;
import android.webkit.SslErrorHandler;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class tampilanWeb extends AppCompatActivity {

    private WebView webView;
    private ProgressBar progressBar;
    // URL target utama
    private static final String TARGET_URL = "https://kuhap-ai.vercel.app/";
    // Hostname untuk validasi keamanan (agar tidak nyasar ke web lain)
    private static final String ALLOWED_HOST = "kuhap-ai.vercel.app";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_tampilan_web);

        // Inisialisasi View
        webView = findViewById(R.id.webview);
        progressBar = findViewById(R.id.progressBar);

        // Pengaturan Padding untuk EdgeToEdge (Status Bar & Nav Bar)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        setupWebViewSettings();
        setupWebViewClient();

        // Memuat URL
        if (savedInstanceState == null) {
            webView.loadUrl(TARGET_URL);
        }

        // Handle Tombol Back Hardware/Gesture
        setupBackPressed();
    }

    private void setupWebViewSettings() {
        WebSettings webSettings = webView.getSettings();

        // Wajib aktif untuk Vercel / Web Apps modern
        webSettings.setJavaScriptEnabled(true);
        webSettings.setDomStorageEnabled(true);

        // Optimasi Tampilan
        webSettings.setLoadWithOverviewMode(true);
        webSettings.setUseWideViewPort(true);
        webSettings.setBuiltInZoomControls(false);
        webSettings.setDisplayZoomControls(false);

        // KEAMANAN: Matikan akses file lokal (Penting untuk Play Store)
        webSettings.setAllowFileAccess(false);
        webSettings.setAllowContentAccess(false);

        // Cache (Opsional, agar lebih cepat saat dibuka ulang)
        webSettings.setCacheMode(WebSettings.LOAD_DEFAULT);
    }

    private void setupWebViewClient() {
        // WebChromeClient untuk menghandle Progress Bar
        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                if (newProgress == 100) {
                    progressBar.setVisibility(View.GONE);
                } else {
                    if (progressBar.getVisibility() == View.GONE) {
                        progressBar.setVisibility(View.VISIBLE);
                    }
                    progressBar.setProgress(newProgress);
                }
            }
        });

        // WebViewClient untuk menghandle Navigasi & SSL
        webView.setWebViewClient(new WebViewClient() {

            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                super.onPageStarted(view, url, favicon);
                progressBar.setVisibility(View.VISIBLE);
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                progressBar.setVisibility(View.GONE);
            }

            // KEAMANAN: Filter URL
            // Hanya buka link internal di WebView, sisanya lempar ke Browser/App luar
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                String url = request.getUrl().toString();
                String host = request.getUrl().getHost();

                // Jika domain sesuai (kuhap-ai.vercel.app), buka di dalam aplikasi
                if (host != null && host.contains(ALLOWED_HOST)) {
                    return false;
                }

                // Jika link eksternal (WhatsApp, Instagram, Link luar), buka Intent baru
                try {
                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                    startActivity(intent);
                } catch (Exception e) {
                    Toast.makeText(tampilanWeb.this, "Tidak dapat membuka link", Toast.LENGTH_SHORT).show();
                }
                return true;
            }

            // KEAMANAN: Handling SSL Error (Jangan pernah pakai handler.proceed() langsung!)
            @Override
            public void onReceivedSslError(WebView view, SslErrorHandler handler, SslError error) {
                final AlertDialog.Builder builder = new AlertDialog.Builder(tampilanWeb.this);
                builder.setMessage("Sertifikat keamanan situs ini tidak valid. Apakah Anda ingin melanjutkan?");
                builder.setPositiveButton("Lanjut", (dialog, which) -> handler.proceed());
                builder.setNegativeButton("Batal", (dialog, which) -> {
                    handler.cancel();
                    finish(); // Tutup aplikasi jika user menolak risiko
                });
                final AlertDialog dialog = builder.create();
                dialog.show();
            }
        });
    }

    private void setupBackPressed() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (webView.canGoBack()) {
                    webView.goBack();
                } else {
                    // Jika sudah di halaman awal, tutup aplikasi
                    finish();
                }
            }
        });
    }
}