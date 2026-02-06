package com.example.todo.service;

import com.example.todo.model.Todo;
import com.example.todo.model.User;
import com.example.todo.repository.TodoRepository;
import com.example.todo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TodoService {

    private final TodoRepository todoRepository;
    private final UserRepository userRepository;

    public List<Todo> getTodosForUser(String username) {
        User user = getUser(username);
        return todoRepository.findByUserId(user.getId());
    }

    public Todo createTodo(String username, Todo todo) {
        User user = getUser(username);
        todo.setUser(user);
        return todoRepository.save(todo);
    }

    public Todo updateTodo(Long id, Todo todoDetails, String username) {
        Todo todo = getTodoIfBelongsToUser(id, username);
        todo.setTitle(todoDetails.getTitle());
        todo.setDescription(todoDetails.getDescription());
        todo.setCompleted(todoDetails.isCompleted());
        return todoRepository.save(todo);
    }

    public void deleteTodo(Long id, String username) {
        Todo todo = getTodoIfBelongsToUser(id, username);
        todoRepository.delete(todo);
    }

    private User getUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
    }

    private Todo getTodoIfBelongsToUser(Long id, String username) {
        Todo todo = todoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Todo not found"));
        if (!todo.getUser().getUsername().equals(username)) {
            throw new RuntimeException("Access Denied");
        }
        return todo;
    }
}
