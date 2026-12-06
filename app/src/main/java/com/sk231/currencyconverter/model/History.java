/*
NOTE:
File ini adalah class model (data class) untuk histori konversi.
Fungsinya:
- Menyimpan data konversi mata uang
- Digunakan untuk menyimpan & mengambil data dari Firebase
- Menjadi representasi satu item histori konversi
*/

package com.sk231.currencyconverter.model;

public class History {

    // jumlah uang yang dikonversi
    public double amount;

    // mata uang asal
    public String fromCurrency;

    // mata uang tujuan
    public String toCurrency;

    // hasil konversi
    public double result;

    // waktu konversi (timestamp)
    public long timestamp;

    // catatan tambahan dari user
    public String note;

    // key unik dari Firebase
    public String firebaseKey;

    // Constructor kosong (WAJIB untuk Firebase)
    public History() {
    }

    // Constructor untuk menyimpan data histori baru
    public History(double amount,
                   String fromCurrency,
                   String toCurrency,
                   double result,
                   long timestamp) {
        this.amount = amount;
        this.fromCurrency = fromCurrency;
        this.toCurrency = toCurrency;
        this.result = result;
        this.timestamp = timestamp;
        this.note = "";
    }

}
