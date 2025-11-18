package com.example.ac_apirestful;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ac_apirestful.adapters.DogFactAdapter;
import com.example.ac_apirestful.api.ApiClient;
import com.example.ac_apirestful.api.DogFactsService;
import com.example.ac_apirestful.models.DogFact;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.CircularProgressIndicator;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private EditText editNumber;
    private TextView txtResultado;
    private MaterialButton btnGetRandomFact, btnGetMultipleFacts, btnGetAllFacts;
    private CardView cardResultado, cardFactsList;
    private RecyclerView recyclerViewFacts;
    private CircularProgressIndicator progressIndicator;
    private DogFactAdapter factAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initializeViews();
        setupRecyclerView();
        setupClickListeners();
    }

    private void initializeViews() {
        editNumber = findViewById(R.id.editNumber);
        txtResultado = findViewById(R.id.txtResultado);
        btnGetRandomFact = findViewById(R.id.btnGetRandomFact);
        btnGetMultipleFacts = findViewById(R.id.btnGetMultipleFacts);
        btnGetAllFacts = findViewById(R.id.btnGetAllFacts);
        cardResultado = findViewById(R.id.cardResultado);
        cardFactsList = findViewById(R.id.cardFactsList);
        recyclerViewFacts = findViewById(R.id.recyclerViewFacts);
        progressIndicator = findViewById(R.id.progressIndicator);
    }

    private void setupRecyclerView() {
        recyclerViewFacts.setLayoutManager(new LinearLayoutManager(this));
        factAdapter = new DogFactAdapter(null);
        recyclerViewFacts.setAdapter(factAdapter);
    }

    private void setupClickListeners() {
        btnGetRandomFact.setOnClickListener(v -> getRandomFact());
        btnGetMultipleFacts.setOnClickListener(v -> getMultipleFacts());
        btnGetAllFacts.setOnClickListener(v -> getAllFacts());
    }

    private void getRandomFact() {
        showProgress(true);
        hideResults();

        DogFactsService service = ApiClient.getClient().create(DogFactsService.class);
        Call<List<DogFact>> call = service.getFacts(1);

        call.enqueue(new Callback<List<DogFact>>() {
            @Override
            public void onResponse(Call<List<DogFact>> call, Response<List<DogFact>> response) {
                showProgress(false);
                
                if (response.isSuccessful() && response.body() != null && response.body().size() > 0) {
                    DogFact fact = response.body().get(0);
                    displaySingleFact(fact);
                } else {
                    txtResultado.setText(getString(R.string.no_results));
                    cardResultado.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onFailure(Call<List<DogFact>> call, Throwable t) {
                showProgress(false);
                String errorMsg = "Error: " + t.getMessage();
                if (t.getMessage() != null && t.getMessage().contains("Unable to resolve host")) {
                    errorMsg = "Sin conexión a internet. Verifique su conexión.";
                }
                txtResultado.setText(errorMsg);
                cardResultado.setVisibility(View.VISIBLE);
                Toast.makeText(MainActivity.this, errorMsg, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void getMultipleFacts() {
        String numberStr = editNumber.getText().toString().trim();
        
        if (numberStr.isEmpty()) {
            Toast.makeText(this, "Por favor ingrese un número", Toast.LENGTH_SHORT).show();
            return;
        }

        int number;
        try {
            number = Integer.parseInt(numberStr);
            if (number < 1 || number > 100) {
                Toast.makeText(this, "Ingrese un número entre 1 y 100", Toast.LENGTH_SHORT).show();
                return;
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Por favor ingrese un número válido", Toast.LENGTH_SHORT).show();
            return;
        }

        showProgress(true);
        hideResults();

        DogFactsService service = ApiClient.getClient().create(DogFactsService.class);
        Call<List<DogFact>> call = service.getFacts(number);

        call.enqueue(new Callback<List<DogFact>>() {
            @Override
            public void onResponse(Call<List<DogFact>> call, Response<List<DogFact>> response) {
                showProgress(false);
                
                if (response.isSuccessful() && response.body() != null && response.body().size() > 0) {
                    factAdapter.updateFacts(response.body());
                    cardFactsList.setVisibility(View.VISIBLE);
                    Toast.makeText(MainActivity.this, 
                            "Se encontraron " + response.body().size() + " hechos", 
                            Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(MainActivity.this, getString(R.string.no_results), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<DogFact>> call, Throwable t) {
                showProgress(false);
                String errorMsg = "Error de conexión: " + t.getMessage();
                if (t.getMessage() != null && t.getMessage().contains("Unable to resolve host")) {
                    errorMsg = "Sin conexión a internet. Verifique su conexión.";
                }
                Toast.makeText(MainActivity.this, errorMsg, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void getAllFacts() {
        showProgress(true);
        hideResults();

        DogFactsService service = ApiClient.getClient().create(DogFactsService.class);
        Call<List<DogFact>> call = service.getAllFacts();

        call.enqueue(new Callback<List<DogFact>>() {
            @Override
            public void onResponse(Call<List<DogFact>> call, Response<List<DogFact>> response) {
                showProgress(false);
                
                if (response.isSuccessful() && response.body() != null && response.body().size() > 0) {
                    factAdapter.updateFacts(response.body());
                    cardFactsList.setVisibility(View.VISIBLE);
                    Toast.makeText(MainActivity.this, 
                            "Se encontraron " + response.body().size() + " hechos", 
                            Toast.LENGTH_SHORT).show();
                } else {
                    String errorMsg = "Error: " + response.code();
                    if (response.errorBody() != null) {
                        try {
                            errorMsg += " - " + response.errorBody().string();
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                    Toast.makeText(MainActivity.this, errorMsg, Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<List<DogFact>> call, Throwable t) {
                showProgress(false);
                String errorMsg = "Error de conexión: " + t.getMessage();
                if (t.getMessage() != null && t.getMessage().contains("Unable to resolve host")) {
                    errorMsg = "Sin conexión a internet. Verifique su conexión.";
                }
                Toast.makeText(MainActivity.this, errorMsg, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void displaySingleFact(DogFact fact) {
        txtResultado.setText(fact.fact);
        cardResultado.setVisibility(View.VISIBLE);
    }

    private void showProgress(boolean show) {
        progressIndicator.setVisibility(show ? View.VISIBLE : View.GONE);
    }

    private void hideResults() {
        cardResultado.setVisibility(View.GONE);
        cardFactsList.setVisibility(View.GONE);
    }
}
