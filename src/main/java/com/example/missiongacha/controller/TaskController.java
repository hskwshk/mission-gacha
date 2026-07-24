package com.example.missiongacha.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.missiongacha.entity.Task;
import com.example.missiongacha.service.TaskService;

@Controller
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    // ---- ホーム画面 = ガチャ画面（結果なし） ----
    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("categories", taskService.findAllCategories());
        return "gacha";
    }

    // ---- ガチャを引く ----
    @PostMapping("/")
    public String draw(@RequestParam(required = false) String category, Model model) {
        Task result = taskService.drawGacha(category);
        model.addAttribute("result", result);
        model.addAttribute("attempted", true);
        model.addAttribute("categories", taskService.findAllCategories());
        model.addAttribute("selectedCategory", category);
        return "gacha";
    }

    // ---- 一覧画面（表示のみ） ----
    @GetMapping("/list")
    public String list(Model model) {
        model.addAttribute("tasks", taskService.findAll());
        return "list";
    }

    // ---- 登録画面表示 ----
    @GetMapping("/tasks/new")
    public String newForm(Model model) {
        model.addAttribute("newTask", new Task());
        return "register";
    }

    // ---- タスク登録 ----
    @PostMapping("/tasks")
    public String create(@ModelAttribute Task newTask) {
        taskService.save(newTask);
        return "redirect:/list";
    }

    // ---- 編集画面表示 ----
    @GetMapping("/tasks/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Task task = taskService.findById(id).orElseThrow();
        model.addAttribute("task", task);
        return "edit";
    }

    // ---- 編集内容の更新 ----
    @PostMapping("/tasks/{id}/edit")
    public String update(@PathVariable Long id, @ModelAttribute Task task) {
        task.setId(id);
        taskService.save(task);
        return "redirect:/list";
    }

    // ---- タスク削除 ----
    @PostMapping("/tasks/{id}/delete")
    public String delete(@PathVariable Long id) {
        taskService.deleteById(id);
        return "redirect:/list";
    }

    // ---- 検索・絞り込み画面 ----
    // @GetMapping("/search")
    // public String search(@RequestParam(required = false) String keyword,
    //                     @RequestParam(required = false) String category,
    //                     Model model) {
    //     model.addAttribute("categories", taskService.findAllCategories());
    //     model.addAttribute("keyword", keyword);
    //     model.addAttribute("selectedCategory", category);

    //     boolean hasKeyword = keyword != null && !keyword.isBlank();
    //     boolean hasCategory = category != null && !category.isBlank();
    //     boolean searched = hasKeyword || hasCategory;
    //     model.addAttribute("searched", searched);

    //     if (searched) {
    //         model.addAttribute("tasks", taskService.search(keyword, category));
    //     }
    //     return "search";
    // }

    // ---- 検索・絞り込み画面 ----
@GetMapping("/search")
public String search(@RequestParam(required = false) String keyword,
                    @RequestParam(required = false) String category,
                    @RequestParam(required = false) String submitted,
                    Model model) {
    model.addAttribute("categories", taskService.findAllCategories());
    model.addAttribute("keyword", keyword);
    model.addAttribute("selectedCategory", category);

    // フォームが一度でも送信されていれば検索実行とみなす。
    // キーワード・カテゴリの両方が未入力（＝「すべてのカテゴリ」のまま検索）でも
    // 全件を検索結果として表示する。
    boolean searched = submitted != null;
    model.addAttribute("searched", searched);

    if (searched) {
        model.addAttribute("tasks", taskService.search(keyword, category));
    }
    return "search";
}
}
