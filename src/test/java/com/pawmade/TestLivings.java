package com.pawmade;

import com.pawmade.living.entity.DogEntity;
import com.pawmade.living.entity.PlantEntity;
import com.pawmade.photo.entity.PhotoEntity;

import java.math.BigDecimal;
import java.util.UUID;

/** Entités de test prêtes à l'emploi (sans base de données). */
public final class TestLivings {

    private TestLivings() {
    }

    public static DogEntity dog(long id) {
        var dog = new DogEntity();
        dog.setId(id);
        dog.setName("Rex");
        dog.setWeight(new BigDecimal("12.50"));
        return dog;
    }

    public static PlantEntity plant(long id) {
        var plant = new PlantEntity();
        plant.setId(id);
        plant.setName("Albert");
        plant.setWateringFrequencyDays(7);
        return plant;
    }

    public static PhotoEntity photo(com.pawmade.living.entity.LivingEntity owner) {
        var photo = new PhotoEntity();
        photo.setId(UUID.randomUUID());
        photo.setLiving(owner);
        photo.setStorageKey("photo/" + photo.getId() + "/original.jpg");
        return photo;
    }
}
