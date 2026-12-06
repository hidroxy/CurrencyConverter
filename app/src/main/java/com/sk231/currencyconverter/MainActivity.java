/*
NOTE:
File ini adalah Activity utama aplikasi Currency Converter.
Fungsinya:
- Mengelola input jumlah uang
- Menampilkan dropdown mata uang asal & tujuan
- Melakukan request API kurs menggunakan Volley
- Menampilkan hasil konversi
- Menyimpan histori konversi ke Firebase
- Menyediakan tombol swap mata uang dan tombol lihat histori
*/

package com.sk231.currencyconverter;

// import komponen android utama
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

// activity dasar
import androidx.appcompat.app.AppCompatActivity;

// library volley untuk request API
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

// firebase realtime database
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

// model histori
import com.sk231.currencyconverter.model.History;

// util format angka
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Currency;
import java.util.HashMap;
import java.util.Locale;

// formatter input jumlah
import android.text.Editable;
import android.text.TextWatcher;

public class MainActivity extends AppCompatActivity {

    // input jumlah uang
    EditText edtAmount;

    // dropdown mata uang
    AutoCompleteTextView spFrom, spTo;

    // tombol aksi
    Button btnConvert, btnViewHistory;

    // hasil konversi
    TextView txtResultTitle, txtResult;

    // tombol swap
    View btnSwap;

    // referensi firebase
    DatabaseReference historyRef;

    // antrean request Volley
    RequestQueue requestQueue;

    // adapter dropdown mata uang
    ArrayAdapter<String> currencyAdapter;
    ArrayList<String> currencyList = new ArrayList<>();

    // daftar kode mata uang dan nama tampilannya
    private static final HashMap<String, String> CURRENCY_NAME_MAP = new HashMap<>();
    static {
        CURRENCY_NAME_MAP.put("USD", "Dolar Amerika Serikat");
        CURRENCY_NAME_MAP.put("IDR", "Rupiah Indonesia");
        CURRENCY_NAME_MAP.put("EUR", "Euro");
        CURRENCY_NAME_MAP.put("JPY", "Yen Jepang");
        CURRENCY_NAME_MAP.put("GBP", "Pound Sterling Inggris");
        CURRENCY_NAME_MAP.put("AUD", "Dolar Australia");
        CURRENCY_NAME_MAP.put("CAD", "Dolar Kanada");
        CURRENCY_NAME_MAP.put("SGD", "Dolar Singapura");
        CURRENCY_NAME_MAP.put("MYR", "Ringgit Malaysia");
        CURRENCY_NAME_MAP.put("CNY", "Yuan Tiongkok");
        CURRENCY_NAME_MAP.put("KRW", "Won Korea Selatan");
        CURRENCY_NAME_MAP.put("THB", "Baht Thailand");
        CURRENCY_NAME_MAP.put("PHP", "Peso Filipina");
        CURRENCY_NAME_MAP.put("SAR", "Riyal Arab Saudi");
        CURRENCY_NAME_MAP.put("AED", "Dirham Uni Emirat Arab");
        CURRENCY_NAME_MAP.put("INR", "Rupee India");
        CURRENCY_NAME_MAP.put("VND", "Dong Vietnam");
        CURRENCY_NAME_MAP.put("NZD", "Dolar Selandia Baru");
        CURRENCY_NAME_MAP.put("CHF", "Franc Swiss");
        CURRENCY_NAME_MAP.put("SEK", "Krona Swedia");
        CURRENCY_NAME_MAP.put("NOK", "Krone Norwegia");
        CURRENCY_NAME_MAP.put("DKK", "Krone Denmark");
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // inisialisasi firebase dari BuildConfig (local.properties)
        FirebaseDatabase firebaseDatabase = BuildConfig.FIREBASE_DATABASE_URL.isEmpty()
                ? FirebaseDatabase.getInstance()
                : FirebaseDatabase.getInstance(BuildConfig.FIREBASE_DATABASE_URL);
        historyRef = firebaseDatabase.getReference("history");

        // inisialisasi antrean Volley sekali pakai
        requestQueue = Volley.newRequestQueue(this);

        // binding view
        edtAmount = findViewById(R.id.edtAmount);
        spFrom = findViewById(R.id.spFrom);
        spTo = findViewById(R.id.spTo);
        btnConvert = findViewById(R.id.btnConvert);
        btnViewHistory = findViewById(R.id.btnViewHistory);
        txtResultTitle = findViewById(R.id.txtResultTitle);
        txtResult = findViewById(R.id.txtResult);
        btnSwap = findViewById(R.id.btnSwap);

        // formatter angka input
        setupAmountFormatter();

        // sembunyikan hasil awal
        txtResultTitle.setVisibility(View.GONE);
        txtResult.setVisibility(View.GONE);

        // buka halaman histori
        btnViewHistory.setOnClickListener(v ->
                startActivity(new Intent(this, HistoryActivity.class))
        );

        // swap mata uang
        btnSwap.setOnClickListener(v -> {
            btnSwap.animate().rotationBy(180f).setDuration(200).start();
            String from = spFrom.getText().toString();
            String to = spTo.getText().toString();
            if (!from.isEmpty() && !to.isEmpty()) {
                spFrom.setText(to, false);
                spTo.setText(from, false);
            }
        });

        // adapter dropdown
        currencyAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_dropdown_item_1line,
                currencyList
        );

