package com.azazel.repository;

import com.azazel.domain.entity.Choice;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChoiceRepository extends JpaRepository<Choice, Long> {
    List<Choice> findBySceneIdOrderByDisplayOrderAsc(Long sceneId);
}
