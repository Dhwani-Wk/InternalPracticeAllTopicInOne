package com.example.internalpracticealltopicinone;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    //        Retrieving Data from Internet : Sending Requests and Parsing Responses
    private TextView tvResponse;
    private Button btnGetResponse;
    private ProgressBar progressBar;
    private List<Post> posts;

//    ExecutorService
    private Button btn_download;
    private EditText urlEditText;
    private ImageView imageView;
    private ExecutorService executorService;
    private Handler mainHandler;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

//        Connectivity Testing Button
        Button button= findViewById(R.id.checkConnection);
        button.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View view) {
                if (checkConnection()){
                    Toast.makeText(getApplicationContext(), "Internet is working", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(getApplicationContext(),"No Internet connected",Toast.LENGTH_SHORT).show();
                }
            }
        });

//      Retrieving Data from Internet : Sending Requests and Parsing Responses
        tvResponse = findViewById(R.id.tv_response);
        btnGetResponse  = findViewById(R.id.btn_get_response);
        progressBar = findViewById(R.id.idLoadingPB);

        btnGetResponse.setOnClickListener(v -> fetchPosts());

//      ExecutorService
        btn_download = findViewById(R.id.btn_download);
        urlEditText = findViewById(R.id.et_image_url);
        imageView = findViewById(R.id.iv_image);
        progressBar = findViewById(R.id.pb_loader);

        executorService = Executors.newSingleThreadExecutor();
        mainHandler = new Handler(Looper.getMainLooper());

        progressBar.setVisibility(View.GONE);
        btn_download.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String urlText = urlEditText.getText().toString();
                if (!urlText.isEmpty()){
                    progressBar.setVisibility(View.VISIBLE);
                    executorService.submit(new ImageDowndoadTask(urlText));
                } else {
                    Toast.makeText(getApplicationContext(),"Invalid Url", Toast.LENGTH_SHORT);
                }
            }
        });

    }

    //        Connectivity Testing Button
    public boolean checkConnection() {
        ConnectivityManager connectivityManager = (ConnectivityManager) getSystemService(CONNECTIVITY_SERVICE);
        NetworkInfo networkInfo = connectivityManager.getActiveNetworkInfo();
        if (networkInfo == null){
            return false;
        }
        if (networkInfo.getType() == ConnectivityManager.TYPE_WIFI){
            Toast.makeText(this,"Wifi Connected",Toast.LENGTH_SHORT).show();
        }
        if (networkInfo.getType() == ConnectivityManager.TYPE_MOBILE){
            Toast.makeText(this,"Mobile data Connected",Toast.LENGTH_SHORT).show();
        }
        return networkInfo.isConnectedOrConnecting();
    }

    //        Retrieving Data from Internet : Sending Requests and Parsing Responses
    private void fetchPosts() {
        ApiService apiService = RetrofitClient.getClient().create(ApiService.class);
        Call<List<Post>> call = apiService.getPosts();

        progressBar.setVisibility(View.VISIBLE);

        call.enqueue(new Callback<List<Post>>() {
            @Override
            public void onResponse(Call<List<Post>> call, Response<List<Post>> response) {
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful()) {
                    posts = response.body();
                    if (posts != null && !posts.isEmpty()) {
                        displayRandomPost();
                    }else {
                        tvResponse.setText("No posts found.");
                    }
                }else {
                    tvResponse.setText("Error: " + response.message());
                }
            }

            @Override
            public void onFailure(Call<List<Post>> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                tvResponse.setText("Failed to connect: " + t.getMessage());
            }
        });
    }

    private void displayRandomPost() {
        if (posts != null && !posts.isEmpty()) {
            Random random = new Random();
            int randomIndex = random.nextInt(posts.size());
            Post randomPost = posts.get(randomIndex);
            tvResponse.setText(randomPost.getBody());
        }
    }

    //      ExecutorService
    private class ImageDowndoadTask implements Runnable{
        private final String imageUrl;
        ImageDowndoadTask(String imageUrl){
            this.imageUrl = imageUrl;
        }
        @Override
        public void run() {
            Bitmap bitmap = null;
            HttpURLConnection connection = null;
            InputStream inputStream = null;
            try {
                URL url = new URL(imageUrl);
                connection = (HttpURLConnection) url.openConnection();
                connection.setDoInput(true);
                connection.connect();
                inputStream = connection.getInputStream();
                bitmap = BitmapFactory.decodeStream(inputStream);
                Bitmap finalBitmap = bitmap;
                mainHandler.post(() -> {
                    imageView.setImageBitmap(finalBitmap);
                    imageView.setVisibility(View.VISIBLE);
                    progressBar.setVisibility(View.GONE);
                });
            } catch (Exception e){
                e.printStackTrace();
            }
        }
    }

}