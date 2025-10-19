package com.example.zepto;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

// This is an INTERFACE, not a class. This is the correct content for this file.
@Dao
public interface AddressDao {

    @Query("SELECT * FROM addresses LIMIT 1")
    Address getAddress();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAddress(Address address);

    @Update
    void updateAddress(Address address);

    @Delete
    void deleteAddress(Address address);

    @Query("DELETE FROM addresses")
    void deleteAllAddresses();
}
