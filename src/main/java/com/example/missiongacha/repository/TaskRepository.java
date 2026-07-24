package com.example.missiongacha.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.missiongacha.entity.Task;

public interface TaskRepository extends JpaRepository<Task, Long> {

    // タスク名であいまい検索
    List<Task> findByTaskNameContainingIgnoreCase(String keyword);

    // カテゴリで絞り込み
    List<Task> findByCategory(String category);
}
