
package com.example.indassignment_nurinzafira_cdcs2405c;

import android.os.Bundle;
import android.widget.TextView;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class AboutActivity extends AppCompatActivity {

    TextView tvGithub;

    // Replace this URL with your actual GitHub repository URL
    private static final String GITHUB_URL =
            "https://github.com/nurinzafira/EcoBill";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        tvGithub = findViewById(R.id.tvGithub);

        // Open GitHub repository
        tvGithub.setOnClickListener(v -> {

            try {
                Intent intent = new Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse(GITHUB_URL)
                );

                startActivity(intent);

            } catch (Exception e) {

                Toast.makeText(this,
                        "Unable to open GitHub",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }
}
