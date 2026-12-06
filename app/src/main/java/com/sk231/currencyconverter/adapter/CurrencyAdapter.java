package com.sk231.currencyconverter.adapter;

import android.content.Context;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Filter;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.sk231.currencyconverter.R;
import com.sk231.currencyconverter.model.CurrencyItem;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.google.android.material.color.MaterialColors;
import androidx.core.content.ContextCompat;


public class CurrencyAdapter extends ArrayAdapter<CurrencyItem> {

    private final List<CurrencyItem> originalList;
    private final List<CurrencyItem> filteredList = new ArrayList<>();
    private String query = "";

    public CurrencyAdapter(Context context, List<CurrencyItem> data) {
        super(context, 0, data);
        originalList = new ArrayList<>(data);
        filteredList.addAll(data);
    }

    @Override
    public int getCount() {
        return filteredList.size();
    }

    @Override
    public CurrencyItem getItem(int position) {
        return filteredList.get(position);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        return createView(position, convertView, parent);
    }

    @Override
    public View getDropDownView(int position, View convertView, ViewGroup parent) {
        return createView(position, convertView, parent);
    }

    private View createView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext())
                    .inflate(R.layout.item_currency, parent, false);
        }

        TextView txt = convertView.findViewById(R.id.txtCurrency);

        CurrencyItem item = getItem(position);
        String fullText = item.code + "  " + item.name;

        SpannableString span = new SpannableString(fullText);

        if (!query.isEmpty()) {
            String lower = fullText.toLowerCase(Locale.getDefault());
            String q = query.toLowerCase(Locale.getDefault());

            int start = lower.indexOf(q);
            if (start >= 0) {
                int end = start + q.length();

                span.setSpan(
                        new StyleSpan(android.graphics.Typeface.BOLD),
                        start, end,
                        Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
                );

                span.setSpan(
                        new ForegroundColorSpan(
                                ContextCompat.getColor(getContext(), R.color.highlight_currency)
                        ),
                        start,
                        end,
                        Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
                );


            }
        }

        txt.setText(span);
        return convertView;
    }

    @Override
    public Filter getFilter() {
        return new Filter() {
            @Override
            protected FilterResults performFiltering(CharSequence constraint) {
                query = constraint != null ? constraint.toString() : "";

                List<CurrencyItem> result = new ArrayList<>();

                if (query.isEmpty()) {
                    result.addAll(originalList);
                } else {
                    String q = query.toLowerCase(Locale.getDefault());

                    for (CurrencyItem item : originalList) {
                        if (item.code.toLowerCase().contains(q)
                                || item.name.toLowerCase().contains(q)) {
                            result.add(item);
                        }
                    }
                }

                FilterResults fr = new FilterResults();
                fr.values = result;
                fr.count = result.size();
                return fr;
            }

            @Override
            protected void publishResults(CharSequence constraint, FilterResults results) {
                filteredList.clear();
                filteredList.addAll((List<CurrencyItem>) results.values);
                notifyDataSetChanged();
            }
        };
    }
}
