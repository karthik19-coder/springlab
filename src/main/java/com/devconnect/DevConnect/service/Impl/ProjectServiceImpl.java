package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.ProjectSummaryResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.exception.BadRequestException;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillResolverService skillResolverService;

    public ProjectServiceImpl(
            ProjectRepository projectRepository,
            DeveloperRepository developerRepository,
            SkillResolverService skillResolverService) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillResolverService = skillResolverService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectSummaryResponseDTO> getAllProjects() {
        return projectRepository.findAll()
                .stream()
                .map(ProjectSummaryResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponseDTO getProjectById(Long id) {
        Project project = findProjectOrThrow(id);
        return ProjectResponseDTO.from(project);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectSummaryResponseDTO> getProjectsBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            throw new BadRequestException("Skill query parameter must not be blank");
        }
        return projectRepository.findBySkillName(skill.trim())
                .stream()
                .map(ProjectSummaryResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectSummaryResponseDTO> getProjectsByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new ResourceNotFoundException("Developer", "id", developerId);
        }
        return projectRepository.findProjectsByDeveloperId(developerId)
                .stream()
                .map(ProjectSummaryResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional
    public ProjectResponseDTO createProject(CreateProjectRequestDTO dto) {
        String title = dto.getProjectTitle().trim();
        Developer owner = findOwnerOrThrow(dto.getOwnerId());

        if (projectRepository.existsByProjectTitleIgnoreCaseAndOwnerDeveloperId(title, owner.getDeveloperId())) {
            throw new DuplicateResourceException("Project", "projectTitle", title);
        }

        Project project = new Project();
        project.setProjectTitle(title);
        project.setDescription(dto.getDescription().trim());
        project.setOwner(owner);
        project.setGithubUrl(ServiceSupport.trimToNull(dto.getGithubUrl()));
        project.setTechStack(skillResolverService.resolveSkills(dto.getTechStack()));

        Project saved = projectRepository.save(project);
        return ProjectResponseDTO.from(saved);
    }

    @Override
    @Transactional
    public ProjectResponseDTO replaceProject(Long id, UpdateProjectRequestDTO dto) {
        Project existing = findProjectOrThrow(id);

        String title = dto.getProjectTitle().trim();
        Developer owner = findOwnerOrThrow(dto.getOwnerId());

        if (projectRepository.existsByProjectTitleIgnoreCaseAndOwnerDeveloperIdAndProjectIdNot(
                title, owner.getDeveloperId(), id)) {
            throw new DuplicateResourceException("Project", "projectTitle", title);
        }

        existing.setProjectTitle(title);
        existing.setDescription(dto.getDescription().trim());
        existing.setOwner(owner);
        existing.setGithubUrl(ServiceSupport.trimToNull(dto.getGithubUrl()));
        existing.setTechStack(skillResolverService.resolveSkills(dto.getTechStack()));

        Project updated = projectRepository.saveAndFlush(existing);
        return ProjectResponseDTO.from(updated);
    }

    @Override
    @Transactional
    public ProjectResponseDTO updateProject(Long id, PatchProjectRequestDTO dto) {
        Project existing = findProjectOrThrow(id);

        String targetTitle = existing.getProjectTitle();
        Developer targetOwner = existing.getOwner();

        if (dto.isProjectTitlePresent()) {
            targetTitle = ServiceSupport.requireNonBlank(dto.getProjectTitle(), "Project title");
        }
        if (dto.isOwnerIdPresent()) {
            if (dto.getOwnerId() == null) {
                throw new BadRequestException("Owner ID cannot be null");
            }
            targetOwner = findOwnerOrThrow(dto.getOwnerId());
        }
        if (dto.isProjectTitlePresent() || dto.isOwnerIdPresent()) {
            if (projectRepository.existsByProjectTitleIgnoreCaseAndOwnerDeveloperIdAndProjectIdNot(
                    targetTitle, targetOwner.getDeveloperId(), id)) {
                throw new DuplicateResourceException("Project", "projectTitle", targetTitle);
            }
            existing.setProjectTitle(targetTitle);
            existing.setOwner(targetOwner);
        }
        if (dto.isDescriptionPresent()) {
            existing.setDescription(ServiceSupport.requireNonBlank(dto.getDescription(), "Description"));
        }
        if (dto.isGithubUrlPresent()) {
            existing.setGithubUrl(ServiceSupport.trimToNull(dto.getGithubUrl()));
        }
        if (dto.isTechStackPresent()) {
            existing.setTechStack(skillResolverService.resolveSkills(dto.getTechStack()));
        }

        Project updated = projectRepository.saveAndFlush(existing);
        return ProjectResponseDTO.from(updated);
    }

    private Project findProjectOrThrow(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project", "id", id));
    }

    private Developer findOwnerOrThrow(Long ownerId) {
        return developerRepository.findById(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", ownerId));
    }
}
