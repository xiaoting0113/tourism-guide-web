package com.example.tourismguideweb.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.tourismguideweb.common.BusinessException;
import com.example.tourismguideweb.dto.PlanGenerateDTO;
import com.example.tourismguideweb.dto.PlanSaveDTO;
import com.example.tourismguideweb.entity.*;
import com.example.tourismguideweb.mapper.*;
import com.example.tourismguideweb.service.AmapService;
import com.example.tourismguideweb.service.PlanService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class PlanServiceImpl implements PlanService {

    private final TravelPlanMapper planMapper;
    private final PlanDetailMapper planDetailMapper;
    private final DestinationMapper destinationMapper;
    private final AmapService amapService;

    @Override
    @Transactional
    public TravelPlan savePlan(PlanSaveDTO dto, Long userId) {
        TravelPlan plan = new TravelPlan();
        plan.setUserId(userId);
        plan.setTitle(dto.getTitle());
        plan.setDays(dto.getDays());
        plan.setPreferences(dto.getPreferences());
        plan.setStartDate(dto.getStartDate());
        plan.setEndDate(dto.getEndDate());
        plan.setIsPublic(dto.getIsPublic() != null ? dto.getIsPublic() : 0);
        planMapper.insert(plan);

        if (dto.getDayList() != null) {
            for (PlanSaveDTO.PlanDayDTO dayDTO : dto.getDayList()) {
                PlanDetail detail = new PlanDetail();
                detail.setPlanId(plan.getId());
                detail.setDayNumber(dayDTO.getDayNumber());
                detail.setDestinationId(dayDTO.getDestinationId());
                detail.setSortOrder(dayDTO.getSortOrder());
                detail.setDescription(dayDTO.getDescription());
                detail.setTip(dayDTO.getTip());
                detail.setPoiData(dayDTO.getPoiData());
                planDetailMapper.insert(detail);
            }
        }
        return plan;
    }

    @Override
    @Transactional
    public TravelPlan updatePlan(Long planId, PlanSaveDTO dto, Long userId) {
        TravelPlan plan = planMapper.selectById(planId);
        if (plan == null) throw new BusinessException(404, "行程不存在");
        if (!plan.getUserId().equals(userId)) throw new BusinessException(403, "只能修改自己的行程");

        plan.setTitle(dto.getTitle());
        plan.setDays(dto.getDays());
        plan.setPreferences(dto.getPreferences());
        plan.setStartDate(dto.getStartDate());
        plan.setEndDate(dto.getEndDate());
        plan.setIsPublic(dto.getIsPublic());
        planMapper.updateById(plan);

        planDetailMapper.delete(new LambdaQueryWrapper<PlanDetail>().eq(PlanDetail::getPlanId, planId));
        if (dto.getDayList() != null) {
            for (PlanSaveDTO.PlanDayDTO dayDTO : dto.getDayList()) {
                PlanDetail detail = new PlanDetail();
                detail.setPlanId(plan.getId());
                detail.setDayNumber(dayDTO.getDayNumber());
                detail.setDestinationId(dayDTO.getDestinationId());
                detail.setSortOrder(dayDTO.getSortOrder());
                detail.setDescription(dayDTO.getDescription());
                detail.setTip(dayDTO.getTip());
                detail.setPoiData(dayDTO.getPoiData());
                planDetailMapper.insert(detail);
            }
        }
        return plan;
    }

    @Override
    @Transactional
    public void deletePlan(Long planId, Long userId) {
        TravelPlan plan = planMapper.selectById(planId);
        if (plan == null) throw new BusinessException(404, "行程不存在");
        if (!plan.getUserId().equals(userId)) throw new BusinessException(403, "只能删除自己的行程");
        planMapper.deleteById(planId);
        planDetailMapper.delete(new LambdaQueryWrapper<PlanDetail>().eq(PlanDetail::getPlanId, planId));
    }

    @Override
    public Map<String, Object> getPlanDetail(Long planId) {
        TravelPlan plan = planMapper.selectById(planId);
        if (plan == null) throw new BusinessException(404, "行程不存在");

        List<PlanDetail> details = planDetailMapper.selectList(
                new LambdaQueryWrapper<PlanDetail>().eq(PlanDetail::getPlanId, planId)
                        .orderByAsc(PlanDetail::getDayNumber, PlanDetail::getSortOrder));

        // 按天分组
        Map<Integer, List<Map<String, Object>>> daysMap = new LinkedHashMap<>();
        for (PlanDetail detail : details) {
            Destination dest = destinationMapper.selectById(detail.getDestinationId());
            Map<String, Object> item = new HashMap<>();
            item.put("id", detail.getId());
            item.put("destinationId", detail.getDestinationId());
            item.put("sortOrder", detail.getSortOrder());
            item.put("description", detail.getDescription());
            item.put("tip", detail.getTip());
            item.put("poiData", detail.getPoiData());
            item.put("destination", dest);
            daysMap.computeIfAbsent(detail.getDayNumber(), k -> new ArrayList<>()).add(item);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("plan", plan);
        result.put("days", daysMap);
        return result;
    }

    @Override
    public List<TravelPlan> getMyPlans(Long userId) {
        return planMapper.selectList(new LambdaQueryWrapper<TravelPlan>()
                .eq(TravelPlan::getUserId, userId)
                .orderByDesc(TravelPlan::getCreateTime));
    }

    @Override
    public List<TravelPlan> getSharedPlans() {
        return planMapper.selectList(new LambdaQueryWrapper<TravelPlan>()
                .eq(TravelPlan::getIsPublic, 1)
                .orderByDesc(TravelPlan::getCreateTime));
    }

    @Override
    public String exportPlan(Long planId) {
        Map<String, Object> detail = getPlanDetail(planId);
        TravelPlan plan = (TravelPlan) detail.get("plan");
        @SuppressWarnings("unchecked")
        Map<Integer, List<Map<String, Object>>> days = (Map<Integer, List<Map<String, Object>>>) detail.get("days");

        StringBuilder sb = new StringBuilder();
        sb.append("══════════════════════════════════\n");
        sb.append("  ").append(plan.getTitle()).append("\n");
        sb.append("══════════════════════════════════\n");
        sb.append("行程数：").append(plan.getDays()).append("\n");
        sb.append("偏好：").append(plan.getPreferences()).append("\n");
        if (plan.getStartDate() != null) {
            sb.append("日期：").append(plan.getStartDate()).append(" ~ ").append(plan.getEndDate()).append("\n");
        }
        sb.append("\n");

        days.forEach((dayNum, items) -> {
            sb.append("──────────────────────────────\n");
            sb.append("  行程").append(dayNum).append("\n");
            sb.append("──────────────────────────────\n");
            items.forEach(item -> {
                Destination d = (Destination) item.get("destination");
                if (d != null) {
                    sb.append("  ★ ").append(d.getName()).append("\n");
                    sb.append("    城市：").append(d.getCity()).append("\n");
                    if (d.getDurationDays() != null) {
                        String dur = d.getDurationDays() >= 1.0 ? "全天" : "半天";
                        sb.append("    建议游玩：").append(dur).append("\n");
                    }
                    if (d.getPriceRange() != null) {
                        sb.append("    门票：").append(d.getPriceRange()).append("\n");
                    }
                    if (d.getOpenTime() != null) {
                        sb.append("    开放时间：").append(d.getOpenTime()).append("\n");
                    }
                    if (d.getTransportation() != null) {
                        sb.append("    交通：").append(d.getTransportation()).append("\n");
                    }
                    if (d.getTicketInfo() != null) {
                        sb.append("    门票详情：").append(d.getTicketInfo()).append("\n");
                    }
                }
                if (item.get("description") != null) {
                    sb.append("    备注：").append(item.get("description")).append("\n");
                }
                if (item.get("tip") != null && !item.get("tip").toString().isEmpty()) {
                    sb.append("    贴士：").append(item.get("tip")).append("\n");
                }
                sb.append("\n");
            });
        });
        sb.append("══════════════════════════════════\n");
        return sb.toString();
    }

    @Override
    public void toggleShare(Long planId, Long userId) {
        TravelPlan plan = planMapper.selectById(planId);
        if (plan == null) throw new BusinessException(404, "行程不存在");
        if (!plan.getUserId().equals(userId)) throw new BusinessException(403, "只能操作自己的行程");
        plan.setIsPublic(plan.getIsPublic() == 1 ? 0 : 1);
        planMapper.updateById(plan);
    }

    @Override
    public Map<String, Object> previewNearby(Long destinationId) {
        Destination anchor = destinationMapper.selectById(destinationId);
        if (anchor == null) throw new BusinessException(404, "景点不存在");

        Map<String, Object> externalPois = null;
        if (anchor.getLongitude() != null && anchor.getLatitude() != null) {
            try {
                externalPois = amapService.getNearbyPois(anchor.getId(), anchor.getLongitude(), anchor.getLatitude(), anchor.getProvince());
            } catch (Exception e) {
                // 检索失败不影响
            }
        }
        Map<String, Object> result = new HashMap<>();
        result.put("anchor", anchor);
        result.put("externalPois", externalPois);
        return result;
    }

    @Override
    @Transactional
    public Map<String, Object> generatePlan(PlanGenerateDTO dto, Long userId) {
        Destination anchor = destinationMapper.selectById(dto.getAnchorDestinationId());
        if (anchor == null) {
            throw new BusinessException(400, "未找到指定的景点");
        }

        // 周边酒店/餐饮/交通检索（中国用高德，境外用 OpenStreetMap）
        Map<String, Object> externalPois = null;
        if (anchor.getLongitude() != null && anchor.getLatitude() != null) {
            try {
                externalPois = amapService.getNearbyPois(anchor.getId(), anchor.getLongitude(), anchor.getLatitude(), anchor.getProvince());
            } catch (Exception e) {
                // 周边检索失败不影响主流程
            }
        }

        TravelPlan plan = new TravelPlan();
        plan.setUserId(userId);
        plan.setTitle(anchor.getName() + " · 周边推荐");
        plan.setDays(1);
        plan.setIsPublic(1);
        planMapper.insert(plan);

        PlanDetail detail = new PlanDetail();
        detail.setPlanId(plan.getId());
        detail.setDayNumber(1);
        detail.setDestinationId(anchor.getId());
        detail.setSortOrder(1);
        detail.setDescription("游览" + anchor.getName());
        detail.setTip(anchor.getOpenTime() != null ? "开放时间: " + anchor.getOpenTime() : "");
        planDetailMapper.insert(detail);

        Map<String, Object> result = new HashMap<>();
        result.put("plan", plan);
        result.put("destinations", List.of(anchor));
        result.put("anchor", anchor);
        result.put("externalPois", externalPois);
        return result;
    }

}
