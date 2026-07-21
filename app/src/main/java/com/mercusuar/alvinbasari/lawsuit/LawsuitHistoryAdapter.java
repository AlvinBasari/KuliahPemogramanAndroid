package com.mercusuar.alvinbasari.lawsuit;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;
import com.mercusuar.alvinbasari.R;
import com.mercusuar.alvinbasari.lawsuit.data.LawsuitHistoryItem;

import java.util.ArrayList;
import java.util.List;

public class LawsuitHistoryAdapter extends RecyclerView.Adapter<LawsuitHistoryAdapter.HistoryViewHolder> {

    private List<LawsuitHistoryItem> items = new ArrayList<>();

    public void setItems(List<LawsuitHistoryItem> items) {
        this.items = items;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public HistoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_lawsuit_history, parent, false);
        return new HistoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HistoryViewHolder holder, int position) {
        LawsuitHistoryItem item = items.get(position);
        holder.bind(item);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class HistoryViewHolder extends RecyclerView.ViewHolder {
        private final TextView title;
        private final TextView id;
        private final Chip status;
        private final TextView date;

        private final android.widget.ImageButton btnDownload;

        HistoryViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.text_view_title);
            id = itemView.findViewById(R.id.text_view_id);
            status = itemView.findViewById(R.id.chip_status);
            date = itemView.findViewById(R.id.text_view_date);
            btnDownload = itemView.findViewById(R.id.btn_download);
        }



        private String getStatusLabel(String status) {
            if (status == null) return "Unknown";
            switch (status.toLowerCase()) {
                case "pending": return "Menunggu";
                case "in_progress": return "Dalam Proses";
                case "verified": 
                case "selesai": return "Terverifikasi";
                case "rejected": return "Ditolak";
                default: return status;
            }
        }

        private void setupStatusChip(Chip chip, String status) {
            if (status == null) status = "";
            int colorResId;
            switch (status.toLowerCase()) {
                case "verified":
                case "selesai":
                    colorResId = android.R.color.holo_green_dark;
                    break;
                case "rejected":
                    colorResId = android.R.color.holo_red_dark;
                    break;
                case "in_progress":
                    colorResId = android.R.color.holo_blue_dark;
                    break;
                default: // pending
                    colorResId = android.R.color.holo_orange_dark;
                    break;
            }
            chip.setChipBackgroundColorResource(colorResId);
            chip.setTextColor(chip.getContext().getResources().getColor(android.R.color.white));
        }

        void bind(LawsuitHistoryItem item) {
            title.setText(item.getTitle());
            id.setText("ID: " + item.getId());
            
            String statusValue = item.getStatus();
            status.setText(getStatusLabel(statusValue));
            setupStatusChip(status, statusValue);
            
            // Show rejection reason on click
            if ("rejected".equalsIgnoreCase(statusValue) || "ditolak".equalsIgnoreCase(statusValue)) {
                status.setClickable(true);
                status.setFocusable(true);
                status.setOnClickListener(v -> {
                    new android.app.AlertDialog.Builder(v.getContext())
                        .setTitle("Alasan Penolakan")
                        .setMessage(item.getAdminNotes() != null && !item.getAdminNotes().isEmpty() ? item.getAdminNotes() : "Tidak ada catatan dari admin.")
                        .setPositiveButton("Tutup", null)
                        .show();
                });
            } else {
                status.setClickable(false);
                status.setOnClickListener(null);
            }
            
            date.setText(item.getCreatedAt()); 
            
            if ("verified".equalsIgnoreCase(statusValue) || "selesai".equalsIgnoreCase(statusValue)) {
                btnDownload.setVisibility(View.VISIBLE);
                btnDownload.setOnClickListener(v -> {
                    String url = item.getPdfFile();
                    if (url != null && !url.isEmpty()) {
                        try {
                            android.content.Intent intent = new android.content.Intent(android.content.Intent.ACTION_VIEW);
                            intent.setDataAndType(android.net.Uri.parse(url), "application/pdf");
                            intent.addFlags(android.content.Intent.FLAG_ACTIVITY_NO_HISTORY);
                            android.content.Intent chooser = android.content.Intent.createChooser(intent, "Buka dengan");
                            v.getContext().startActivity(chooser);
                        } catch (Exception e) {
                            android.widget.Toast.makeText(v.getContext(), "Tidak ada aplikasi untuk membuka PDF.", android.widget.Toast.LENGTH_SHORT).show();
                        }
                    } else {
                         android.widget.Toast.makeText(v.getContext(), "URL PDF tidak ditemukan.", android.widget.Toast.LENGTH_SHORT).show();
                    }
                });
            } else {
                btnDownload.setVisibility(View.GONE);
            }
        }
    }
}
