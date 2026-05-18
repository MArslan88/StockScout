package com.mhdarslan.stockscout.Models;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.util.UUID;

@Entity(tableName = "pick_products")
public class PickModel {
    @PrimaryKey()
    @NonNull
    String id;

    public PickModel() {
        this.id = UUID.randomUUID().toString();
    }
    @ColumnInfo(name = "itemCode")
    String itemCode;
    @ColumnInfo(name = "newQuantity")
    int newQuantity;
    @ColumnInfo(name = "timestamp")
    String timestamp;
    @ColumnInfo(name = "syncStatus")
    boolean syncStatus;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getItemCode() {
        return itemCode;
    }

    public void setItemCode(String itemCode) {
        this.itemCode = itemCode;
    }

    public int getNewQuantity() {
        return newQuantity;
    }

    public void setNewQuantity(int newQuantity) {
        this.newQuantity = newQuantity;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    public boolean isSyncStatus() {
        return syncStatus;
    }

    public void setSyncStatus(boolean syncStatus) {
        this.syncStatus = syncStatus;
    }
}
