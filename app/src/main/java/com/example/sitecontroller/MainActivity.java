package com.example.sitecontroller;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    private static final String WORKER_URL = "https://season-sync.ctrlvstudiosua.workers.dev";
    private static final String SECRET_TOKEN = "Bearer my_site_key_9842_xZ";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }
}
