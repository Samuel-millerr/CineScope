package com.project.cinescope.features.actor.request;

import com.project.cinescope.core.utils.message.MessageEnum;
import com.project.cinescope.features.actor.Actor;
import jakarta.validation.constraints.NotBlank;

public record ActorRequestDTO(
        @NotBlank(message = "Actor name cannot be blank") String name,
        @NotBlank(message = "Actor photo cannot be blank") String photo
) {
    @Deprecated
    public static Actor toEntity(ActorRequestDTO actorRequestDto) {
        Actor actor = new Actor();
        actor.setName(actorRequestDto.name());
        actor.setPhoto(actorRequestDto.photo());
        return actor;
    }
}