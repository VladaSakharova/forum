package com.example.forum.controller;

import com.example.forum.model.Topic;
import com.example.forum.service.PostService;
import com.example.forum.service.TopicService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class ForumController {

    private final TopicService topicService;
    private final PostService postService;

    @Autowired
    public ForumController(TopicService topicService, PostService postService) {
        this.topicService = topicService;
        this.postService = postService;
    }

    private String getRole(HttpSession session) {
        Object r = session.getAttribute("role");
        return r != null ? r.toString() : "GUEST";
    }

    @PostMapping("/switch-role")
    public String switchRole(@RequestParam String role, HttpSession session) {
        session.setAttribute("role", role);
        return "redirect:/";
    }

    @GetMapping("/")
    public String index(Model model, HttpSession session) {
        model.addAttribute("role", getRole(session));
        model.addAttribute("title", topicService.getForumTitle());
        model.addAttribute("beansDemo", topicService.getBeansDemo());
        model.addAttribute("topics", topicService.getAll());
        return "index";
    }

    @GetMapping("/topic/{id}")
    public String viewTopic(@PathVariable Long id, Model model, HttpSession session) {
        return topicService.findById(id).map(topic -> {
            model.addAttribute("role", getRole(session));
            model.addAttribute("topic", topic);
            model.addAttribute("posts", postService.findByTopicId(id));
            return "topic";
        }).orElse("redirect:/");
    }

    @PostMapping("/topic/{id}/post")
    public String addPost(@PathVariable Long id, @RequestParam String content, HttpSession session) {
        String role = getRole(session);
        if ("USER".equals(role) || "ADMIN".equals(role)) {
            postService.addPost(id, content, role.equals("ADMIN") ? "Адмін" : "Користувач");
        }
        return "redirect:/topic/" + id;
    }

    @GetMapping("/topic/create")
    public String createForm(Model model) {
        model.addAttribute("topic", new Topic());
        return "topic-form";
    }

    @GetMapping("/topic/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        return topicService.findById(id).map(t -> {
            model.addAttribute("topic", t);
            return "topic-form";
        }).orElse("redirect:/");
    }

    @PostMapping("/topic/save")
    public String saveTopic(@ModelAttribute Topic topic, HttpSession session) {
        if ("ADMIN".equals(getRole(session))) topicService.save(topic);
        return "redirect:/";
    }

    @PostMapping("/topic/delete/{id}")
    public String deleteTopic(@PathVariable Long id, HttpSession session) {
        if ("ADMIN".equals(getRole(session))) topicService.deleteById(id);
        return "redirect:/";
    }
}