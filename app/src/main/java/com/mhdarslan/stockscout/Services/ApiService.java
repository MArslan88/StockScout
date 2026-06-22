package com.mhdarslan.stockscout.Services;

import com.mhdarslan.stockscout.Models.Products;
import com.mhdarslan.stockscout.Models.StockUpdateRequest;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;

public interface ApiService {
    @GET("https://raw.githubusercontent.com/MArslan88/StockScout/Local-version/Api/productsData.json")
    Call<List<Products>> getProducts();

    @POST("stockUpdates")
    Call<Void> postStockUpdate(@Body StockUpdateRequest request);
}