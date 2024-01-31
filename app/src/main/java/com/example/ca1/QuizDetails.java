package com.example.ca1;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

import com.example.ca1.QuizInfo;
import com.example.ca1.R;

public class QuizDetails extends Fragment {
    private TextView txtQuestion;
    private ImageButton forwardButton;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.activity_quiz_details, container, false);

        txtQuestion = view.findViewById(R.id.txtName);
        forwardButton = view.findViewById(R.id.forwardButton);

        forwardButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(requireActivity(), Homepage.class);
                startActivity(intent);
            }
        });

        return view;
    }

    public void change(QuizInfo c) {
        txtQuestion.setText(c.getQuestion());
    }
}
