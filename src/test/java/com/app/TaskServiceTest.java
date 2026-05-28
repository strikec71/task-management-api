package com.app;

import com.app.dto.TaskRequest;
import com.app.model.Task;
import com.app.model.TaskStatus;
import com.app.model.User;
import com.app.repository.TaskRepository;
import com.app.repository.UserRepository;
import com.app.service.TaskService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private TaskService taskService;

    private User currentUser;

    @BeforeEach
    void setUp() {
        currentUser = new User();
        currentUser.setId(1L);
        currentUser.setEmail("test@test.com");

        Authentication authentication = mock(Authentication.class);
        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn("test@test.com");
        SecurityContextHolder.setContext(securityContext);

        when(userRepository.findByEmail("test@test.com"))
                .thenReturn(Optional.of(currentUser));
    }

    @Test
    void create_success() {
        TaskRequest request = new TaskRequest();
        request.setTitle("Test task");
        request.setDescription("Description");

        Task savedTask = Task.builder()
                .id(1L)
                .title("Test task")
                .description("Description")
                .status(TaskStatus.TODO)
                .owner(currentUser)
                .build();

        when(taskRepository.save(any())).thenReturn(savedTask);

        Task result = taskService.create(request);

        assertNotNull(result);
        assertEquals("Test task", result.getTitle());
        assertEquals(TaskStatus.TODO, result.getStatus());
        verify(taskRepository, times(1)).save(any());
    }

    @Test
    void delete_accessDenied_throwsException() {
        User otherUser = new User();
        otherUser.setId(2L);

        Task task = Task.builder()
                .id(1L)
                .title("Other's task")
                .status(TaskStatus.TODO)
                .owner(otherUser)
                .build();

        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> taskService.delete(1L));

        assertEquals("Access denied", ex.getMessage());
    }
}