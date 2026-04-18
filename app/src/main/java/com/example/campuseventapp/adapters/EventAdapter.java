package com.example.campuseventapp.adapters;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.campuseventapp.R;
import com.example.campuseventapp.activities.EventDetailActivity;
import com.example.campuseventapp.models.EventModel;

import java.util.List;

public class EventAdapter extends RecyclerView.Adapter<EventAdapter.ViewHolder> {

    List<EventModel> eventList;

    public EventAdapter(List<EventModel> eventList) {
        this.eventList = eventList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.event_card, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        EventModel event = eventList.get(position);

        holder.eventName.setText(event.getName() != null ? event.getName() : "Tech Talk 2026");
        holder.eventDate.setText(event.getDate() != null ? event.getDate() : "");
        holder.eventVenue.setText(event.getVenue() != null ? event.getVenue() : "");
        holder.eventOrganizer.setText("By: " + (event.getOrganizer() != null ? event.getOrganizer() : "Unknown"));

        int available = event.getSeats() - event.getRegisteredCount();
        holder.eventAvailability.setText("Available: " + available + "/" + event.getSeats());

        if (available == 0) {
            holder.eventAvailability.setTextColor(
                    holder.itemView.getContext().getResources().getColor(android.R.color.holo_red_dark)
            );
        } else {
            holder.eventAvailability.setTextColor(
                    holder.itemView.getContext().getResources().getColor(android.R.color.holo_green_dark)
            );
        }

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), EventDetailActivity.class);
            intent.putExtra("name", event.getName());
            intent.putExtra("date", event.getDate());
            intent.putExtra("venue", event.getVenue());
            intent.putExtra("organizer", event.getOrganizer());
            intent.putExtra("seats", event.getSeats());
            intent.putExtra("registeredCount", event.getRegisteredCount());
            intent.putExtra("eventId", event.getEventId());
            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return eventList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        TextView eventName, eventDate, eventVenue, eventOrganizer, eventAvailability;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            eventName = itemView.findViewById(R.id.eventName);
            eventDate = itemView.findViewById(R.id.eventDate);
            eventVenue = itemView.findViewById(R.id.eventVenue);
            eventOrganizer = itemView.findViewById(R.id.eventOrganizer);
            eventAvailability = itemView.findViewById(R.id.eventAvailability);
        }
    }
}