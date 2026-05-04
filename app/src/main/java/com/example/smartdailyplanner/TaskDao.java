package com.example.smartdailyplanner;

import androidx.lifecycle.LiveData;
import androidx.room.*;
import java.util.List;

@Dao
public interface TaskDao {
    @Insert
    void insert(Task task);

    @Update
    void update(Task task);

    @Delete
    void delete(Task task);

    // 1. Fetch only Active Tasks (isCompleted = false)
    @Query("SELECT * FROM task_table WHERE isCompleted = 0 ORDER BY priority ASC")
    LiveData<List<Task>> getActiveTasks();

    // 2. Fetch only Completed Tasks (isCompleted = true)
    // Ordered by completionTime so the most recent finishes are at the top
    @Query("SELECT * FROM task_table WHERE isCompleted = 1 ORDER BY completionTime DESC")
    LiveData<List<Task>> getCompletedTasks();



}