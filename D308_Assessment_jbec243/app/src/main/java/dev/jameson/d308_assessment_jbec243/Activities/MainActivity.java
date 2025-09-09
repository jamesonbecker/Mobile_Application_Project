package dev.jameson.d308_assessment_jbec243.Activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;

import dev.jameson.d308_assessment_jbec243.R;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        ExtendedFloatingActionButton fab = findViewById(R.id.plan_vacation);

        fab.setOnClickListener(view -> {
            Intent intent = new Intent(MainActivity.this, VacationActivity.class);
            startActivity(intent);
        });
    }
}