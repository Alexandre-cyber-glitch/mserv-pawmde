package com.pawmade.living.dto.request;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type")
@JsonSubTypes({
        @JsonSubTypes.Type(value = CreateDogRequest.class, name = "DOG"),
        @JsonSubTypes.Type(value = CreatePlantRequest.class, name = "PLANT")
})
public sealed interface CreateLivingRequest permits CreateDogRequest, CreatePlantRequest {

    String name();
}
