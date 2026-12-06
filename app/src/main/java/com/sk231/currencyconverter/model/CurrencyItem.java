package com.sk231.currencyconverter.model;

public class CurrencyItem {
    public String code;
    public String name;

    public CurrencyItem(String code, String name) {
        this.code = code;
        this.name = name;
    }

    @Override
    public String toString() {
        return code + " - " + name;
    }
}
