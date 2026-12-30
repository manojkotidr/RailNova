package com.example.railway.reservation;

import org.springframework.data.jpa.repository.JpaRepository;

public interface LostFoundRepository extends JpaRepository<LostFound, Long> {
}