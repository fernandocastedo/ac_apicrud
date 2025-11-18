package com.example.ac_apirestful.models;

import com.google.gson.annotations.SerializedName;

public class DogFact {
    @SerializedName("fact")
    public String fact;
    
    public DogFact() {
    }
    
    public DogFact(String fact) {
        this.fact = fact;
    }
}

