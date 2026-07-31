package com.example.tourismguideweb.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.tourismguideweb.entity.Review;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface ReviewMapper extends BaseMapper<Review> {

    @Select("SELECT COALESCE(AVG(rating), 0) FROM review WHERE target_type = #{targetType} AND target_id = #{targetId}")
    Double selectAvgRating(@Param("targetType") String targetType, @Param("targetId") Long targetId);

    @Delete("DELETE FROM review WHERE id = #{id}")
    int deletePhysical(@Param("id") Long id);
}
