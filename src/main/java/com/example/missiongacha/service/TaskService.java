package com.example.missiongacha.service;

import java.util.List;
import java.util.Optional;
import java.util.Random;

import org.springframework.stereotype.Service;

import com.example.missiongacha.entity.Task;
import com.example.missiongacha.repository.TaskRepository;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final Random random = new Random();

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    public List<Task> findAll() {
        return taskRepository.findAll();
    }

    /**
     * キーワード（タスク名部分一致）またはカテゴリで絞り込んだ一覧を返す。
     * どちらも指定が無ければ全件を返す。
     */
    public List<Task> search(String keyword, String category) {
        boolean hasKeyword = keyword != null && !keyword.isBlank();
        boolean hasCategory = category != null && !category.isBlank();

        if (hasKeyword) {
            List<Task> byName = taskRepository.findByTaskNameContainingIgnoreCase(keyword.trim());
            if (hasCategory) {
                return byName.stream().filter(t -> category.equals(t.getCategory())).toList();
            }
            return byName;
        }
        if (hasCategory) {
            return taskRepository.findByCategory(category);
        }
        return taskRepository.findAll();
    }

    public Task save(Task task) {
        return taskRepository.save(task);
    }

    public Optional<Task> findById(Long id) {
        return taskRepository.findById(id);
    }

    public void deleteById(Long id) {
        taskRepository.deleteById(id);
    }

    /**
     * ガチャを引く。カテゴリ指定があればそのカテゴリの中からランダムに1件選ぶ。
     * 対象タスクが1件もなければ null を返す。
     */
    public Task drawGacha(String category) {
        List<Task> pool = (category != null && !category.isBlank())
                ? taskRepository.findByCategory(category)
                : taskRepository.findAll();

        if (pool.isEmpty()) {
            return null;
        }
        int index = random.nextInt(pool.size());
        return pool.get(index);
    }

    /**
     * 登録済みタスクから重複のないカテゴリ一覧を作る（絞り込みプルダウン用）。
     */
    public List<String> findAllCategories() {
        return taskRepository.findAll().stream()
                .map(Task::getCategory)
                .filter(c -> c != null && !c.isBlank())
                .distinct()
                .sorted()
                .toList();
    }
}
