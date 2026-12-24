package org.example.test_fin.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;
import java.util.Map;

@Mapper
public interface StatsMapper {
    @Select("SELECT seller_id AS sellerId, total_orders AS totalOrders, completed_orders AS completedOrders, " +
            "pending_ship_orders AS pendingShipOrders, pending_receive_orders AS pendingReceiveOrders, " +
            "dispute_orders AS disputeOrders, total_revenue AS totalRevenue, completion_rate AS completionRate " +
            "FROM v_seller_stats WHERE seller_id = #{sellerId}")
    Map<String, Object> selectSellerStats(@Param("sellerId") Long sellerId);

    @Select("SELECT seller_id AS sellerId, review_count AS reviewCount, avg_rating AS avgRating, " +
            "good_reviews AS goodReviews, good_rate AS goodRate " +
            "FROM v_seller_credit WHERE seller_id = #{sellerId}")
    Map<String, Object> selectSellerCredit(@Param("sellerId") Long sellerId);

    @Select("SELECT statDate, newUsers, newGoods, newOrders, completedOrders, turnover, disputes FROM (" +
            "SELECT stat_date AS statDate, new_users AS newUsers, new_goods AS newGoods, " +
            "new_orders AS newOrders, completed_orders AS completedOrders, turnover, disputes " +
            "FROM v_admin_daily_stats ORDER BY stat_date DESC LIMIT #{days}) t ORDER BY statDate")
    List<Map<String, Object>> selectAdminTrends(@Param("days") Integer days);
}