package ru.mirea.samsonova.retrofitapp;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class MainActivity extends AppCompatActivity {
    private static final String BASE_URL = "https://jsonplaceholder.typicode.com/";
    private static final int[] SIZES = {96, 160, 240};
    private boolean centerCrop = true;
    private int sizeIndex = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        TextView status = findViewById(R.id.textStatus);
        MaterialButton buttonScaleMode = findViewById(R.id.buttonScaleMode);
        MaterialButton buttonImageSize = findViewById(R.id.buttonImageSize);
        RecyclerView recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        ApiService api = retrofit.create(ApiService.class);
        TodoAdapter adapter = new TodoAdapter(api);
        recyclerView.setAdapter(adapter);
        buttonScaleMode.setOnClickListener(v -> {
            centerCrop = !centerCrop;
            buttonScaleMode.setText(centerCrop ? R.string.mode_crop : R.string.mode_inside);
            adapter.setDisplayOptions(centerCrop, SIZES[sizeIndex]);
        });
        buttonImageSize.setOnClickListener(v -> {
            sizeIndex = (sizeIndex + 1) % SIZES.length;
            int label = sizeIndex == 0 ? R.string.size_small : (sizeIndex == 1 ? R.string.size_medium : R.string.size_large);
            buttonImageSize.setText(label);
            adapter.setDisplayOptions(centerCrop, SIZES[sizeIndex]);
        });
        api.getTodos().enqueue(new Callback<List<Todo>>() {
            @Override
            public void onResponse(@NonNull Call<List<Todo>> call, @NonNull Response<List<Todo>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    status.setVisibility(View.GONE);
                    adapter.setItems(response.body());
                } else {
                    status.setText(getString(R.string.load_failed) + " (" + response.code() + ")");
                    status.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<Todo>> call, @NonNull Throwable t) {
                status.setText(getString(R.string.load_failed));
                status.setVisibility(View.VISIBLE);
            }
        });
    }
}
