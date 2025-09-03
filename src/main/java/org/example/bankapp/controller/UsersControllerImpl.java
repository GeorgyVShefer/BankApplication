package org.example.bankapp.controller;

import org.example.bankapp.dto.UserRequestDto;
import org.example.bankapp.dto.UserResponseDto;
import org.example.bankapp.service.UserServiceImpl;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import static org.springframework.http.ResponseEntity.ok;


@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class UsersControllerImpl {
    private final UserServiceImpl userService;


    /**
     * Создать пользователя.
     */
    @PostMapping()
    public ResponseEntity<UserResponseDto> addUsers(@RequestBody @Valid UserRequestDto userRequestDto) {
        return ok(userService.createUser(userRequestDto));
    }

    /**
     * Получить пользователя по id.
     */
    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDto> getUser(@PathVariable Long id) {
        return ok(userService.getUserById(id));
    }

    /**
     * Обновить пользователя.
     */
    @PutMapping("/{id}")
    public ResponseEntity<UserResponseDto> updateUser(@PathVariable Long id,
                                                      @Valid @RequestBody UserRequestDto requestDto) {
        return ok(userService.updateUser(id, requestDto));
    }

    /**
     * Удалить пользователя.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteById(id);
        return ok().build();
    }
}
