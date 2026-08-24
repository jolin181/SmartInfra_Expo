package com.smartinfra.repository;

import com.smartinfra.model.Complaint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ComplaintRepository extends JpaRepository<Complaint, String> {
    List<Complaint> findByCitizenIdOrderByCreatedAtDesc(String citizenId);
    List<Complaint> findByStatusOrderByCreatedAtDesc(String status);
    List<Complaint> findByCitizenIdAndStatusOrderByCreatedAtDesc(String citizenId, String status);
    List<Complaint> findAllByOrderByCreatedAtDesc();
    Optional<Complaint> findByComplaintId(String complaintId);
    long countByStatus(String status);
}
