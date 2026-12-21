package com.project.cinescope.features.review;

import com.project.cinescope.core.config.MapperConfiguration;
import com.project.cinescope.features.review.request.ReviewRequestDTO;
import com.project.cinescope.features.review.response.ReviewResponseDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(config = MapperConfiguration.class)
public interface ReviewMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "movie", ignore = true)
    @Mapping(target = "reviewDate", ignore = true)
    @Mapping(target = "active", ignore = true)
    Review toEntity(ReviewRequestDTO request);

    ReviewResponseDTO toResponse(Review review);

    List<ReviewResponseDTO> toResponseList(List<Review> reviews);

}

