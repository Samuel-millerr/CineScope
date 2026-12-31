package com.project.cinescope.features.director.rules;

import com.project.cinescope.core.exception.DefaultException;
import com.project.cinescope.core.utils.message.MessageEnum;
import com.project.cinescope.features.director.DirectorRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
public class RuleThrowIfDirectorAlreadyExists {

    private final DirectorRepository directorRepository;

    public RuleThrowIfDirectorAlreadyExists(DirectorRepository directorRepository) {
        this.directorRepository = directorRepository;
    }

    public void apply(String directorName) {
        if (directorRepository.existsByName(directorName)) {
            throw new DefaultException(
                    HttpStatus.CONFLICT,
                    MessageEnum.DUPLICATE.formatDetailedTemplate("Director", "name", directorName)
            );
        }
    }
}
