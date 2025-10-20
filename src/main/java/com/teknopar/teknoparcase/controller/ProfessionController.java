package com.teknopar.teknoparcase.controller;

import com.teknopar.teknoparcase.dto.ProfessionResponse;
import com.teknopar.teknoparcase.dto.UserSummary;
import com.teknopar.teknoparcase.model.Profession;
import com.teknopar.teknoparcase.service.ProfessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/professions")
@RequiredArgsConstructor
public class ProfessionController {

    private final ProfessionService professionService;

    @GetMapping("/search")
    public ResponseEntity<Page<ProfessionResponse>> searchProfessions(
            @RequestParam String name,
            @RequestParam(defaultValue = "0") int page, // Varsayılan sayfa 0
            @RequestParam(defaultValue = "10") int size) { // Varsayılan boyut 10
        Page<Profession> professionPage = professionService.searchProfessions(name, page, size);

        Page<ProfessionResponse> responsePage = professionPage.map(this::convertToResponse);
        return ResponseEntity.ok(responsePage);
    }

    @GetMapping("/")
    public ResponseEntity<Page<ProfessionResponse>> listProfessions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "ASC") String direction) {

        Page<Profession> professionPage = professionService.listAllProfessionsWithUsers(page, size, sortBy, direction);

        Page<ProfessionResponse> responsePage = professionPage.map(this::convertToResponse);
        return ResponseEntity.ok(responsePage);
    }

    private ProfessionResponse convertToResponse(Profession profession) {
        Set<UserSummary> userSummaries = profession.getUsers().stream()
                .map(user -> new UserSummary(user.getId(), user.getFirstName(), user.getLastName()))
                .collect(Collectors.toSet());

        return new ProfessionResponse(
                profession.getId(),
                profession.getName(),
                userSummaries
        );
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Profession> createProfession(@RequestBody Profession profession) {
        Profession savedProfession = professionService.createProfession(profession);
        return new ResponseEntity<>(savedProfession, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Profession> updateProfession(
            @PathVariable UUID id,
            @RequestBody Profession professionDetails) {
        Profession updatedProfession = professionService.updateProfession(id, professionDetails);
        return ResponseEntity.ok(updatedProfession);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteProfession(@PathVariable UUID id) {
        professionService.deleteProfession(id);
        return ResponseEntity.noContent().build();
    }
}