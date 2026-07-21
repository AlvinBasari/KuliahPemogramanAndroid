package com.mercusuar.alvinbasari.result;

import android.app.DownloadManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.mercusuar.alvinbasari.R;

public class ResultActivity extends AppCompatActivity {

    public static final String EXTRA_IS_SUCCESS = "is_success";
    public static final String EXTRA_MESSAGE = "message";
    public static final String EXTRA_PDF_URL = "pdf_url";

    private String pdfUrl;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);

        ImageView ivStatusIcon = findViewById(R.id.iv_status_icon);
        TextView tvStatusTitle = findViewById(R.id.tv_status_title);
        TextView tvStatusMessage = findViewById(R.id.tv_status_message);
        Button btnViewPdf = findViewById(R.id.btn_view_pdf);
        Button btnDownloadAgain = findViewById(R.id.btn_download_again);
        Button btnBack = findViewById(R.id.btn_back);

        Intent intent = getIntent();
        boolean isSuccess = intent.getBooleanExtra(EXTRA_IS_SUCCESS, false);
        String message = intent.getStringExtra(EXTRA_MESSAGE);
        pdfUrl = intent.getStringExtra(EXTRA_PDF_URL);

        if (isSuccess) {
            ivStatusIcon.setImageResource(R.drawable.ic_success); // Anda perlu membuat drawable ini
            ivStatusIcon.setColorFilter(ContextCompat.getColor(this, android.R.color.holo_green_dark));
            tvStatusTitle.setText("Pembuatan Berhasil");
            tvStatusMessage.setText(message);
            
            if (pdfUrl != null && !pdfUrl.isEmpty()) {
                btnViewPdf.setVisibility(View.VISIBLE);
                btnDownloadAgain.setVisibility(View.VISIBLE);
                // Coba buka PDF secara otomatis
                viewPdf(pdfUrl);
            } else {
                btnViewPdf.setVisibility(View.GONE);
                btnDownloadAgain.setVisibility(View.GONE);
            }
        } else {
            ivStatusIcon.setImageResource(R.drawable.ic_cancel); // ic_cancel sudah ada
            ivStatusIcon.setColorFilter(ContextCompat.getColor(this, android.R.color.holo_red_dark));
            tvStatusTitle.setText("Pembuatan Gagal");
            tvStatusMessage.setText(message);
            btnViewPdf.setVisibility(View.GONE);
            btnDownloadAgain.setVisibility(View.GONE);
        }

        btnViewPdf.setOnClickListener(v -> {
            if (pdfUrl != null && !pdfUrl.isEmpty()) {
                viewPdf(pdfUrl);
            }
        });

        btnDownloadAgain.setOnClickListener(v -> {
            if (pdfUrl != null && !pdfUrl.isEmpty()) {
                downloadPdf(pdfUrl, "surat_gugatan_" + System.currentTimeMillis() + ".pdf");
            }
        });

        btnBack.setOnClickListener(v -> finish());
    }

    private void viewPdf(String url) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(Uri.parse(url), "application/pdf");
            intent.addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY);
            Intent chooser = Intent.createChooser(intent, "Buka dengan");
            startActivity(chooser);
        } catch (Exception e) {
            Toast.makeText(this, "Tidak ada aplikasi untuk membuka PDF.", Toast.LENGTH_SHORT).show();
        }
    }

    private void downloadPdf(String url, String filename) {
        DownloadManager downloadManager = (DownloadManager) getSystemService(Context.DOWNLOAD_SERVICE);
        if (downloadManager == null) {
            Toast.makeText(this, "Layanan unduhan tidak tersedia.", Toast.LENGTH_SHORT).show();
            return;
        }

        Uri uri = Uri.parse(url);
        DownloadManager.Request request = new DownloadManager.Request(uri);
        request.setTitle(filename)
                .setDescription("Mengunduh surat gugatan")
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, filename)
                .setAllowedOverMetered(true)
                .setAllowedOverRoaming(true);

        try {
            downloadManager.enqueue(request);
            Toast.makeText(this, "Pengunduhan dimulai...", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "Gagal memulai unduhan: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
}
