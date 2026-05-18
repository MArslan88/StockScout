package com.mhdarslan.stockscout.Models;

public class StockUpdateRequest {
    String itemCode;
    int newQuantity;
    String timestamp;

    public StockUpdateRequest(String itemCode, int newQuantity, String timestamp) {
        this.itemCode = itemCode;
        this.newQuantity = newQuantity;
        this.timestamp = timestamp;
    }
}
