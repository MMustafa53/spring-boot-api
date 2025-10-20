package com.teknopar.teknoparcase.service;

import com.teknopar.teknoparcase.model.Profession;
import com.teknopar.teknoparcase.model.User;
import com.teknopar.teknoparcase.repository.ProfessionRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProfessionService {

    private final ProfessionRepository professionRepository;

    public Page<Profession> searchProfessions(String name, int page, int size) {
        PageRequest pageable = PageRequest.of(page, size);

        return professionRepository.findByName(name, pageable);
    }

    public Page<Profession> listAllProfessions(int page, int size) {
        PageRequest pageable = PageRequest.of(page, size);

        return professionRepository.findAll(pageable);
    }

    public Profession createProfession(Profession profession) {
        PageRequest pageable = PageRequest.of(0, 1);
        Page<Profession> existingProfession = professionRepository.findByName(profession.getName(), pageable);

        if (!existingProfession.isEmpty()) {
            throw new IllegalArgumentException("Bu meslek zaten mevcut: " + profession.getName());
        }
        return professionRepository.save(profession);
    }

    @Transactional
    public Profession updateProfession(UUID id, Profession professionDetails) {
        Profession existingProfession = professionRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Meslek bulunamadı: " + id));

        PageRequest pageable = PageRequest.of(0, 1);
        Page<Profession> professionWithNewName = professionRepository.findByName(professionDetails.getName(), pageable);
        if (!professionWithNewName.isEmpty()) {
            throw new IllegalArgumentException("Bu meslek adı zaten başka bir kayıtta kullanılıyor: " + professionDetails.getName());
        }

        existingProfession.setName(professionDetails.getName());

        return professionRepository.save(existingProfession);
    }

    @Transactional
    public void deleteProfession(UUID id) {
        Profession professionToDelete = professionRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Meslek bulunamadı: " + id));

        for (User user : professionToDelete.getUsers()) {
            user.getProfessions().remove(professionToDelete);
        }

        professionRepository.deleteById(id);
    }

    public Optional<Profession> getProfessionWithUsers(UUID id) {
        return professionRepository.findByIdWithUsers(id);
    }

    public List<Profession> listAllProfessionsWithUsers() {
        return professionRepository.findAllWithUsers();
    }

    @Transactional
    public Page<Profession> listAllProfessionsWithUsers(int page, int size, String sortBy, String direction) {
        Sort sort = direction.equalsIgnoreCase(Sort.Direction.ASC.name()) ?
                Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Profession> professionPage = professionRepository.findAll(pageable);

        List<UUID> professionIds = professionPage.getContent().stream()
                .map(Profession::getId)
                .collect(Collectors.toList());

        List<Profession> professionsWithUsers = professionRepository.findAllWithUsersByIds(professionIds);

        return new PageImpl<>(professionsWithUsers, pageable, professionPage.getTotalElements());
    }
}
