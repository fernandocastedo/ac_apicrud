package com.example.ac_apirestful.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ac_apirestful.R;
import com.example.ac_apirestful.models.DogFact;

import java.util.List;

public class DogFactAdapter extends RecyclerView.Adapter<DogFactAdapter.DogFactViewHolder> {
    
    private List<DogFact> facts;
    
    public DogFactAdapter(List<DogFact> facts) {
        this.facts = facts;
    }
    
    @NonNull
    @Override
    public DogFactViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_dog_fact, parent, false);
        return new DogFactViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull DogFactViewHolder holder, int position) {
        DogFact fact = facts.get(position);
        holder.txtFact.setText(fact.fact);
        holder.txtNumber.setText("#" + (position + 1));
    }
    
    @Override
    public int getItemCount() {
        return facts != null ? facts.size() : 0;
    }
    
    public void updateFacts(List<DogFact> newFacts) {
        this.facts = newFacts;
        notifyDataSetChanged();
    }
    
    static class DogFactViewHolder extends RecyclerView.ViewHolder {
        TextView txtFact;
        TextView txtNumber;
        
        DogFactViewHolder(@NonNull View itemView) {
            super(itemView);
            txtFact = itemView.findViewById(R.id.txtFact);
            txtNumber = itemView.findViewById(R.id.txtNumber);
        }
    }
}

