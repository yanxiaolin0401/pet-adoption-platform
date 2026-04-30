package com.pet.adoption.service.impl;

import com.pet.adoption.config.FileConfig;
import com.pet.adoption.dto.request.PetCreateRequest;
import com.pet.adoption.dto.request.PetUpdateRequest;
import com.pet.adoption.dto.response.PetDetailResponse;
import com.pet.adoption.dto.response.PetListResponse;
import com.pet.adoption.dto.response.PetStats;
import com.pet.adoption.entity.AdoptionApplication.ApplicationStatus;
import com.pet.adoption.entity.Pet;
import com.pet.adoption.entity.Pet.AdoptionStatus;
import com.pet.adoption.entity.Pet.Gender;
import com.pet.adoption.entity.Pet.HealthStatus;
import com.pet.adoption.entity.Pet.Species;
import com.pet.adoption.entity.PetImage;
import com.pet.adoption.entity.User;
import com.pet.adoption.entity.UserFavorite;
import com.pet.adoption.exception.BusinessException;
import com.pet.adoption.repository.AdoptionRepository;
import com.pet.adoption.repository.PetImageRepository;
import com.pet.adoption.repository.PetRepository;
import com.pet.adoption.repository.UserFavoriteRepository;
import com.pet.adoption.repository.UserRepository;
import com.pet.adoption.service.PetService;
import jakarta.persistence.criteria.Predicate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * 宠物服务实现类
 * 提供宠物的增删改查、收藏等功能
 *
 * @author sunhui
 * @since 1.0.0
 */
@Service
@Transactional
public class PetServiceImpl implements PetService {

    @Autowired
    private PetRepository petRepository;

    @Autowired
    private PetImageRepository petImageRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserFavoriteRepository userFavoriteRepository;

    @Autowired
    private AdoptionRepository adoptionRepository;

    @Autowired
    private FileConfig fileConfig;

