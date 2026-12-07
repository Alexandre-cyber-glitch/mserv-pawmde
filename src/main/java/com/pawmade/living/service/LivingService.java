package com.pawmade.living.service;

import com.pawmade.living.dto.mapper.LivingMapper;
import com.pawmade.living.dto.request.CreateDogRequest;
import com.pawmade.living.dto.request.CreateLivingRequest;
import com.pawmade.living.dto.request.CreatePlantRequest;
import com.pawmade.living.dto.request.UpdateDogRequest;
import com.pawmade.living.dto.request.UpdateLivingRequest;
import com.pawmade.living.dto.request.UpdatePlantRequest;
import com.pawmade.living.dto.response.GetLivingDetailResponse;
import com.pawmade.living.dto.response.GetLivingListResponse;
import com.pawmade.living.entity.DogEntity;
import com.pawmade.living.entity.LivingEntity;
import com.pawmade.living.entity.PlantEntity;
import com.pawmade.living.exception.LivingNotFoundException;
import com.pawmade.living.exception.LivingTypeMismatchException;
import com.pawmade.living.repository.LivingRepository;
import com.pawmade.photo.entity.PhotoEntity;
import com.pawmade.photo.exception.InvalidPhotoException;
import com.pawmade.photo.exception.PhotoNotFoundException;
import com.pawmade.photo.repository.PhotoRepository;
import com.pawmade.expense.service.ExpenseService;
import com.pawmade.favorite.service.FavoriteService;
import com.pawmade.health.service.HealthService;
import com.pawmade.living.entity.AnimalEntity;
import com.pawmade.photo.service.PhotoService;
import com.pawmade.watering.service.WateringService;
import com.pawmade.weight.service.WeightService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LivingService {

    private final LivingRepository livingRepository;
    private final LivingMapper livingMapper;
    private final PhotoRepository photoRepository;
    private final WeightService weightService;
    private final HealthService healthService;
    private final PhotoService photoService;
    private final WateringService wateringService;
    private final ExpenseService expenseService;
    private final FavoriteService favoriteService;

    public GetLivingListResponse findAll() {
        var livings = livingRepository.findAll(Sort.by("createdAt"));
        return new GetLivingListResponse(livingMapper.toSummaries(livings));
    }

    public GetLivingDetailResponse findById(Long id) {
        var entity = livingRepository.findById(id).orElseThrow(() -> new LivingNotFoundException(id));
        return new GetLivingDetailResponse(livingMapper.toDetail(entity));
    }

    @Transactional
    public GetLivingDetailResponse create(CreateLivingRequest request) {
        LivingEntity entity;
        if (request instanceof CreateDogRequest dogRequest) {
            entity = livingMapper.toEntity(dogRequest);
        } else if (request instanceof CreatePlantRequest plantRequest) {
            entity = livingMapper.toEntity(plantRequest);
        } else {
            throw new IllegalStateException("Unsupported request " + request.getClass());
        }
        var saved = livingRepository.save(entity);
        return new GetLivingDetailResponse(livingMapper.toDetail(saved));
    }

    @Transactional
    public GetLivingDetailResponse update(Long id, UpdateLivingRequest request) {
        var entity = livingRepository.findById(id).orElseThrow(() -> new LivingNotFoundException(id));
        if (request instanceof UpdateDogRequest dogRequest && entity instanceof DogEntity dog) {
            var previousWeight = dog.getWeight();
            livingMapper.update(dogRequest, dog);
            // Poids changé depuis la fiche -> aussi une pesée dans l'historique.
            weightService.recordProfileChange(dog, previousWeight);
        } else if (request instanceof UpdatePlantRequest plantRequest && entity instanceof PlantEntity plant) {
            livingMapper.update(plantRequest, plant);
        } else {
            throw new LivingTypeMismatchException(id, entity.getType());
        }
        return new GetLivingDetailResponse(livingMapper.toDetail(entity));
    }

    /**
     * Supprime un living et tout ce qui lui appartient : photos (fichiers
     * compris), ses dépenses, ses pesées et soins (animal) ou ses arrosages
     * (plante). Tout se fait dans
     * une seule transaction : si une étape échoue, rien n'est supprimé.
     */
    @Transactional
    public void delete(Long id) {
        var living = livingRepository.findById(id).orElseThrow(() -> new LivingNotFoundException(id));

        // 1. Détacher avatar et cover (sinon les photos ne peuvent pas partir :
        //    le living les référence).
        living.setAvatarPhoto(null);
        living.setCoverPhoto(null);
        livingRepository.flush();

        // 2. Les données qui pointent vers ce living / cet animal.
        //    Le journal d'abord : ses entrées sont reliées aux photos.
        favoriteService.deleteAllFor(id);
        photoService.deleteAllFor(id);
        if (living instanceof AnimalEntity) {
            weightService.deleteAllFor(id);
            healthService.deleteAllFor(id);
        } else if (living instanceof PlantEntity) {
            wateringService.deleteAllFor(id);
        }
        expenseService.deleteAllFor(id);

        // 3. Le living lui-même (lignes living + animal + dog, ou living + plant).
        livingRepository.delete(living);
    }

    @Transactional
    public GetLivingDetailResponse setAvatar(Long id, UUID photoId) {
        var living = livingRepository.findById(id).orElseThrow(() -> new LivingNotFoundException(id));
        living.setAvatarPhoto(findOwnerPhoto(living, photoId));
        return new GetLivingDetailResponse(livingMapper.toDetail(living));
    }

    @Transactional
    public GetLivingDetailResponse setCover(Long id, UUID photoId) {
        var living = livingRepository.findById(id).orElseThrow(() -> new LivingNotFoundException(id));
        living.setCoverPhoto(findOwnerPhoto(living, photoId));
        return new GetLivingDetailResponse(livingMapper.toDetail(living));
    }

    private PhotoEntity findOwnerPhoto(LivingEntity living, UUID photoId) {
        var photo = photoRepository.findById(photoId).orElseThrow(() -> new PhotoNotFoundException(photoId));
        if (photo.getLiving() == null || !photo.getLiving().getId().equals(living.getId())) {
            throw new InvalidPhotoException("Photo " + photoId + " does not belong to living " + living.getId());
        }
        return photo;
    }
}
