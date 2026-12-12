package com.pawmade.living.service;

import com.pawmade.expense.service.ExpenseService;
import com.pawmade.favorite.service.FavoriteService;
import com.pawmade.health.service.HealthService;
import com.pawmade.living.dto.mapper.LivingMapper;
import com.pawmade.living.dto.request.UpdateDogRequest;
import com.pawmade.living.dto.request.UpdatePlantRequest;
import com.pawmade.living.exception.LivingNotFoundException;
import com.pawmade.living.exception.LivingTypeMismatchException;
import com.pawmade.living.repository.LivingRepository;
import com.pawmade.photo.exception.InvalidPhotoException;
import com.pawmade.photo.repository.PhotoRepository;
import com.pawmade.photo.service.PhotoService;
import com.pawmade.watering.service.WateringService;
import com.pawmade.weight.service.WeightService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static com.pawmade.TestLivings.dog;
import static com.pawmade.TestLivings.photo;
import static com.pawmade.TestLivings.plant;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LivingServiceTest {

    @Mock
    LivingRepository livingRepository;
    @Mock
    LivingMapper livingMapper;
    @Mock
    PhotoRepository photoRepository;
    @Mock
    WeightService weightService;
    @Mock
    HealthService healthService;
    @Mock
    PhotoService photoService;
    @Mock
    WateringService wateringService;
    @Mock
    ExpenseService expenseService;
    @Mock
    FavoriteService favoriteService;
    @InjectMocks
    LivingService service;

    @Test
    void deletingADogRemovesEverythingInTheRightOrder() {
        var rex = dog(1);
        rex.setAvatarPhoto(photo(rex));
        rex.setCoverPhoto(photo(rex));
        when(livingRepository.findById(1L)).thenReturn(Optional.of(rex));

        service.delete(1L);

        assertThat(rex.getAvatarPhoto()).isNull();
        assertThat(rex.getCoverPhoto()).isNull();
        var order = inOrder(livingRepository, favoriteService, photoService, weightService, healthService,
                expenseService);
        order.verify(livingRepository).flush();
        // Le journal avant les photos : ses entrées sont reliées aux photos.
        order.verify(favoriteService).deleteAllFor(1L);
        order.verify(photoService).deleteAllFor(1L);
        order.verify(weightService).deleteAllFor(1L);
        order.verify(healthService).deleteAllFor(1L);
        order.verify(expenseService).deleteAllFor(1L);
        order.verify(livingRepository).delete(rex);
        verifyNoInteractions(wateringService);
    }

    @Test
    void deletingAPlantRemovesItsWateringsButNoAnimalData() {
        var albert = plant(2);
        when(livingRepository.findById(2L)).thenReturn(Optional.of(albert));

        service.delete(2L);

        verify(wateringService).deleteAllFor(2L);
        verify(favoriteService).deleteAllFor(2L);
        verify(expenseService).deleteAllFor(2L);
        verify(livingRepository).delete(albert);
        verifyNoInteractions(weightService, healthService);
    }

    @Test
    void deletingAnUnknownLivingIs404AndDeletesNothing() {
        when(livingRepository.findById(9L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.delete(9L)).isInstanceOf(LivingNotFoundException.class);
        verify(photoService, never()).deleteAllFor(anyLong());
        verify(livingRepository, never()).delete(any());
    }

    @Test
    void dogUpdateRecordsTheProfileWeightChange() {
        var rex = dog(1); // 12.50
        when(livingRepository.findById(1L)).thenReturn(Optional.of(rex));

        service.update(1L, new UpdateDogRequest("Rex", null, null, new BigDecimal("13"), null));

        verify(livingMapper).update(any(UpdateDogRequest.class), eq(rex));
        verify(weightService).recordProfileChange(rex, new BigDecimal("12.50"));
    }

    @Test
    void plantRequestOnADogIsATypeMismatch() {
        when(livingRepository.findById(1L)).thenReturn(Optional.of(dog(1)));

        assertThatThrownBy(() -> service.update(1L, new UpdatePlantRequest("Rex", null, null, 7)))
                .isInstanceOf(LivingTypeMismatchException.class);
        verifyNoInteractions(weightService);
    }

    @Test
    void avatarMustComeFromTheLivingsOwnGallery() {
        var rex = dog(1);
        var own = photo(rex);
        var foreign = photo(dog(2));
        when(livingRepository.findById(1L)).thenReturn(Optional.of(rex));
        when(photoRepository.findById(own.getId())).thenReturn(Optional.of(own));
        when(photoRepository.findById(foreign.getId())).thenReturn(Optional.of(foreign));

        service.setAvatar(1L, own.getId());
        assertThat(rex.getAvatarPhoto()).isSameAs(own);

        assertThatThrownBy(() -> service.setCover(1L, foreign.getId()))
                .isInstanceOf(InvalidPhotoException.class);
        assertThat(rex.getCoverPhoto()).isNull();
    }
}
