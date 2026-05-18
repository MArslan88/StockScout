package com.mhdarslan.stockscout.DAO;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.mhdarslan.stockscout.Models.PickModel;
import com.mhdarslan.stockscout.Models.Products;

import java.util.List;

@Dao
public interface DaoHelper {
    // --------------- PRODUCTS------------------------------------
    @Query("SELECT * FROM products")
    List<Products> getAllProducts();

    @Query("SELECT * FROM products WHERE id = :id LIMIT 1")
    Products getProductById(String id);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertProducts(Products products);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAllProducts(List<Products> productsList);

    @Update
    void updateProduct(Products product);

    @Delete
    void deleteProduct(Products product);

    // --------------- PICK_PRODUCTS------------------------------------
    @Query("SELECT * FROM pick_products")
    List<PickModel> getAllPickProducts();

    @Query("SELECT * FROM pick_products WHERE syncStatus = :syncStatus")
    List<PickModel> getPickProductsByStatus(int syncStatus);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertPickProduct(PickModel pickModel);

    @Update
    void updatePickProduct(PickModel pickModel);

    @Delete
    void deletePickProduct(PickModel pickModel);










}
