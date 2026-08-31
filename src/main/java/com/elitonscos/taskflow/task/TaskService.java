package com.elitonscos.taskflow.task;

import com.elitonscos.taskflow.dto.TaskRequest;
import com.elitonscos.taskflow.dto.TaskResponse;
import com.elitonscos.taskflow.dto.TaskStatusRequest;
import com.elitonscos.taskflow.exception.ApiException;
import com.elitonscos.taskflow.user.User;
import com.elitonscos.taskflow.user.UserRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    public TaskService(TaskRepository taskRepository, UserRepository userRepository) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<TaskResponse> listAll() {
        return taskRepository.findAllByOrderByStatusAscPositionAsc().stream()
                .map(TaskResponse::from)
                .toList();
    }

    @Transactional
    public TaskResponse create(TaskRequest request, User createdBy) {
        Task task = new Task();
        applyRequest(task, request);
        task.setCreatedBy(createdBy);
        task.setPosition(nextPosition(TaskStatus.TODO));
        return TaskResponse.from(taskRepository.save(task));
    }

    @Transactional
    public TaskResponse update(Long id, TaskRequest request) {
        Task task = findOrThrow(id);
        applyRequest(task, request);
        return TaskResponse.from(taskRepository.save(task));
    }

    @Transactional
    public TaskResponse move(Long id, TaskStatusRequest request) {
        Task task = findOrThrow(id);
        task.setStatus(request.status());
        task.setPosition(request.position());
        return TaskResponse.from(taskRepository.save(task));
    }

    @Transactional
    public void delete(Long id) {
        if (!taskRepository.existsById(id)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Task " + id + " not found");
        }
        taskRepository.deleteById(id);
    }

    private void applyRequest(Task task, TaskRequest request) {
        task.setTitle(request.title());
        task.setDescription(request.description());
        task.setPriority(request.priority() != null ? request.priority() : TaskPriority.MEDIUM);
        task.setDueDate(request.dueDate());

        if (request.assigneeId() != null) {
            User assignee = userRepository
                    .findById(request.assigneeId())
                    .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Assignee not found"));
            task.setAssignee(assignee);
        } else {
            task.setAssignee(null);
        }
    }

    private int nextPosition(TaskStatus status) {
        return taskRepository.findByStatusOrderByPositionAsc(status).size();
    }

    private Task findOrThrow(Long id) {
        return taskRepository
                .findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Task " + id + " not found"));
    }
}
