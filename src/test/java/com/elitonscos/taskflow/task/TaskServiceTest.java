package com.elitonscos.taskflow.task;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.elitonscos.taskflow.dto.TaskRequest;
import com.elitonscos.taskflow.dto.TaskResponse;
import com.elitonscos.taskflow.dto.TaskStatusRequest;
import com.elitonscos.taskflow.exception.ApiException;
import com.elitonscos.taskflow.user.User;
import com.elitonscos.taskflow.user.UserRepository;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private UserRepository userRepository;

    private TaskService taskService;
    private User author;

    @BeforeEach
    void setUp() {
        taskService = new TaskService(taskRepository, userRepository);
        author = new User("lead@example.com", "Team Lead", "hashed");
    }

    @Test
    void create_assigns_the_next_position_in_the_todo_column() {
        TaskRequest request = new TaskRequest("Write the proposal", "First draft", TaskPriority.HIGH, null, null);
        when(taskRepository.findByStatusOrderByPositionAsc(TaskStatus.TODO)).thenReturn(List.of(new Task(), new Task()));
        when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TaskResponse response = taskService.create(request, author);

        assertThat(response.title()).isEqualTo("Write the proposal");
        assertThat(response.position()).isEqualTo(2);
        assertThat(response.status()).isEqualTo("TODO");
    }

    @Test
    void create_resolves_the_assignee_when_one_is_given() {
        User assignee = new User("dev@example.com", "Dev", "hashed");
        TaskRequest request = new TaskRequest("Fix bug", null, null, 7L, null);
        when(userRepository.findById(7L)).thenReturn(Optional.of(assignee));
        when(taskRepository.findByStatusOrderByPositionAsc(TaskStatus.TODO)).thenReturn(List.of());
        when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TaskResponse response = taskService.create(request, author);

        assertThat(response.assignee()).isNotNull();
        assertThat(response.assignee().email()).isEqualTo("dev@example.com");
        assertThat(response.priority()).isEqualTo("MEDIUM");
    }

    @Test
    void create_rejects_an_unknown_assignee() {
        TaskRequest request = new TaskRequest("Fix bug", null, null, 99L, null);
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.create(request, author)).isInstanceOf(ApiException.class);
    }

    @Test
    void move_updates_status_and_position() {
        Task task = new Task();
        task.setId(3L);
        task.setCreatedBy(author);
        when(taskRepository.findById(3L)).thenReturn(Optional.of(task));
        when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TaskResponse response = taskService.move(3L, new TaskStatusRequest(TaskStatus.DONE, 1));

        assertThat(response.status()).isEqualTo("DONE");
        assertThat(response.position()).isEqualTo(1);
    }

    @Test
    void delete_removes_an_existing_task() {
        when(taskRepository.existsById(5L)).thenReturn(true);

        taskService.delete(5L);

        ArgumentCaptor<Long> captor = ArgumentCaptor.forClass(Long.class);
        verify(taskRepository).deleteById(captor.capture());
        assertThat(captor.getValue()).isEqualTo(5L);
    }

    @Test
    void delete_rejects_an_unknown_task() {
        when(taskRepository.existsById(404L)).thenReturn(false);

        assertThatThrownBy(() -> taskService.delete(404L)).isInstanceOf(ApiException.class);
    }

    @Test
    void due_date_is_preserved_when_provided() {
        Instant dueDate = Instant.parse("2026-12-01T10:00:00Z");
        TaskRequest request = new TaskRequest("Ship release", null, TaskPriority.LOW, null, dueDate);
        when(taskRepository.findByStatusOrderByPositionAsc(TaskStatus.TODO)).thenReturn(List.of());
        when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TaskResponse response = taskService.create(request, author);

        assertThat(response.dueDate()).isEqualTo(dueDate);
    }
}
