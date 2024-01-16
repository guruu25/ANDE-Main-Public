package com.example.ca1;


import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class Notifications extends AppCompatActivity {

    private RecyclerView notificationsRecyclerView;
    private NotificationAdapter notificationAdapter;
    private List<Notification> notificationList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notifications); // Replace with your activity's layout resource

        notificationsRecyclerView = findViewById(R.id.myNotiList);
        notificationsRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        notificationList = new ArrayList<>();
        // Here you would normally fetch your notifications from a database or API
        notificationList.add(new Notification("Branson Hawkins", "Started following you", "5:30 pm", R.drawable.chef1));
        notificationList.add(new Notification("Branson Hawkins", "Started following you", "5:30 pm", R.drawable.chef1));
        notificationList.add(new Notification("Branson Hawkins", "Started following you", "5:30 pm", R.drawable.chef1));


        notificationAdapter = new NotificationAdapter(notificationList);
        notificationsRecyclerView.setAdapter(notificationAdapter);
    }
}