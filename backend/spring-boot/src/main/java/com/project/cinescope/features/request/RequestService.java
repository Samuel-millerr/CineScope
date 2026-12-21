package com.project.cinescope.features.request;

import com.project.cinescope.features.request.enums.RequestStatus;
import com.project.cinescope.features.request.request.RequestMovieRequestDTO;
import com.project.cinescope.features.request.response.RequestMovieResponseDTO;

import java.util.List;

public interface RequestService {
    List<RequestMovieResponseDTO> getAll();

    RequestMovieResponseDTO getById(Integer id);

    List<RequestMovieResponseDTO> getRequestsByCurrentUser();

    List<RequestMovieResponseDTO> getRequestsByUserId(Integer userId);

    RequestMovieResponseDTO post(RequestMovieRequestDTO requestDto);

    RequestMovieResponseDTO updateStatus(Integer id, RequestStatus requestStatus);

    void delete(Integer id);

    void deleteRequestByCurrentUser(Integer id);
}
