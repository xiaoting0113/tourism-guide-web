package com.example.tourismguideweb.service;

import com.example.tourismguideweb.common.PageResult;
import com.example.tourismguideweb.entity.*;

import java.util.Map;

public interface AdminService {

    PageResult<User> getUserList(Integer page, Integer size, String keyword, Integer status, String roleType);

    void updateUserStatus(Long userId, Integer status);

    void auditMerchant(Long userId, Integer status);

    PageResult<Guide> getGuideList(Integer page, Integer size, Integer status);

    void auditGuide(Long guideId, Integer status);

    PageResult<GuideBooking> getBookingList(Integer page, Integer size, Integer status);

    PageResult<ProductOrder> getOrderList(Integer page, Integer size, Integer status);

    void deleteDestination(Long id);

    void saveDestination(Destination destination);

    Map<String, Object> getDashboard();
}
