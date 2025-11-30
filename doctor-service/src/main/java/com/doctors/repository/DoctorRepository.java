package com.doctors.repository;

import com.doctors.entity.Doctor;
import com.doctors.enums.Gender;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface DoctorRepository extends JpaRepository<Doctor, Long> {

    Optional<Doctor> findByProfessionalEmail(String email);

    Optional<Doctor> findByRegistrationNumber(String registrationNumber);

    List<Doctor> findByIsActiveTrue();

    List<Doctor> findByIsActiveFalse();

    List<Doctor> findBySpecialization(String specialization);

    Page<Doctor> findBySpecialization(String specialization, Pageable pageable);

    Long countByIsActiveTrue();

    Long countByCreatedAtAfter(LocalDateTime date);

    Long countByGender(Gender gender);

    @Query("SELECT d FROM Doctor d WHERE " +
            "LOWER(d.firstName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(d.lastName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(d.professionalEmail) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(d.specialization) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    Page<Doctor> searchDoctors(@Param("searchTerm") String searchTerm, Pageable pageable);

    boolean existsByProfessionalEmail(String email);

    boolean existsByRegistrationNumber(String registrationNumber);
}