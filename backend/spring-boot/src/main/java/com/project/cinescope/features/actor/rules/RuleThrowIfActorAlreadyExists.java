package com.project.cinescope.features.actor.rules;

import com.project.cinescope.core.exception.DefaultException;
import com.project.cinescope.core.utils.message.MessageEnum;
import com.project.cinescope.features.actor.ActorRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
public class RuleThrowIfActorAlreadyExists {

    private final ActorRepository actorRepository;

    public RuleThrowIfActorAlreadyExists(ActorRepository actorRepository) {
        this.actorRepository = actorRepository;
    }

    public void apply(String actorName) {
        if (actorRepository.existsByName(actorName)) {
            throw new DefaultException(
                    HttpStatus.CONFLICT,
                    MessageEnum.DUPLICATE.formatDetailedTemplate("Actor", "name", actorName)
            );
        }

    }
}
