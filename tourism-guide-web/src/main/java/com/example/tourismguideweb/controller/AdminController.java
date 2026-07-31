package com.example.tourismguideweb.controller;

import com.example.tourismguideweb.common.Result;
import com.example.tourismguideweb.entity.Destination;
import com.example.tourismguideweb.service.AdminService;
import com.example.tourismguideweb.service.AmapService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

@Api(tags = "后台管理接口")
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;
    private final AmapService amapService;

    private void checkAdmin(HttpServletRequest request) {
        String roleType = (String) request.getAttribute("roleType");
        if (!"ADMIN".equals(roleType)) {
            throw new com.example.tourismguideweb.common.BusinessException(403, "无权限，仅管理员可操作");
        }
    }

    @ApiOperation("运营数据面板")
    @GetMapping("/dashboard")
    public Result<?> dashboard(HttpServletRequest request) {
        checkAdmin(request);
        return Result.success(adminService.getDashboard());
    }

    @ApiOperation("用户列表")
    @GetMapping("/users")
    public Result<?> users(@RequestParam(defaultValue = "1") Integer page,
                            @RequestParam(defaultValue = "10") Integer size,
                            @RequestParam(required = false) String keyword,
                            @RequestParam(required = false) Integer status,
                            @RequestParam(required = false) String roleType,
                            HttpServletRequest request) {
        checkAdmin(request);
        return Result.success(adminService.getUserList(page, size, keyword, status, roleType));
    }

    @ApiOperation("更新用户状态")
    @PutMapping("/user/status/{userId}")
    public Result<?> updateUserStatus(@PathVariable Long userId, @RequestParam Integer status,
                                       HttpServletRequest request) {
        checkAdmin(request);
        adminService.updateUserStatus(userId, status);
        return Result.success("操作成功");
    }

    @ApiOperation("审核商家")
    @PutMapping("/audit/merchant/{userId}")
    public Result<?> auditMerchant(@PathVariable Long userId, @RequestParam Integer status,
                                    HttpServletRequest request) {
        checkAdmin(request);
        adminService.auditMerchant(userId, status);
        return Result.success("审核完成");
    }

    @ApiOperation("攻略审核列表")
    @GetMapping("/guides")
    public Result<?> guides(@RequestParam(defaultValue = "1") Integer page,
                             @RequestParam(defaultValue = "10") Integer size,
                             @RequestParam(required = false) Integer status,
                             HttpServletRequest request) {
        checkAdmin(request);
        return Result.success(adminService.getGuideList(page, size, status));
    }

    @ApiOperation("审核攻略")
    @PutMapping("/audit/guide/{guideId}")
    public Result<?> auditGuide(@PathVariable Long guideId, @RequestParam Integer status,
                                 HttpServletRequest request) {
        checkAdmin(request);
        adminService.auditGuide(guideId, status);
        return Result.success("审核完成");
    }

    @ApiOperation("预约订单列表")
    @GetMapping("/bookings")
    public Result<?> bookings(@RequestParam(defaultValue = "1") Integer page,
                               @RequestParam(defaultValue = "10") Integer size,
                               @RequestParam(required = false) Integer status,
                               HttpServletRequest request) {
        checkAdmin(request);
        return Result.success(adminService.getBookingList(page, size, status));
    }

    @ApiOperation("商品订单列表")
    @GetMapping("/orders")
    public Result<?> orders(@RequestParam(defaultValue = "1") Integer page,
                             @RequestParam(defaultValue = "10") Integer size,
                             @RequestParam(required = false) Integer status,
                             HttpServletRequest request) {
        checkAdmin(request);
        return Result.success(adminService.getOrderList(page, size, status));
    }

    @ApiOperation("新增/更新景点")
    @PostMapping("/destination/save")
    public Result<?> saveDestination(@RequestBody Destination destination,
                                      HttpServletRequest request) {
        checkAdmin(request);
        adminService.saveDestination(destination);
        return Result.success("操作成功");
    }

    @ApiOperation("删除景点")
    @DeleteMapping("/destination/{id}")
    public Result<?> deleteDestination(@PathVariable Long id, HttpServletRequest request) {
        checkAdmin(request);
        adminService.deleteDestination(id);
        return Result.success("删除成功");
    }

    @ApiOperation("高德搜索POI")
    @GetMapping("/amap/pois")
    public Result<?> searchPoi(@RequestParam String keyword,
                               @RequestParam(required = false) String city,
                               @RequestParam(defaultValue = "1") Integer page,
                               @RequestParam(defaultValue = "10") Integer size,
                               HttpServletRequest request) {
        checkAdmin(request);
        return Result.success(amapService.searchPoi(keyword, city, page, size));
    }

    @ApiOperation("高德POI详情")
    @GetMapping("/amap/poi/{poiId}")
    public Result<?> poiDetail(@PathVariable String poiId, HttpServletRequest request) {
        checkAdmin(request);
        Map<String, Object> detail = amapService.getPoiDetail(poiId);
        if (detail.isEmpty()) return Result.error("获取详情失败");
        return Result.success(detail);
    }

    @ApiOperation("高德周边搜索")
    @GetMapping("/amap/nearby")
    public Result<?> nearby(@RequestParam String location,
                            @RequestParam String types,
                            @RequestParam(defaultValue = "2000") Integer radius,
                            HttpServletRequest request) {
        checkAdmin(request);
        return Result.success(amapService.searchNearby(location, types, radius));
    }

    @ApiOperation("从高德批量填充真实景点数据")
    @PostMapping("/seed-destinations")
    public Result<?> seedDestinations(@RequestParam(defaultValue = "false") boolean clear,
                                       HttpServletRequest request) {
        checkAdmin(request);
        List<String> cities = List.of(
                "北京", "上海", "杭州", "成都", "西安", "南京", "重庆", "广州",
                "深圳", "厦门", "三亚", "张家界", "桂林", "丽江", "大理",
                "拉萨", "哈尔滨", "青岛", "大连", "昆明"
        );
        Map<String, Object> result = amapService.seedDestinations(cities, clear, 3);
        return Result.success(result);
    }

}
