package com.example.smartdailyplanner;

import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskHolder> {
    private List<Task> tasks = new ArrayList<>();
    private OnItemClickListener listener;
    private OnDeleteClickListener deleteListener;

    // NEW: Listener for the Edit button
    private OnEditClickListener editListener;

    @NonNull
    @Override
    public TaskHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.task_item, parent, false);
        return new TaskHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskHolder holder, int position) {
        Task currentTask = tasks.get(position);

        holder.textViewTitle.setText(currentTask.getTitle());
        holder.textViewTitle.setTextColor(android.graphics.Color.BLACK);
        holder.textViewDescription.setText(currentTask.getDescription());
        holder.textViewDescription.setTextColor(android.graphics.Color.parseColor("#212121"));

        // 1. Priority Color Coding
        if (currentTask.getPriority() == 1) {
            holder.textViewPriority.setText("HIGH");
            holder.textViewPriority.setTextColor(android.graphics.Color.RED);
        } else if (currentTask.getPriority() == 2) {
            holder.textViewPriority.setText("MEDIUM");
            holder.textViewPriority.setTextColor(android.graphics.Color.BLUE);
        } else {
            holder.textViewPriority.setText("LOW");
            holder.textViewPriority.setTextColor(android.graphics.Color.DKGRAY);
        }

        // NEW: Reminder Logic (Show clock icon if reminder is set)
        if (currentTask.isReminderSet() && !currentTask.isCompleted()) {
            holder.imageReminderClock.setVisibility(View.VISIBLE);
            SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm a", Locale.getDefault());
            holder.textViewReminderTime.setVisibility(View.VISIBLE);
            holder.textViewReminderTime.setText(timeFormat.format(new Date(currentTask.getReminderTime())));
        } else {
            holder.imageReminderClock.setVisibility(View.GONE);
            holder.textViewReminderTime.setVisibility(View.GONE);
        }

        // 2. Logic for Completed vs Active Tasks
        if (currentTask.isCompleted()) {
            holder.itemView.setBackgroundColor(android.graphics.Color.parseColor("#E8F5E9"));
            holder.buttonComplete.setText("Delete Task");
            holder.buttonComplete.setTextColor(android.graphics.Color.parseColor("#D32F2F"));

            // Hide Edit button for completed tasks to avoid confusion
            holder.buttonEdit.setVisibility(View.GONE);

            holder.textViewCompletionDate.setVisibility(View.VISIBLE);
            holder.textViewTitle.setPaintFlags(holder.textViewTitle.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);

            SimpleDateFormat sdf = new SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault());
            holder.textViewCompletionDate.setText("Completed: " + sdf.format(new Date(currentTask.getCompletionTime())));

            holder.buttonComplete.setOnClickListener(v -> {
                if (deleteListener != null) deleteListener.onDeleteClick(currentTask);
            });

        } else {
            holder.itemView.setBackgroundColor(android.graphics.Color.WHITE);
            holder.buttonComplete.setText("Mark as Completed");
            holder.buttonComplete.setTextColor(android.graphics.Color.parseColor("#6200EE"));

            // Show Edit Button for Active Tasks
            holder.buttonEdit.setVisibility(View.VISIBLE);
            holder.textViewCompletionDate.setVisibility(View.GONE);
            holder.textViewTitle.setPaintFlags(holder.textViewTitle.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));

            holder.buttonComplete.setOnClickListener(v -> {
                if (listener != null) {
                    currentTask.setCompleted(true);
                    currentTask.setCompletionTime(System.currentTimeMillis());
                    listener.onItemClick(currentTask);
                }
            });

            // NEW: Edit Button Action
            holder.buttonEdit.setOnClickListener(v -> {
                if (editListener != null) {
                    editListener.onEditClick(currentTask);
                }
            });
        }
    }

    @Override
    public int getItemCount() {
        return tasks.size();
    }

    public void setTasks(List<Task> tasks) {
        this.tasks = tasks;
        notifyDataSetChanged();
    }

    public Task getTaskAt(int position) {
        return tasks.get(position);
    }

    class TaskHolder extends RecyclerView.ViewHolder {
        private TextView textViewTitle, textViewDescription, textViewPriority, textViewCompletionDate, textViewReminderTime;
        private Button buttonComplete;
        private ImageButton buttonEdit; // New Edit Button
        private ImageView imageReminderClock; // New Reminder Icon

        public TaskHolder(View itemView) {
            super(itemView);
            textViewTitle = itemView.findViewById(R.id.text_view_title);
            textViewDescription = itemView.findViewById(R.id.text_view_description);
            textViewPriority = itemView.findViewById(R.id.text_view_priority);
            textViewCompletionDate = itemView.findViewById(R.id.text_view_completion_date);
            textViewReminderTime = itemView.findViewById(R.id.text_view_reminder_time);
            buttonComplete = itemView.findViewById(R.id.button_complete);
            buttonEdit = itemView.findViewById(R.id.button_edit_task);
            imageReminderClock = itemView.findViewById(R.id.image_reminder_clock);
        }
    }

    // --- Interfaces ---

    public interface OnItemClickListener {
        void onItemClick(Task task);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    public interface OnDeleteClickListener {
        void onDeleteClick(Task task);
    }

    public void setOnDeleteClickListener(OnDeleteClickListener listener) {
        this.deleteListener = listener;
    }

    // NEW: Interface for Edit button
    public interface OnEditClickListener {
        void onEditClick(Task task);
    }

    public void setOnEditClickListener(OnEditClickListener listener) {
        this.editListener = listener;
    }
}