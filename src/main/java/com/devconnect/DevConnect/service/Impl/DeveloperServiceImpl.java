package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperSummaryResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.exception.BadRequestException;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillResolverService skillResolverService;

    public DeveloperServiceImpl(
            DeveloperRepository developerRepository,
            SkillResolverService skillResolverService) {
        this.developerRepository = developerRepository;
        this.skillResolverService = skillResolverService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperSummaryResponseDTO> getAllDevelopers() {
        return developerRepository.findAll()
                .stream()
                .map(DeveloperSummaryResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponseDTO getDeveloperById(Long developerId) {
        Developer developer = findDeveloperOrThrow(developerId);
        return DeveloperResponseDTO.from(developer);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperSummaryResponseDTO> getDevelopersBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            throw new BadRequestException("Skill query parameter must not be blank");
        }
        return developerRepository.getDeveloperBySkill(skill.trim())
                .stream()
                .map(DeveloperSummaryResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional
    public DeveloperResponseDTO createDeveloper(CreateDeveloperRequestDTO dto) {
        String email = dto.getEmail().trim();
        String phoneNumber = dto.getPhoneNumber().trim();

        if (developerRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException("Developer", "email", email);
        }
        if (developerRepository.existsByPhoneNumber(phoneNumber)) {
            throw new DuplicateResourceException("Developer", "phoneNumber", phoneNumber);
        }

        Developer newDeveloper = new Developer();
        newDeveloper.setName(dto.getName().trim());
        newDeveloper.setEmail(email);
        newDeveloper.setPhoneNumber(phoneNumber);
        newDeveloper.setBio(dto.getBio().trim());
        newDeveloper.setGitHubURL(ServiceSupport.trimToNull(dto.getGithubUrl()));
        newDeveloper.setLinkedInURL(ServiceSupport.trimToNull(dto.getLinkedInUrl()));
        newDeveloper.setYearsOfExperience(dto.getYearsOfExperience());
        newDeveloper.setSkills(skillResolverService.resolveSkills(dto.getSkills()));

        Developer savedDeveloper = developerRepository.save(newDeveloper);
        return DeveloperResponseDTO.from(savedDeveloper);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO replaceDeveloper(Long developerId, UpdateDeveloperRequestDTO dto) {
        Developer existing = findDeveloperOrThrow(developerId);

        String email = dto.getEmail().trim();
        String phoneNumber = dto.getPhoneNumber().trim();

        if (developerRepository.existsByEmailIgnoreCaseAndDeveloperIdNot(email, developerId)) {
            throw new DuplicateResourceException("Developer", "email", email);
        }
        if (developerRepository.existsByPhoneNumberAndDeveloperIdNot(phoneNumber, developerId)) {
            throw new DuplicateResourceException("Developer", "phoneNumber", phoneNumber);
        }

        existing.setName(dto.getName().trim());
        existing.setEmail(email);
        existing.setPhoneNumber(phoneNumber);
        existing.setBio(dto.getBio().trim());
        existing.setGitHubURL(ServiceSupport.trimToNull(dto.getGithubUrl()));
        existing.setLinkedInURL(ServiceSupport.trimToNull(dto.getLinkedInUrl()));
        existing.setYearsOfExperience(dto.getYearsOfExperience());
        existing.setSkills(skillResolverService.resolveSkills(dto.getSkills()));

        Developer updated = developerRepository.saveAndFlush(existing);
        return DeveloperResponseDTO.from(updated);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO updateDeveloper(Long developerId, PatchDeveloperRequestDTO dto) {
        Developer existing = findDeveloperOrThrow(developerId);

        if (dto.isNamePresent()) {
            existing.setName(ServiceSupport.requireNonBlank(dto.getName(), "Name"));
        }
        if (dto.isEmailPresent()) {
            String email = ServiceSupport.requireNonBlank(dto.getEmail(), "Email");
            if (developerRepository.existsByEmailIgnoreCaseAndDeveloperIdNot(email, developerId)) {
                throw new DuplicateResourceException("Developer", "email", email);
            }
            existing.setEmail(email);
        }
        if (dto.isPhoneNumberPresent()) {
            String phone = ServiceSupport.requireNonBlank(dto.getPhoneNumber(), "Phone number");
            if (developerRepository.existsByPhoneNumberAndDeveloperIdNot(phone, developerId)) {
                throw new DuplicateResourceException("Developer", "phoneNumber", phone);
            }
            existing.setPhoneNumber(phone);
        }
        if (dto.isBioPresent()) {
            existing.setBio(ServiceSupport.requireNonBlank(dto.getBio(), "Bio"));
        }
        if (dto.isYearsOfExperiencePresent()) {
            if (dto.getYearsOfExperience() == null) {
                throw new BadRequestException("Years of experience cannot be null");
            }
            existing.setYearsOfExperience(dto.getYearsOfExperience());
        }
        if (dto.isGithubUrlPresent()) {
            existing.setGitHubURL(ServiceSupport.trimToNull(dto.getGithubUrl()));
        }
        if (dto.isLinkedInUrlPresent()) {
            existing.setLinkedInURL(ServiceSupport.trimToNull(dto.getLinkedInUrl()));
        }
        if (dto.isSkillsPresent()) {
            existing.setSkills(skillResolverService.resolveSkills(dto.getSkills()));
        }

        Developer updated = developerRepository.saveAndFlush(existing);
        return DeveloperResponseDTO.from(updated);
    }

    private Developer findDeveloperOrThrow(Long developerId) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", developerId));
    }
}
