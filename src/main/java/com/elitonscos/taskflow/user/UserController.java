package com.elitonscos.taskflow.user;

import com.elitonscos.taskflow.dto.UserResponse;
import com.elitonscos.taskflow.security.CustomUserDetails;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserRepository userRepository;
    private final FileStorageService fileStorageService;

    public UserController(UserRepository userRepository, FileStorageService fileStorageService) {
        this.userRepository = userRepository;
        this.fileStorageService = fileStorageService;
    }

    @GetMapping("/me")
    public UserResponse me(@AuthenticationPrincipal CustomUserDetails principal) {
        return UserResponse.from(principal.getUser());
    }

    @GetMapping
    public List<UserResponse> list() {
        return userRepository.findAll().stream().map(UserResponse::from).toList();
    }

    @PostMapping("/me/avatar")
    public UserResponse uploadAvatar(
            @AuthenticationPrincipal CustomUserDetails principal, @RequestParam("file") MultipartFile file) {
        User user = principal.getUser();
        user.setAvatarUrl(fileStorageService.storeAvatar(file));
        userRepository.save(user);
        return UserResponse.from(user);
    }
}
