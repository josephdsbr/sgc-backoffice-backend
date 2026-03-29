package com.neat.sgcbackofficebackend.repository;

import com.neat.sgcbackofficebackend.entity.AttendancePhoto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface AttendancePhotoRepository extends JpaRepository<AttendancePhoto, UUID> {
}
