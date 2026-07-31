package com.example.tourismguideweb.service;

import com.example.tourismguideweb.dto.PlanGenerateDTO;
import com.example.tourismguideweb.dto.PlanSaveDTO;
import com.example.tourismguideweb.entity.TravelPlan;

import java.util.List;
import java.util.Map;

public interface PlanService {

    TravelPlan savePlan(PlanSaveDTO dto, Long userId);

    TravelPlan updatePlan(Long planId, PlanSaveDTO dto, Long userId);

    void deletePlan(Long planId, Long userId);

    Map<String, Object> getPlanDetail(Long planId);

    List<TravelPlan> getMyPlans(Long userId);

    List<TravelPlan> getSharedPlans();

    String exportPlan(Long planId);

    Map<String, Object> generatePlan(PlanGenerateDTO dto, Long userId);

    void toggleShare(Long planId, Long userId);

    Map<String, Object> previewNearby(Long destinationId);
}