        spFrom.setAdapter(currencyAdapter);
        spTo.setAdapter(currencyAdapter);

        // tampilkan dropdown tanpa mengetik
        spFrom.setThreshold(0);
        spTo.setThreshold(0);

        spFrom.setOnClickListener(v -> spFrom.showDropDown());
        spTo.setOnClickListener(v -> spTo.showDropDown());

        // load daftar mata uang
        loadCurrencyList();

        // tombol konversi
        btnConvert.setOnClickListener(v -> convert());
    }

    // mengisi list mata uang
    private void loadCurrencyList() {
        currencyList.clear();
        for (String code : CURRENCY_NAME_MAP.keySet()) {
            currencyList.add(code + " - " + CURRENCY_NAME_MAP.get(code));
        }
        Collections.sort(currencyList);
        currencyAdapter.notifyDataSetChanged();
    }

    // proses konversi mata uang
    private void convert() {
        String amountText = edtAmount.getText().toString().replace(".", "").trim();
        if (amountText.isEmpty()) {
            Toast.makeText(this, R.string.input_warning, Toast.LENGTH_SHORT).show();
            return;
        }

        String fromText = spFrom.getText().toString().trim();
        String toText = spTo.getText().toString().trim();
        if (fromText.length() < 3 || toText.length() < 3) {
            Toast.makeText(this, R.string.select_currency, Toast.LENGTH_SHORT).show();
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountText);
        } catch (NumberFormatException e) {
            Toast.makeText(this, R.string.input_warning, Toast.LENGTH_SHORT).show();
            return;
        }

        if (BuildConfig.EXCHANGE_RATE_API_KEY.isEmpty()) {
            Toast.makeText(this, R.string.api_failed, Toast.LENGTH_SHORT).show();
            return;
        }

        String fromCurrency = fromText.substring(0, 3);
        String toCurrency = toText.substring(0, 3);

        String url = "https://v6.exchangerate-api.com/v6/"
                + BuildConfig.EXCHANGE_RATE_API_KEY
                + "/latest/" + fromCurrency;

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                url,
                null,
                response -> {
                    try {
                        double rate = response
                                .getJSONObject("conversion_rates")
                                .getDouble(toCurrency);

                        double result = amount * rate;

                        // simpan histori ke firebase
                        historyRef.push().setValue(
                                new History(amount, fromCurrency, toCurrency, result, System.currentTimeMillis())
                        );

                        txtResultTitle.setVisibility(View.VISIBLE);
                        txtResult.setVisibility(View.VISIBLE);

                        txtResult.setText(
                                formatCurrency(amount, fromCurrency)
                                        + " = "
                                        + formatCurrency(result, toCurrency)
                        );

                    } catch (Exception e) {
                        Toast.makeText(this, R.string.parse_error, Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(this, R.string.server_error, Toast.LENGTH_SHORT).show()
        );

        requestQueue.add(request);
    }

    // format mata uang dengan simbol
    private String formatCurrency(double value, String code) {
        try {
            Currency currency = Currency.getInstance(code);
            NumberFormat nf = NumberFormat.getCurrencyInstance(Locale.US);
            nf.setCurrency(currency);
            nf.setMinimumFractionDigits(2);
            nf.setMaximumFractionDigits(2);

            String symbol = currency.getSymbol(Locale.US);
            String number = nf.format(value).replace(symbol, "").trim();
            return symbol + " " + number;

        } catch (Exception e) {
            return code + " " + String.format(Locale.US, "%.2f", value);
        }
    }

    // formatter input jumlah (pemisah ribuan)
    private void setupAmountFormatter() {
        edtAmount.addTextChangedListener(new TextWatcher() {
            private String current = "";

            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                if (!s.toString().equals(current)) {
                    edtAmount.removeTextChangedListener(this);
                    String clean = s.toString().replace(".", "");
                    if (!clean.isEmpty()) {
                        try {
                            long value = Long.parseLong(clean);
                            NumberFormat nf = NumberFormat.getInstance(new Locale("id", "ID"));
                            nf.setMaximumFractionDigits(0);
                            current = nf.format(value);
                            edtAmount.setText(current);
                            edtAmount.setSelection(current.length());
                        } catch (Exception ignored) {
                        }
                    }
                    edtAmount.addTextChangedListener(this);
                }
            }
        });
    }
}
