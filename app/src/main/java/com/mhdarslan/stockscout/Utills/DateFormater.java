package com.mhdarslan.stockscout.Utills;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class DateFormater {
    public static String formatUtcDate(String utcDate) {
        try {
            // Input format
            SimpleDateFormat inputFormat =
                    new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault());
            inputFormat.setTimeZone(TimeZone.getTimeZone("UTC"));

            // Output format
            SimpleDateFormat outputFormat =
                    new SimpleDateFormat("MMM dd, yyyy hh:mm a", Locale.getDefault());

            Date date = inputFormat.parse(utcDate);

            return outputFormat.format(date);

        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }

}
