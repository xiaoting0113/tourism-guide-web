package com.example.tourismguideweb.controller;

import com.example.tourismguideweb.common.Result;
import com.example.tourismguideweb.dto.PlanGenerateDTO;
import com.example.tourismguideweb.dto.PlanSaveDTO;
import com.example.tourismguideweb.service.PlanService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

@Api(tags = "行程规划接口")
@RestController
@RequestMapping("/api/plan")
@RequiredArgsConstructor
public class PlanController {

    private final PlanService planService;

    @ApiOperation("创建行程")
    @PostMapping("/save")
    public Result<?> save(@Valid @RequestBody PlanSaveDTO dto, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(planService.savePlan(dto, userId));
    }

    @ApiOperation("更新行程")
    @PutMapping("/update/{planId}")
    public Result<?> update(@PathVariable Long planId, @Valid @RequestBody PlanSaveDTO dto,
                             HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(planService.updatePlan(planId, dto, userId));
    }

    @ApiOperation("删除行程")
    @DeleteMapping("/{planId}")
    public Result<?> delete(@PathVariable Long planId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        planService.deletePlan(planId, userId);
        return Result.success("删除成功");
    }

    @ApiOperation("行程详情")
    @GetMapping("/detail/{planId}")
    public Result<?> detail(@PathVariable Long planId) {
        return Result.success(planService.getPlanDetail(planId));
    }

    @ApiOperation("我的行程")
    @GetMapping("/my")
    public Result<?> my(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(planService.getMyPlans(userId));
    }

    @ApiOperation("智能生成行程")
    @PostMapping("/generate")
    public Result<?> generate(@Valid @RequestBody PlanGenerateDTO dto, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(planService.generatePlan(dto, userId));
    }

    @ApiOperation("共享行程")
    @GetMapping("/shared")
    public Result<?> shared() {
        return Result.success(planService.getSharedPlans());
    }

    @ApiOperation("导出行程")
    @GetMapping("/export/{planId}")
    public Result<?> export(@PathVariable Long planId) {
        return Result.success(planService.exportPlan(planId));
    }

    @ApiOperation("切换行程公开/私密")
    @PutMapping("/share/{planId}")
    public Result<?> share(@PathVariable Long planId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        planService.toggleShare(planId, userId);
        return Result.success("操作成功");
    }

    @ApiOperation("预览景点周边推荐")
    @GetMapping("/nearby/{destinationId}")
    public Result<?> nearby(@PathVariable Long destinationId) {
        return Result.success(planService.previewNearby(destinationId));
    }
}
