/*
NOTE:
File ini adalah Activity untuk menampilkan histori konversi mata uang.
Fungsinya:
- Menampilkan daftar histori menggunakan RecyclerView
- Mengambil data histori dari Firebase Realtime Database
- Menghapus histori dengan gesture swipe
- Menyediakan fitur undo (batalkan hapus) dengan Snackbar
- Menghapus semua histori sekaligus
- Mengedit catatan (note) pada histori tertentu
*/

package com.sk231.currencyconverter;

// komponen grafis swipe
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.drawable.Drawable;

// activity
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

// material ui
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

// firebase
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

// adapter dan model
import com.sk231.currencyconverter.adapter.HistoryAdapter;
import com.sk231.currencyconverter.model.History;

import java.util.ArrayList;
import java.util.List;

public class HistoryActivity extends AppCompatActivity {

    // recycler untuk menampilkan list histori
    RecyclerView recyclerHistory;

    // teks ketika histori kosong
    TextView txtEmpty;

    // tombol hapus semua histori
    Button btnClearHistory;

    // adapter histori
    HistoryAdapter historyAdapter;
    List<History> historyList = new ArrayList<>();

    // referensi firebase
    DatabaseReference historyRef;

    // data sementara untuk undo hapus
    History deletedHistory;
    String deletedKey;
    int deletedPosition;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        // aktifkan tombol back di toolbar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // binding view
        recyclerHistory = findViewById(R.id.recyclerHistory);
        txtEmpty = findViewById(R.id.txtEmptyHistory);
        btnClearHistory = findViewById(R.id.btnClearHistory);

        // set layout recycler view
        recyclerHistory.setLayoutManager(new LinearLayoutManager(this));

        // inisialisasi firebase dari BuildConfig (local.properties)
        FirebaseDatabase firebaseDatabase = BuildConfig.FIREBASE_DATABASE_URL.isEmpty()
                ? FirebaseDatabase.getInstance()
                : FirebaseDatabase.getInstance(BuildConfig.FIREBASE_DATABASE_URL);
        historyRef = firebaseDatabase.getReference("history");

        // inisialisasi adapter histori
        historyAdapter = new HistoryAdapter(
                historyList,
                (historyId, history) -> showUpdateDialog(historyId, history)
        );
        recyclerHistory.setAdapter(historyAdapter);

        // pasang fitur swipe untuk hapus
        attachSwipeToDelete();

        // ambil data histori dari firebase
        historyRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                historyList.clear();

                // looping semua data histori
                for (DataSnapshot ds : snapshot.getChildren()) {
                    History h = ds.getValue(History.class);
                    if (h != null) {
                        h.firebaseKey = ds.getKey();
                        historyList.add(0, h);
                    }
                }

                historyAdapter.notifyDataSetChanged();

                // kondisi jika histori kosong / tidak
                if (historyList.isEmpty()) {
                    txtEmpty.setVisibility(View.VISIBLE);
                    recyclerHistory.setVisibility(View.GONE);
                    btnClearHistory.setVisibility(View.GONE);
                } else {
                    txtEmpty.setVisibility(View.GONE);
                    recyclerHistory.setVisibility(View.VISIBLE);
                    btnClearHistory.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
            }
        });

        // tombol hapus semua histori
        btnClearHistory.setOnClickListener(v -> {
            new MaterialAlertDialogBuilder(this)
                    .setTitle(R.string.hapus_histori)
                    .setMessage(R.string.konfirmasi_hapus_histori)
                    .setPositiveButton(R.string.hapus, (d, w) -> historyRef.removeValue())
                    .setNegativeButton(R.string.batal, null)
                    .show();
        });
    }

    // fitur swipe ke kanan untuk hapus histori
    private void attachSwipeToDelete() {
        ItemTouchHelper.SimpleCallback callback =
                new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.RIGHT) {

                    @Override
                    public boolean onMove(
                            RecyclerView recyclerView,
                            RecyclerView.ViewHolder viewHolder,
                            RecyclerView.ViewHolder target
                    ) {
                        return false;
                    }

                    @Override
                    public void onChildDraw(
                            @NonNull Canvas c,
                            @NonNull RecyclerView recyclerView,
                            @NonNull RecyclerView.ViewHolder viewHolder,
                            float dX, float dY,
                            int actionState,
                            boolean isCurrentlyActive
                    ) {
                        View item = viewHolder.itemView;

                        // background merah saat swipe
                        Paint paint = new Paint();
                        paint.setColor(Color.parseColor("#D32F2F"));

                        c.drawRect(
                                item.getLeft(),
                                item.getTop(),
                                item.getLeft() + dX,
                                item.getBottom(),
                                paint
                        );

                        // icon delete
                        Drawable icon = ContextCompat.getDrawable(
                                HistoryActivity.this,
                                R.drawable.ic_delete
                        );

                        if (icon != null) {
                            int margin = (item.getHeight() - icon.getIntrinsicHeight()) / 2;
                            int top = item.getTop() + margin;
                            int left = item.getLeft() + margin;

                            icon.setBounds(
                                    left,
                                    top,
                                    left + icon.getIntrinsicWidth(),
                                    top + icon.getIntrinsicHeight()
                            );
                            icon.draw(c);
                        }

                        super.onChildDraw(
                                c, recyclerView, viewHolder,
                                dX, dY, actionState, isCurrentlyActive
                        );
                    }

                    @Override
                    public void onSwiped(
                            @NonNull RecyclerView.ViewHolder viewHolder,
                            int direction
                    ) {
                        deletedPosition = viewHolder.getAdapterPosition();
                        if (deletedPosition == RecyclerView.NO_POSITION || deletedPosition >= historyList.size()) {
                            return;
                        }
                        deletedHistory = historyList.get(deletedPosition);
                        deletedKey = deletedHistory.firebaseKey;

                        // hapus dari list dan firebase
                        historyList.remove(deletedPosition);
                        historyAdapter.notifyItemRemoved(deletedPosition);
                        if (deletedKey != null) {
                            historyRef.child(deletedKey).removeValue();
                        }

                        // tampilkan undo
                        showUndoSnackbar();
                    }
                };

        new ItemTouchHelper(callback).attachToRecyclerView(recyclerHistory);
    }

    // snackbar undo setelah hapus histori
    private void showUndoSnackbar() {
        Snackbar snackbar = Snackbar.make(
                recyclerHistory,
                R.string.histori_dihapus,
                Snackbar.LENGTH_LONG
        );

        snackbar.setAction(R.string.undo, v -> {
            if (deletedKey != null && deletedHistory != null) {
                historyRef.child(deletedKey).setValue(deletedHistory);
            }
        });

        snackbar.show();
    }

    // dialog untuk edit catatan histori
    private void showUpdateDialog(String historyId, History history) {
        EditText input = new EditText(this);
        input.setHint(getString(R.string.input_note));
        input.setText(history.note);

        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.edit_catatan)
                .setView(input)
                .setPositiveButton(R.string.simpan, (d, w) ->
                        historyRef.child(historyId)
                                .child("note")
                                .setValue(input.getText().toString().trim()))
                .setNegativeButton(R.string.batal, null)
                .show();
    }

    // aksi tombol back di toolbar
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
