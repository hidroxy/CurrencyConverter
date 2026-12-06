/*
NOTE:
File ini adalah Adapter RecyclerView untuk menampilkan histori konversi.
Fungsinya:
- Menghubungkan data histori dengan tampilan item_history.xml
- Mengatur isi setiap item histori (mata uang, nominal, tanggal, catatan)
- Menyediakan tombol edit catatan pada setiap item histori
*/

package com.sk231.currencyconverter.adapter;

// inflate item histori
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

// recycler view
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

// resource dan model
import com.sk231.currencyconverter.R;
import com.sk231.currencyconverter.model.History;

// formatter
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Currency;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.HashMap;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.ViewHolder> {

    // interface listener untuk tombol edit catatan
    public interface OnHistoryEditClickListener {
        void onEdit(String historyId, History history);
    }

    // list data histori
    private final List<History> historyList;

    // listener edit
    private final OnHistoryEditClickListener listener;

    public HistoryAdapter(List<History> historyList,
                          OnHistoryEditClickListener listener) {
        this.historyList = historyList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // inflate layout item histori
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        History history = historyList.get(position);

        // tampilkan kode mata uang asal dan tujuan
        holder.txtCurrency.setText(
                history.fromCurrency + " → " + history.toCurrency
        );

        // tampilkan nominal dan hasil konversi
        holder.txtAmount.setText(
                formatCurrency(history.amount, history.fromCurrency)
                        + " → "
                        + formatCurrency(history.result, history.toCurrency)
        );

        // tampilkan tanggal konversi
        holder.txtDate.setText(
                formatTimestamp(history.timestamp)
        );

        // tampilkan catatan jika ada
        if (history.note != null && !history.note.trim().isEmpty()) {
            holder.txtNote.setText(history.note);
            holder.txtNote.setVisibility(View.VISIBLE);
        } else {
            holder.txtNote.setVisibility(View.GONE);
        }

        // aksi tombol edit catatan
        holder.btnEdit.setOnClickListener(v -> {
            if (listener != null && history.firebaseKey != null) {
                listener.onEdit(history.firebaseKey, history);
            }
        });
    }

    @Override
    public int getItemCount() {
        return historyList.size();
    }

    // ViewHolder untuk item histori
    static class ViewHolder extends RecyclerView.ViewHolder {

        TextView txtCurrency, txtAmount, txtDate, txtNote;
        ImageView btnEdit;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtCurrency = itemView.findViewById(R.id.txtCurrency);
            txtAmount = itemView.findViewById(R.id.txtAmount);
            txtDate = itemView.findViewById(R.id.txtDate);
            txtNote = itemView.findViewById(R.id.txtNote);
            btnEdit = itemView.findViewById(R.id.btnEdit);
        }
    }

    // format nominal mata uang
    private String formatCurrency(double value, String currencyCode) {
        try {
            Currency currency = Currency.getInstance(currencyCode);
            NumberFormat nf = NumberFormat.getNumberInstance(new Locale("id", "ID"));
            nf.setMinimumFractionDigits(2);
            nf.setMaximumFractionDigits(2);
            return currency.getSymbol() + " " + nf.format(value);
        } catch (Exception e) {
            return currencyCode + " " + String.format(Locale.US, "%.2f", value);
        }
    }

    // format timestamp menjadi tanggal dan jam
    private String formatTimestamp(long timestamp) {
        return new SimpleDateFormat(
                "dd MMM yyyy, HH:mm",
                new Locale("id", "ID")
        ).format(new Date(timestamp));
    }

}