    @Override
    public Page<PetListResponse> getPetList(Species species, HealthStatus healthStatus,
                                            AdoptionStatus adoptionStatus, Gender gender,
                                            String breed, Integer minAge, Integer maxAge,
                                            String keyword, Pageable pageable) {
        if (minAge != null && maxAge != null && minAge > maxAge) {
            throw BusinessException.badRequest("minAge cannot be greater than maxAge");
        }

        String trimmedKeyword = trimToNull(keyword);
        String trimmedBreed = trimToNull(breed);

        Specification<Pet> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (species != null) {
                predicates.add(cb.equal(root.get("species"), species));
            }
            if (healthStatus != null) {
                predicates.add(cb.equal(root.get("healthStatus"), healthStatus));
            }
            if (adoptionStatus != null) {
                predicates.add(cb.equal(root.get("adoptionStatus"), adoptionStatus));
            }
            if (gender != null) {
                predicates.add(cb.equal(root.get("gender"), gender));
            }
            if (trimmedBreed != null) {
                predicates.add(cb.like(cb.lower(root.get("breed").as(String.class)), "%" + trimmedBreed.toLowerCase(Locale.ROOT) + "%"));
            }
            if (minAge != null) {
                predicates.add(cb.ge(root.get("age"), minAge));
            }
            if (maxAge != null) {
                predicates.add(cb.le(root.get("age"), maxAge));
            }
            if (trimmedKeyword != null) {
                String likeKeyword = "%" + trimmedKeyword.toLowerCase(Locale.ROOT) + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("name").as(String.class)), likeKeyword),
                        cb.like(cb.lower(root.get("breed").as(String.class)), likeKeyword),
                        cb.like(cb.lower(root.get("personality").as(String.class)), likeKeyword)
                ));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<Pet> petsPage = petRepository.findAll(spec, pageable);
        return petsPage.map(pet -> {
            PetImage coverImage = petImageRepository.findCoverByPetId(pet.getId());
            return PetListResponse.fromEntity(pet, coverImage, false);
        });
    }

    @Override
    public PetDetailResponse getPetDetail(Long petId, Long userId) {
        Pet pet = petRepository.findById(petId)
                .orElseThrow(() -> BusinessException.notFound("Pet not found"));

        boolean isFavorited = false;
        if (userId != null) {
            isFavorited = userFavoriteRepository.existsByUserIdAndPetId(userId, petId);
        }

        List<PetImage> images = petImageRepository.findByPetIdOrderBySortOrder(petId);
        List<String> imageUrls = images.stream().map(PetImage::getImageUrl).collect(Collectors.toList());
        return PetDetailResponse.fromEntity(pet, imageUrls, isFavorited);
    }

    @Override
    public void incrementViewCount(Long petId) {
        Pet pet = petRepository.findById(petId)
                .orElseThrow(() -> BusinessException.notFound("Pet not found"));
        pet.setViewCount(pet.getViewCount() + 1);
        petRepository.save(pet);
    }

    @Override
    public Pet createPet(PetCreateRequest request, List<MultipartFile> images) throws Exception {
        Pet pet = new Pet();
        fillPetFromCreateRequest(pet, request);

        List<String> uploadedUrls = uploadImages(images);
        if (!uploadedUrls.isEmpty()) {
            pet.setCoverImageUrl(uploadedUrls.get(0));
        }

        pet = petRepository.save(pet);
        savePetImages(pet, uploadedUrls, 0);
        return pet;
    }

    @Override
    public Pet createPetFromJson(PetCreateRequest request) {
        Pet pet = new Pet();
        fillPetFromCreateRequest(pet, request);

        if (request.getCoverImageUrl() != null && !request.getCoverImageUrl().isEmpty()) {
            pet.setCoverImageUrl(request.getCoverImageUrl());
        }

        pet = petRepository.save(pet);
        if (request.getImageUrls() != null && !request.getImageUrls().isEmpty()) {
            savePetImages(pet, request.getImageUrls(), 0);
        }
        return pet;
    }

    @Override
    public Pet updatePet(Long petId, PetUpdateRequest request, List<MultipartFile> images) throws Exception {
        Pet pet = petRepository.findById(petId)
                .orElseThrow(() -> BusinessException.notFound("Pet not found"));

        if (request.getName() != null) {
            pet.setName(request.getName());
        }
        if (request.getBreed() != null) {
            pet.setBreed(request.getBreed());
        }
        if (request.getAge() != null) {
            pet.setAge(request.getAge());
        }
        if (request.getWeight() != null) {
            pet.setWeight(request.getWeight());
        }
        if (request.getHealthStatus() != null) {
            pet.setHealthStatus(request.getHealthStatus());
        }
        if (request.getAdoptionStatus() != null) {
            pet.setAdoptionStatus(request.getAdoptionStatus());
        }
        if (request.getIsSterilized() != null) {
            pet.setIsSterilized(request.getIsSterilized());
        }
        if (request.getIsVaccinated() != null) {
            pet.setIsVaccinated(request.getIsVaccinated());
        }
        if (request.getPersonality() != null) {
            pet.setPersonality(request.getPersonality());
        }
        if (request.getBackstory() != null) {
            pet.setBackstory(request.getBackstory());
        }

        if (images != null && !images.isEmpty()) {
            List<String> uploadedUrls = uploadImages(images);
            if (!uploadedUrls.isEmpty()) {
                pet.setCoverImageUrl(uploadedUrls.get(0));
            }

            List<PetImage> existingImages = petImageRepository.findByPetIdOrderBySortOrder(petId);
            int startSortOrder = existingImages.isEmpty() ? 0 : existingImages.size();
            savePetImages(pet, uploadedUrls, startSortOrder);
        }

        return petRepository.save(pet);
    }

    @Override
    public void deletePet(Long petId) {
        Pet pet = petRepository.findById(petId)
                .orElseThrow(() -> BusinessException.notFound("Pet not found"));
        petRepository.delete(pet);
    }

    @Override
    public boolean toggleFavorite(Long userId, Long petId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> BusinessException.notFound("User not found"));
        Pet pet = petRepository.findById(petId)
                .orElseThrow(() -> BusinessException.notFound("Pet not found"));

        boolean exists = userFavoriteRepository.existsByUserIdAndPetId(userId, petId);
        if (exists) {
            userFavoriteRepository.deleteByUserIdAndPetId(userId, petId);
            return false;
        }

        UserFavorite favorite = new UserFavorite();
        favorite.setUser(user);
        favorite.setPet(pet);
        userFavoriteRepository.save(favorite);
        return true;
    }

    @Override
    public boolean isFavorited(Long userId, Long petId) {
        return userFavoriteRepository.existsByUserIdAndPetId(userId, petId);
    }

    @Override
    public Page<PetListResponse> getFavoritePets(Long userId, Pageable pageable) {
        List<UserFavorite> favorites = userFavoriteRepository.findByUserIdOrderByCreatedAtDesc(userId);
        if (favorites.isEmpty()) {
            return Page.empty();
        }
        PageRequest pageRequest = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize());
        return Page.empty(pageRequest);
    }

    @Override
    public PetStats getStats() {
        PetStats stats = new PetStats();
        stats.setTotalPets(petRepository.count());
        stats.setAvailablePets(petRepository.countByAdoptionStatus(AdoptionStatus.AVAILABLE));
        stats.setAdoptedPets(petRepository.countByAdoptionStatus(AdoptionStatus.ADOPTED));
        // 审核中数量 = 待审核的领养申请数量
        stats.setPendingPets(adoptionRepository.countByStatus(ApplicationStatus.PENDING));
        stats.setCatCount(petRepository.countBySpecies(Species.CAT));
        stats.setDogCount(petRepository.countBySpecies(Species.DOG));
        stats.setOtherCount(stats.getTotalPets() - stats.getCatCount() - stats.getDogCount());
        stats.setTotalUsers(userRepository.count());
        return stats;
    }

    private void fillPetFromCreateRequest(Pet pet, PetCreateRequest request) {
        pet.setName(request.getName());
        pet.setSpecies(request.getSpecies());
        pet.setBreed(request.getBreed());
        pet.setAge(request.getAge());
        pet.setGender(request.getGender());
        pet.setWeight(request.getWeight());
        pet.setHealthStatus(request.getHealthStatus() != null ? request.getHealthStatus() : HealthStatus.HEALTHY);
        pet.setAdoptionStatus(request.getAdoptionStatus() != null ? request.getAdoptionStatus() : AdoptionStatus.AVAILABLE);
        pet.setIsSterilized(request.getIsSterilized() != null ? request.getIsSterilized() : false);
        pet.setIsVaccinated(request.getIsVaccinated() != null ? request.getIsVaccinated() : false);
        pet.setPersonality(request.getPersonality());
        pet.setBackstory(request.getBackstory());
    }

    private List<String> uploadImages(List<MultipartFile> images) throws Exception {
        if (images == null || images.isEmpty()) {
            return Collections.emptyList();
        }
        List<String> urls = new ArrayList<>();
        for (MultipartFile file : images) {
            urls.add(fileConfig.uploadImage(file));
        }
        return urls;
    }

    private void savePetImages(Pet pet, List<String> imageUrls, int startSortOrder) {
        if (imageUrls == null || imageUrls.isEmpty()) {
            return;
        }
        for (int i = 0; i < imageUrls.size(); i++) {
            PetImage petImage = new PetImage();
            petImage.setPet(pet);
            petImage.setImageUrl(imageUrls.get(i));
            petImage.setSortOrder(startSortOrder + i);
            petImageRepository.save(petImage);
        }
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
