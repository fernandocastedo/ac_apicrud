package com.example.ac_apirestful.api;

import com.example.ac_apirestful.models.DogFact;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface DogFactsService {
    
    // Get all dog facts
    @GET("dogs/all")
    Call<List<DogFact>> getAllFacts();
    
    // Get specific number of facts
    @GET("dogs")
    Call<List<DogFact>> getFacts(@Query("number") Integer number);
    
    // Get fact by index
    @GET("dogs")
    Call<List<DogFact>> getFactByIndex(@Query("index") Integer index);
}

