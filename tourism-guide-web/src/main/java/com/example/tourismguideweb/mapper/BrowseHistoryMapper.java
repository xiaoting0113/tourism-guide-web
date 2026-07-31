package com.example.tourismguideweb.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.tourismguideweb.entity.BrowseHistory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface BrowseHistoryMapper extends BaseMapper<BrowseHistory> {

    /** 基于浏览记录个性化推荐：获取用户最近浏览的景点类型，推荐同类热门景点 */
    @Select("SELECT d.*, COUNT(bh.id) AS browse_count " +
            "FROM destination d " +
            "LEFT JOIN browse_history bh ON d.id = bh.destination_id AND bh.user_id = #{userId} " +
            "WHERE d.deleted = 0 AND d.status = 1 " +
            "AND d.category_id IN (" +
            "  SELECT DISTINCT d2.category_id FROM browse_history bh2 " +
            "  JOIN destination d2 ON bh2.destination_id = d2.id " +
            "  WHERE bh2.user_id = #{userId} ORDER BY bh2.browse_time DESC LIMIT 10" +
            ") " +
            "AND d.id NOT IN (" +
            "  SELECT destination_id FROM browse_history WHERE user_id = #{userId} ORDER BY browse_time DESC LIMIT 5" +
            ") " +
            "GROUP BY d.id ORDER BY browse_count DESC, d.view_count DESC LIMIT #{limit}")
    List<Map<String, Object>> recommendByBrowseHistory(@Param("userId") Long userId, @Param("limit") int limit);

    /** 热门推荐（无浏览记录时） */
    @Select("SELECT * FROM destination WHERE deleted = 0 AND status = 1 ORDER BY view_count DESC LIMIT #{limit}")
    List<Map<String, Object>> recommendHot(@Param("limit") int limit);
}
