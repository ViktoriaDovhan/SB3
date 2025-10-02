package com.football.ua.controller;

import com.football.ua.exception.NotFoundException;
import com.football.ua.model.Post;
import com.football.ua.model.Topic;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/forum")
public class ForumController {
    private static final Map<Long, Topic> topics = new LinkedHashMap<>();
    private static final Map<Long, List<Post>> posts = new LinkedHashMap<>();
    private static long topicId = 1;
    private static long postId = 1;

    @GetMapping("/topics")
    public List<Topic> listTopics() { return new ArrayList<>(topics.values()); }

    @PostMapping("/topics")
    @ResponseStatus(HttpStatus.CREATED)
    public Topic createTopic(@RequestBody Topic body) {
        body.id = topicId++;
        topics.put(body.id, body);
        posts.put(body.id, new ArrayList<>());
        return body;
    }

    @DeleteMapping("/topics/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTopic(@PathVariable Long id) {
        if (!topics.containsKey(id)) throw new NotFoundException("Topic not found");
        topics.remove(id); posts.remove(id);
    }

    @GetMapping("/topics/{id}/posts")
    public List<Post> listPosts(@PathVariable Long id) {
        if (!posts.containsKey(id)) throw new NotFoundException("Topic not found");
        return posts.get(id);
    }

    @PostMapping("/topics/{id}/posts")
    @ResponseStatus(HttpStatus.CREATED)
    public Post addPost(@PathVariable Long id, @RequestBody Post body) {
        if (!posts.containsKey(id)) throw new NotFoundException("Topic not found");
        body.id = postId++; body.topicId = id;
        posts.get(id).add(body);
        return body;
    }
}
