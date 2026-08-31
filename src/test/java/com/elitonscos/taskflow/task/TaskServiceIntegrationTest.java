package com.elitonscos.taskflow.task;

import static org.assertj.core.api.Assertions.assertThat;

import com.elitonscos.taskflow.dto.TaskRequest;
import com.elitonscos.taskflow.dto.TaskResponse;
import com.elitonscos.taskflow.user.User;
import com.elitonscos.taskflow.user.UserRepository;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class TaskServiceIntegrationTest {

    @Autowired
    private TaskService taskService;

    @Autowired
    private UserRepository userRepository;

    @Test
    void listAll_serializes_lazy_associations_after_the_write_transaction_has_closed() {
        User author = userRepository.save(new User("author@example.com", "Author", "hashed"));
        User assignee = userRepository.save(new User("assignee@example.com", "Assignee", "hashed"));

        TaskResponse created = taskService.create(
                new TaskRequest("Ship the release " + System.nanoTime(), null, TaskPriority.HIGH, assignee.getId(), null),
                author);

        List<TaskResponse> tasks = taskService.listAll();

        TaskResponse found = tasks.stream()
                .filter(task -> task.id().equals(created.id()))
                .findFirst()
                .orElseThrow();

        assertThat(found.createdBy().email()).isEqualTo("author@example.com");
        assertThat(found.assignee().email()).isEqualTo("assignee@example.com");
    }
}
