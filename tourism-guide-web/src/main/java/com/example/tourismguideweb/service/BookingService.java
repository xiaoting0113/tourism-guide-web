package com.example.tourismguideweb.service;

import com.example.tourismguideweb.common.PageResult;
import com.example.tourismguideweb.dto.BookingDTO;
import com.example.tourismguideweb.entity.GuideBooking;
import com.example.tourismguideweb.entity.GuideService;

import java.util.List;
import java.util.Map;

public interface BookingService {

    List<GuideService> getGuideServices(Long destinationId);

    List<Map<String, Object>> getGuides();

    List<GuideService> getServicesByGuide(Long guideUserId);

    GuideBooking createBooking(BookingDTO dto, Long touristId);

    PageResult<GuideBooking> getMyBookings(Long touristId, Integer page, Integer size);

    PageResult<GuideBooking> getGuideBookings(Long guideId, Integer page, Integer size);

    Map<String, Object> getBookingDetail(Long bookingId);

    void cancelBooking(Long bookingId, Long userId);

    void confirmBooking(Long bookingId, Long guideId);

    void paySuccess(Long bookingId, String tradeNo);

    void deleteBooking(Long bookingId, Long userId);

    List<Map<String, Object>> getGuideReviews(Long guideUserId);
}
