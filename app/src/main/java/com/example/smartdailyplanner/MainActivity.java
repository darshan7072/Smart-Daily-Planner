package com.example.smartdailyplanner;

import android.Manifest;
import android.app.AlarmManager;
import android.app.DatePickerDialog;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.media.AudioAttributes;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {
    private TaskViewModel taskViewModel;
    private TaskAdapter adapter;
    private boolean isShowingCompleted = false;

    private Button btnActive, btnCompleted;
    private FloatingActionButton buttonAddTask;
    private TextView textStats;
    private ProgressBar progressBar;

    private long selectedReminderTime = 0;
    private List<Task> currentTaskList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        createNotificationChannel();
        checkNotificationPermission();

        textStats = findViewById(R.id.text_stats);
        progressBar = findViewById(R.id.progress_bar_horizontal);
        RecyclerView recyclerView = findViewById(R.id.recycler_view);
        buttonAddTask = findViewById(R.id.button_add_task);
        btnActive = findViewById(R.id.btn_active_tasks);
        btnCompleted = findViewById(R.id.btn_completed_tasks);
        TextView textMotivational = findViewById(R.id.text_motivational);
        EditText searchBar = findViewById(R.id.search_bar);

        String[] quotes = {"Your Productivity Hub ✨", "Stay Organized, Stay Ahead 🚀", "Track Your Progress 🎯", "Plan. Execute. Succeed. ✅"};
        textMotivational.setText(quotes[(int) (Math.random() * quotes.length)]);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setHasFixedSize(true);
        adapter = new TaskAdapter();
        recyclerView.setAdapter(adapter);

        taskViewModel = new ViewModelProvider(this).get(TaskViewModel.class);

        btnActive.setOnClickListener(v -> switchSection(false));
        btnCompleted.setOnClickListener(v -> switchSection(true));

        switchSection(false);

        adapter.setOnItemClickListener(task -> {
            taskViewModel.update(task);
            cancelAlarm(task);
            Toast.makeText(this, isShowingCompleted ? "Task updated!" : "Moved to Completed!", Toast.LENGTH_SHORT).show();
        });

        adapter.setOnDeleteClickListener(task -> {
            taskViewModel.delete(task);
            cancelAlarm(task);
            Toast.makeText(this, "Task Deleted from History", Toast.LENGTH_SHORT).show();
        });

        adapter.setOnEditClickListener(this::showEditTaskDialog);

        taskViewModel.getActiveTasks().observe(this, activeTasks -> updateProgress());
        taskViewModel.getCompletedTasks().observe(this, completedTasks -> updateProgress());

        searchBar.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) { filter(s.toString()); }
            @Override
            public void afterTextChanged(Editable s) {}
        });

        buttonAddTask.setOnClickListener(view -> showAddTaskDialog());
        setupSwipeToDelete(recyclerView);
    }

    private void filter(String text) {
        List<Task> filteredList = new ArrayList<>();
        for (Task item : currentTaskList) {
            if (item.getTitle().toLowerCase().contains(text.toLowerCase())) {
                filteredList.add(item);
            }
        }
        adapter.setTasks(filteredList);
    }

    private void switchSection(boolean showCompleted) {
        isShowingCompleted = showCompleted;
        if (showCompleted) {
            btnCompleted.setTextColor(ContextCompat.getColor(this, android.R.color.holo_purple));
            btnActive.setTextColor(ContextCompat.getColor(this, android.R.color.darker_gray));
            buttonAddTask.setVisibility(View.GONE);
        } else {
            btnActive.setTextColor(ContextCompat.getColor(this, android.R.color.holo_purple));
            btnCompleted.setTextColor(ContextCompat.getColor(this, android.R.color.darker_gray));
            buttonAddTask.setVisibility(View.VISIBLE);
        }

        taskViewModel.getActiveTasks().removeObservers(this);
        taskViewModel.getCompletedTasks().removeObservers(this);

        if (showCompleted) {
            taskViewModel.getCompletedTasks().observe(this, tasks -> {
                currentTaskList = tasks;
                if (isShowingCompleted) adapter.setTasks(tasks);
                updateProgress();
            });
        } else {
            taskViewModel.getActiveTasks().observe(this, tasks -> {
                currentTaskList = tasks;
                if (!isShowingCompleted) adapter.setTasks(tasks);
                updateProgress();
            });
        }
    }

    private void updateProgress() {
        taskViewModel.getActiveTasks().observe(this, activeTasks -> {
            taskViewModel.getCompletedTasks().observe(this, completedTasks -> {
                int activeCount = (activeTasks != null) ? activeTasks.size() : 0;
                int completedCount = (completedTasks != null) ? completedTasks.size() : 0;
                int total = activeCount + completedCount;

                textStats.setText("Pending: " + activeCount + " | Done: " + completedCount);

                if (total > 0) {
                    progressBar.setMax(total);
                    progressBar.setProgress(completedCount);
                } else {
                    progressBar.setProgress(0);
                }
            });
        });
    }

    private void setupSwipeToDelete(RecyclerView recyclerView) {
        new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override
            public boolean onMove(RecyclerView rv, RecyclerView.ViewHolder vh, RecyclerView.ViewHolder target) { return false; }
            @Override
            public void onSwiped(RecyclerView.ViewHolder viewHolder, int direction) {
                Task task = adapter.getTaskAt(viewHolder.getAdapterPosition());
                cancelAlarm(task);
                taskViewModel.delete(task);
                Toast.makeText(MainActivity.this, "Task Deleted", Toast.LENGTH_SHORT).show();
            }
        }).attachToRecyclerView(recyclerView);
    }

    private void showAddTaskDialog() {
        selectedReminderTime = 0;
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(60, 40, 60, 20);

        final EditText titleInput = new EditText(this);
        titleInput.setHint("Task Title");
        layout.addView(titleInput);

        final EditText descInput = new EditText(this);
        descInput.setHint("Description");
        layout.addView(descInput);

        final Spinner prioritySpinner = new Spinner(this);
        String[] priorities = {"High Priority", "Medium Priority", "Low Priority"};
        prioritySpinner.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, priorities));
        layout.addView(prioritySpinner);

        final Button setTimeButton = new Button(this);
        setTimeButton.setText("Set Reminder 🔔");
        layout.addView(setTimeButton);

        setTimeButton.setOnClickListener(v -> pickDateTime(setTimeButton, time -> selectedReminderTime = time));

        new AlertDialog.Builder(this)
                .setTitle("New Task")
                .setView(layout)
                .setPositiveButton("Save", (dialog, which) -> {
                    String title = titleInput.getText().toString();
                    if (!title.isEmpty()) {
                        Task newTask = new Task(title, descInput.getText().toString(), prioritySpinner.getSelectedItemPosition() + 1);
                        if (selectedReminderTime > System.currentTimeMillis()) {
                            newTask.setReminderTime(selectedReminderTime);
                            newTask.setReminderSet(true);
                            scheduleAlarm(newTask);
                        }
                        taskViewModel.insert(newTask);
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showEditTaskDialog(Task task) {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(60, 40, 60, 20);

        final EditText titleInput = new EditText(this);
        titleInput.setText(task.getTitle());
        layout.addView(titleInput);

        final EditText descInput = new EditText(this);
        descInput.setText(task.getDescription());
        layout.addView(descInput);

        final Spinner prioritySpinner = new Spinner(this);
        String[] priorities = {"High Priority", "Medium Priority", "Low Priority"};
        prioritySpinner.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, priorities));
        prioritySpinner.setSelection(task.getPriority() - 1);
        layout.addView(prioritySpinner);

        final Button setTimeButton = new Button(this);
        setTimeButton.setText(task.isReminderSet() ? "Change Reminder 🔔" : "Set Reminder 🔔");
        layout.addView(setTimeButton);

        final long[] updatedTime = {task.getReminderTime()};

        setTimeButton.setOnClickListener(v -> pickDateTime(setTimeButton, time -> updatedTime[0] = time));

        new AlertDialog.Builder(this)
                .setTitle("Edit Task")
                .setView(layout)
                .setPositiveButton("Update", (dialog, which) -> {
                    task.setTitle(titleInput.getText().toString());
                    task.setDescription(descInput.getText().toString());
                    task.setPriority(prioritySpinner.getSelectedItemPosition() + 1);
                    if (updatedTime[0] > System.currentTimeMillis()) {
                        task.setReminderTime(updatedTime[0]);
                        task.setReminderSet(true);
                        scheduleAlarm(task);
                    }
                    taskViewModel.update(task);
                })
                .setNegativeButton("Cancel", null).show();
    }

    private void pickDateTime(Button btn, OnTimePickedListener listener) {
        Calendar c = Calendar.getInstance();
        new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            Calendar selected = Calendar.getInstance();
            selected.set(year, month, dayOfMonth);
            new TimePickerDialog(this, (tView, hour, minute) -> {
                selected.set(Calendar.HOUR_OF_DAY, hour);
                selected.set(Calendar.MINUTE, minute);
                selected.set(Calendar.SECOND, 0);

                if (selected.getTimeInMillis() > System.currentTimeMillis()) {
                    listener.onTimePicked(selected.getTimeInMillis());
                    SimpleDateFormat sdf = new SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault());
                    btn.setText(sdf.format(selected.getTime()));
                } else {
                    Toast.makeText(this, "Pick a future time", Toast.LENGTH_SHORT).show();
                }
            }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), false).show();
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void scheduleAlarm(Task task) {
        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(this, ReminderReceiver.class);
        intent.putExtra("taskTitle", task.getTitle());

        PendingIntent pendingIntent = PendingIntent.getBroadcast(this, task.getTitle().hashCode(), intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        if (alarmManager != null) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, task.getReminderTime(), pendingIntent);
        }
    }

    private void cancelAlarm(Task task) {
        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(this, ReminderReceiver.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(this, task.getTitle().hashCode(), intent,
                PendingIntent.FLAG_NO_CREATE | PendingIntent.FLAG_IMMUTABLE);
        if (pendingIntent != null && alarmManager != null) alarmManager.cancel(pendingIntent);
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel("task_reminders", "Task Reminders", NotificationManager.IMPORTANCE_HIGH);
            channel.setDescription("Channel for Smart Daily Planner reminders");
            channel.enableVibration(true);
            channel.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);

            Uri alarmSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
            AudioAttributes audioAttributes = new AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .build();
            channel.setSound(alarmSound, audioAttributes);

            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) manager.createNotificationChannel(channel);
        }
    }

    private void checkNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, 101);
            }
        }
    }

    interface OnTimePickedListener {
        void onTimePicked(long time);
    }
}