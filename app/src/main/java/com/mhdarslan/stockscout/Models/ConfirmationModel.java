package com.mhdarslan.stockscout.Models;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

public class ConfirmationModel implements Parcelable {
    String item;
    String time;
    int quantity;
    boolean status;


    public ConfirmationModel(String item, String time, int quantity, boolean status) {
        this.item = item;
        this.time = time;
        this.quantity = quantity;
        this.status = status;
    }

    protected ConfirmationModel(Parcel in) {
        item = in.readString();
        time = in.readString();
        quantity = in.readInt();
        status = in.readByte() != 0;
    }

    public static final Creator<ConfirmationModel> CREATOR = new Creator<ConfirmationModel>() {
        @Override
        public ConfirmationModel createFromParcel(Parcel in) {
            return new ConfirmationModel(in);
        }

        @Override
        public ConfirmationModel[] newArray(int size) {
            return new ConfirmationModel[size];
        }
    };

    public String getItem() {
        return item;
    }

    public void setItem(String item) {
        this.item = item;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public boolean isStatus() {
        return status;
    }

    public void setStatus(boolean status) {
        this.status = status;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel parcel, int i) {
        parcel.writeString(item);
        parcel.writeString(time);
        parcel.writeInt(quantity);
        parcel.writeByte((byte) (status ? 1 : 0));
    }
}
