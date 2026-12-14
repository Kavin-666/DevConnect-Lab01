package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.mapper.DeveloperMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;
    private final DeveloperMapper developerMapper;

    public DeveloperServiceImpl(
            DeveloperRepository developerRepository,
            SkillRepository skillRepository,
            DeveloperMapper developerMapper) {
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
        this.developerMapper = developerMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getAllDevelopers() {
        return developerRepository.findAll().stream()
                .map(developerMapper::toResponseDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponseDTO getDeveloperByID(Long developerId) {
        Developer developer = developerRepository.findById(developerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Developer not found with id: " + developerId));
        return developerMapper.toResponseDTO(developer);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getDevelopersBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Skill query parameter is required");
        }
        return developerRepository.findDevelopersBySkill(skill.trim()).stream()
                .map(developerMapper::toResponseDTO)
                .toList();
    }

    @Override
    @Transactional
    public DeveloperResponseDTO addDeveloper(CreateDeveloperRequestDTO requestDTO) {
        validateRequiredFields(requestDTO.getName(), requestDTO.getEmail(), requestDTO.getPhoneNumber(), requestDTO.getBio());
        checkUniqueConstraints(null, requestDTO.getEmail(), requestDTO.getPhoneNumber(),
                requestDTO.getGitHubUrl(), requestDTO.getLinkedInUrl());

        List<Skill> skills = resolveSkills(requestDTO.getSkillIds());
        Developer newDeveloper = developerMapper.toEntity(requestDTO, skills);
        Developer savedDeveloper = developerRepository.save(newDeveloper);
        return developerMapper.toResponseDTO(savedDeveloper);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO replaceDeveloper(Long developerId, UpdateDeveloperRequestDTO requestDTO) {
        Developer existing = developerRepository.findById(developerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Developer not found with id: " + developerId));

        validateRequiredFields(requestDTO.getName(), requestDTO.getEmail(), requestDTO.getPhoneNumber(), requestDTO.getBio());
        checkUniqueConstraints(developerId, requestDTO.getEmail(), requestDTO.getPhoneNumber(),
                requestDTO.getGitHubUrl(), requestDTO.getLinkedInUrl());

        existing.setName(requestDTO.getName());
        existing.setEmail(requestDTO.getEmail());
        existing.setPhoneNumber(requestDTO.getPhoneNumber());
        existing.setBio(requestDTO.getBio());
        existing.setCity(requestDTO.getCity());
        existing.setYearsOfExperience(requestDTO.getYearsOfExperience());
        existing.setGithubInURL(requestDTO.getGitHubUrl());
        existing.setLinkedInURL(requestDTO.getLinkedInUrl());
        existing.setSkills(resolveSkills(requestDTO.getSkillIds()));

        Developer saved = developerRepository.save(existing);
        return developerMapper.toResponseDTO(saved);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO updateDeveloper(Long developerId, PatchDeveloperRequestDTO requestDTO) {
        Developer existing = developerRepository.findById(developerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Developer not found with id: " + developerId));

        checkUniqueConstraints(developerId, requestDTO.getEmail(), requestDTO.getPhoneNumber(),
                requestDTO.getGitHubUrl(), requestDTO.getLinkedInUrl());

        if (requestDTO.getName() != null) {
            existing.setName(requestDTO.getName());
        }
        if (requestDTO.getEmail() != null) {
            existing.setEmail(requestDTO.getEmail());
        }
        if (requestDTO.getPhoneNumber() != null) {
            existing.setPhoneNumber(requestDTO.getPhoneNumber());
        }
        if (requestDTO.getBio() != null) {
            existing.setBio(requestDTO.getBio());
        }
        if (requestDTO.getCity() != null) {
            existing.setCity(requestDTO.getCity());
        }
        if (requestDTO.getYearsOfExperience() != null) {
            existing.setYearsOfExperience(requestDTO.getYearsOfExperience());
        }
        if (requestDTO.getGitHubUrl() != null) {
            existing.setGithubInURL(requestDTO.getGitHubUrl());
        }
        if (requestDTO.getLinkedInUrl() != null) {
            existing.setLinkedInURL(requestDTO.getLinkedInUrl());
        }
        if (requestDTO.getSkillIds() != null) {
            existing.setSkills(resolveSkills(requestDTO.getSkillIds()));
        }

        Developer saved = developerRepository.save(existing);
        return developerMapper.toResponseDTO(saved);
    }

    private void validateRequiredFields(String name, String email, String phoneNumber, String bio) {
        if (isBlank(name) || isBlank(email) || isBlank(phoneNumber) || isBlank(bio)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "name, email, phoneNumber, and bio are required");
        }
    }

    private void checkUniqueConstraints(
            Long currentDeveloperId,
            String email,
            String phoneNumber,
            String gitHubUrl,
            String linkedInUrl) {

        if (email != null) {
            developerRepository.findByEmail(email)
                    .filter(d -> !Objects.equals(d.getDeveloperId(), currentDeveloperId))
                    .ifPresent(d -> {
                        throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already in use: " + email);
                    });
        }
        if (phoneNumber != null) {
            developerRepository.findByPhoneNumber(phoneNumber)
                    .filter(d -> !Objects.equals(d.getDeveloperId(), currentDeveloperId))
                    .ifPresent(d -> {
                        throw new ResponseStatusException(HttpStatus.CONFLICT, "Phone number already in use: " + phoneNumber);
                    });
        }
        if (gitHubUrl != null && !gitHubUrl.isBlank()) {
            developerRepository.findByGithubInURL(gitHubUrl)
                    .filter(d -> !Objects.equals(d.getDeveloperId(), currentDeveloperId))
                    .ifPresent(d -> {
                        throw new ResponseStatusException(HttpStatus.CONFLICT, "GitHub URL already in use: " + gitHubUrl);
                    });
        }
        if (linkedInUrl != null && !linkedInUrl.isBlank()) {
            developerRepository.findByLinkedInURL(linkedInUrl)
                    .filter(d -> !Objects.equals(d.getDeveloperId(), currentDeveloperId))
                    .ifPresent(d -> {
                        throw new ResponseStatusException(HttpStatus.CONFLICT, "LinkedIn URL already in use: " + linkedInUrl);
                    });
        }
    }

    private List<Skill> resolveSkills(List<Long> skillIds) {
        if (skillIds == null || skillIds.isEmpty()) {
            return new ArrayList<>();
        }
        List<Skill> found = skillRepository.findAllById(skillIds);
        if (found.size() != skillIds.stream().distinct().count()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "One or more skill IDs were not found");
        }
        return found;
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
