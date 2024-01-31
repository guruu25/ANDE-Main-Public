package com.example.ca1;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import androidx.fragment.app.ListFragment;

import java.util.ArrayList;

public class QuizList extends ListFragment {

    ArrayList<QuizInfo> contacts = new ArrayList<QuizInfo>();
    ArrayList<String> names = new ArrayList<String>();

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        contacts.add(new QuizInfo("Do you like to cook?"));
        contacts.add(new QuizInfo("Do you wanna be able to whip up amazing dishes?"));

        for (int i = 0; i < contacts.size(); i++) {
            names.add(contacts.get(i).getQuestion());
        }

        View view =inflater.inflate(R.layout.activity_contact, container, false);
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(getActivity(), android.R.layout.simple_list_item_1, names);
        setListAdapter(adapter);



        return view;
    }
    @Override
    public void onListItemClick(ListView l, View v, int position, long id) {
        QuizDetails txt = (QuizDetails) getFragmentManager().findFragmentById(R.id.fragment_detailtask);
        txt.change(contacts.get(position));
        getListView().setSelector(android.R.color.holo_blue_dark);
    }
}