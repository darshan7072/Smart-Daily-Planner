package com.example.smartdailyplanner;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import java.util.List;

public class TaskViewModel extends AndroidViewModel {
    private TaskRepository repository;
    private LiveData<List<Task>> allTasks;

    public TaskViewModel(@NonNull Application application) {
        super(application);
        repository = new TaskRepository(application);
        allTasks = repository.getAllTasks();
    }

    public void insert(Task task) {
        repository.insert(task);
    }

    public void update(Task task) {
        repository.update(task);
    }

    public void delete(Task task) {
        repository.delete(task);
    }

    // Returns tasks that are NOT completed (Active)
    public LiveData<List<Task>> getActiveTasks() {
        return repository.getActiveTasks();
    }

    // Returns tasks that ARE completed (History)
    public LiveData<List<Task>> getCompletedTasks() {
        return repository.getCompletedTasks();
    }

    // NEW: Useful for the "Search" feature if you ever want to search
    // across the entire database regardless of section.
    public LiveData<List<Task>> getAllTasks() {
        return allTasks;
    }
}