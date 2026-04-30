package com.pet.adoption.repository;

import com.pet.adoption.entity.Pet;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PetRepository extends JpaRepository<Pet, Long>, JpaSpecificationExecutor<Pet> {

    List<Pet> findBySpecies(Pet.Species species);

    Page<Pet> findBySpecies(Pet.Species species, Pageable pageable);

    Page<Pet> findByHealthStatus(Pet.HealthStatus healthStatus, Pageable pageable);

    Page<Pet> findByAdoptionStatus(Pet.AdoptionStatus adoptionStatus, Pageable pageable);

    long countBySpecies(Pet.Species species);

    long countByAdoptionStatus(Pet.AdoptionStatus adoptionStatus);

    Page<Pet> findByAdoptionStatusOrderByUpdatedAtDesc(Pet.AdoptionStatus adoptionStatus, Pageable pageable);

    Page<Pet> findAllByOrderByUpdatedAtDesc(Pageable pageable);
}
