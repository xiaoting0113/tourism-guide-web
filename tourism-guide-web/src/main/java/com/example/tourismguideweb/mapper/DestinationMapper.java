package com.example.tourismguideweb.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.tourismguideweb.entity.Destination;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface DestinationMapper extends BaseMapper<Destination> {

    @Select("<script>" +
            "SELECT d.* FROM destination d WHERE d.deleted = 0 AND d.status = 1 " +
            "AND (d.name LIKE CONCAT('%',#{keyword},'%') OR d.city LIKE CONCAT('%',#{keyword},'%') " +
            "OR d.province LIKE CONCAT('%',#{keyword},'%')) " +
            "<if test='province != null and province != \"\"'>AND d.province = #{province}</if>" +
            "<if test='city != null and city != \"\"'>AND d.city = #{city}</if>" +
            "<if test='categoryId != null'>AND d.category_id = #{categoryId}</if>" +
            "<if test='themeId != null'>AND d.theme_ids LIKE CONCAT('%',#{themeId},',%')</if>" +
            "<if test='seasonId != null'>AND d.season_ids LIKE CONCAT('%',#{seasonId},',%')</if>" +
            "ORDER BY " +
            "(CASE WHEN d.name = #{keyword} THEN 100 ELSE 0 END) + " +
            "(CASE WHEN d.name LIKE CONCAT('%',#{keyword},'%') AND d.name != #{keyword} THEN 50 ELSE 0 END) + " +
            "(CASE WHEN d.city LIKE CONCAT('%',#{keyword},'%') THEN 30 ELSE 0 END) + " +
            "(CASE WHEN d.province LIKE CONCAT('%',#{keyword},'%') THEN 15 ELSE 0 END) DESC," +
            "d.view_count DESC" +
            "</script>")
    IPage<Destination> searchByKeyword(Page<Destination> page,
                                      @Param("keyword") String keyword,
                                      @Param("province") String province,
                                      @Param("city") String city,
                                      @Param("categoryId") Long categoryId,
                                      @Param("themeId") Long themeId,
                                      @Param("seasonId") Long seasonId);
}
