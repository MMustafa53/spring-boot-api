package com.teknopar.teknoparcase.controller;

import com.teknopar.teknoparcase.dto.PagedResponse;
import com.teknopar.teknoparcase.model.User;
import com.teknopar.teknoparcase.service.UserService;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.repository.query.Param;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.Parameter;
import com.teknopar.teknoparcase.dto.CreateUserRequest;
import com.teknopar.teknoparcase.dto.UserResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.OffsetDateTime;
import java.util.UUID;
import java.util.stream.Collectors;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@Tag(name = "Kullanıcı Yönetimi", description = "Kullanıcı işlemleri için API'ler")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @Operation(summary = "Kullanıcı Arama", description = "TC Kimlik Numarası ve/veya isme göre kullanıcıları arar.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Kullanıcılar başarıyla bulundu",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = User.class))),
            @ApiResponse(responseCode = "404", description = "Hiçbir kullanıcı bulunamadı", content = @Content)
    })
    @GetMapping("/search")
    public ResponseEntity<PagedResponse<UserResponse>> searchUsers(
            @Parameter(description = "Aranacak TC Kimlik Numarası parçası", example = "12345")
            @RequestParam(required = false) String nationalId,

            @Parameter(description = "Aranacak isim parçası (büyük/küçük harf duyarsız)", example = "ali")
            @RequestParam(required = false) String name,

            @Parameter(description = "Sayfa sayısı", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Sayfada dönecek kullanıcı sayısı", example = "10,20,50")
            @RequestParam(defaultValue = "10") int size )
    {
        Page<User> userPage = userService.searchUsers(nationalId, name, page, size);
        List<UserResponse> userResponses = userPage.getContent().stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
        PagedResponse<UserResponse> pagedResponse = new PagedResponse<>(
                userResponses,
                page,
                size,
                userPage.getTotalElements(),
                userPage.getTotalPages(),
                userPage.isLast()
        );
        return ResponseEntity.ok(pagedResponse);
    }

    @GetMapping("/")
    public ResponseEntity<PagedResponse<UserResponse>> listUsers(
            @Parameter(description = "Sayfa sayısı", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Sayfada dönecek kullanıcı sayısı", example = "10")
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "username") String sortBy,
            @RequestParam(defaultValue = "ASC") String direction)
    {
        Page<User> userPage = userService.listAllUsers(page, size, sortBy, direction);
        List<UserResponse> userResponses = userPage.getContent().stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
        PagedResponse<UserResponse> pagedResponse = new PagedResponse<>(
                userResponses,
                page,
                size,
                userPage.getTotalElements(),
                userPage.getTotalPages(),
                userPage.isLast()
        );
        return ResponseEntity.ok(pagedResponse);
    }

    private UserResponse convertToResponse(User user) {
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setUsername(user.getUsername());
        response.setEmail(user.getEmail());
        response.setNationalId(user.getNationalId());
        response.setRoles(user.getRoles().stream().map(role -> role.getName().name()).collect(Collectors.toSet()));
        response.setProfessions(user.getProfessions().stream().map(p -> p.getName()).collect(Collectors.toSet()));
        return response;
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponse> getUserById(@PathVariable UUID id) {
        User user = userService.getUserById(id);
        return ResponseEntity.ok(convertToResponse(user));
    }

    @PostMapping("/")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponse> createUser(@RequestBody CreateUserRequest request) {
        User newUser = userService.createUser(request);
        return new ResponseEntity<>(convertToResponse(newUser), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponse> updateUser(@PathVariable UUID id, @RequestBody CreateUserRequest request) {
        User updatedUser = userService.updateUser(id, request);
        return ResponseEntity.ok(convertToResponse(updatedUser));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteUser(@PathVariable UUID id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> userProfession(
            @PathVariable UUID id,
            @RequestParam() String  professionName
    ) {
        userService.addProfessionToUser(id, professionName);
        return ResponseEntity.noContent().build();
    }

}
