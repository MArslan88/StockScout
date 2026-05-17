package com.mhdarslan.stockscout.Models;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.util.List;

@Entity(tableName = "products")
public class Products implements Parcelable {
    @PrimaryKey()
    @NonNull
    String id;
    @ColumnInfo(name = "itemCode")
    String itemCode;
    @ColumnInfo(name = "name")
    String name;
    @ColumnInfo(name = "uom")
    String uom;
    @ColumnInfo(name = "createdAt")
    String createdAt;
    @ColumnInfo(name = "updatedAt")
    String updatedAt;
    @ColumnInfo(name = "onHandQty")
    int onHandQty;
    @ColumnInfo(name = "aliases")
    List<String> aliases;

    public Products() {
    }


    protected Products(Parcel in) {
        id = in.readString();
        itemCode = in.readString();
        name = in.readString();
        uom = in.readString();
        createdAt = in.readString();
        updatedAt = in.readString();
        onHandQty = in.readInt();
        aliases = in.createStringArrayList();
    }

    public static final Creator<Products> CREATOR = new Creator<Products>() {
        @Override
        public Products createFromParcel(Parcel in) {
            return new Products(in);
        }

        @Override
        public Products[] newArray(int size) {
            return new Products[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(id);
        dest.writeString(itemCode);
        dest.writeString(name);
        dest.writeString(uom);
        dest.writeString(createdAt);
        dest.writeString(updatedAt);
        dest.writeInt(onHandQty);
        dest.writeStringList(aliases);
    }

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

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUom() {
        return uom;
    }

    public void setUom(String uom) {
        this.uom = uom;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }

    public int getOnHandQty() {
        return onHandQty;
    }

    public void setOnHandQty(int onHandQty) {
        this.onHandQty = onHandQty;
    }

    public List<String> getAliases() {
        return aliases;
    }

    public void setAliases(List<String> aliases) {
        this.aliases = aliases;
    }
}
