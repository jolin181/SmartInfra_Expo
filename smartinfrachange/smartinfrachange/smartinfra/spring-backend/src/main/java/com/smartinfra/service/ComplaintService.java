package com.smartinfra.service;

import com.smartinfra.dto.ComplaintDTO;
import com.smartinfra.model.User;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface ComplaintService {
    List<ComplaintDTO.Response> list(User user, String status);
    ComplaintDTO.Response getById(String id, User user);
    ComplaintDTO.Response create(ComplaintDTO.CreateRequest request,
                                  MultipartFile[] photos,
                                  MultipartFile voiceNote,
                                  User user);
    ComplaintDTO.Response updateStatus(String id, ComplaintDTO.UpdateStatusRequest request, User user);
    ComplaintDTO.Response submitFeedback(String id, ComplaintDTO.FeedbackRequest request, User user);
}
