package com.mhdarslan.stockscout.Services;

import com.mhdarslan.stockscout.Models.Products;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.GET;

public interface ApiService {
    @GET("products")
    Call<List<Products>> getProducts();
}