package com.appsdeveloperblog.todo.demo.controller;

import com.appsdeveloperblog.todo.demo.dto.CreateTodoDto;
import com.appsdeveloperblog.todo.demo.dto.TodoResponseDto;
import com.appsdeveloperblog.todo.demo.dto.UpdateTodoDto;
import com.appsdeveloperblog.todo.demo.service.CustomUserDetailsService;
import com.appsdeveloperblog.todo.demo.service.TodoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TodoController.class)
class TodoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TodoService todoService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    void createTodo_withoutCsrfToken_isAllowed() throws Exception {
        final CreateTodoDto request = new CreateTodoDto("Buy milk", LocalDate.of(2026, 8, 22));
        final TodoResponseDto response = new TodoResponseDto(1L, "Buy milk", false, request.dueDate());
        when(todoService.createTodo("john@example.com", request)).thenReturn(response);

        mockMvc.perform(post("/todos")
                        .with(user("john@example.com"))
                        .principal(() -> "john@example.com")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Buy milk","dueDate":"2026-08-22"}
                                """))
                .andExpect(status().isCreated());

        verify(todoService).createTodo("john@example.com", request);
    }

    @Test
    void updateTodo_withoutCsrfToken_isAllowed() throws Exception {
        final UpdateTodoDto request = new UpdateTodoDto("Buy milk", LocalDate.of(2026, 8, 23), true);
        final TodoResponseDto response = new TodoResponseDto(1L, "Buy milk", true, request.dueDate());
        when(todoService.updateTodo("john@example.com", 1L, request.title(), request.dueDate(), request.completed()))
                .thenReturn(response);

        mockMvc.perform(put("/todos/1")
                        .with(user("john@example.com"))
                        .principal(() -> "john@example.com")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Buy milk","dueDate":"2026-08-23","completed":true}
                                """))
                .andExpect(status().isOk());

        verify(todoService).updateTodo("john@example.com", 1L, request.title(), request.dueDate(), request.completed());
    }

    @Test
    void deleteTodo_withoutCsrfToken_isAllowed() throws Exception {
        doNothing().when(todoService).deleteTodo("john@example.com", 1L);

        mockMvc.perform(delete("/todos/1")
                        .with(user("john@example.com"))
                        .principal(() -> "john@example.com"))
                .andExpect(status().isNoContent());

        verify(todoService).deleteTodo("john@example.com", 1L);
    }
}
