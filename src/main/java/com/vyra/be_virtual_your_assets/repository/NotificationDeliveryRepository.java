package com.vyra.be_virtual_your_assets.repository;

import com.vyra.be_virtual_your_assets.entity.NotificationDelivery;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface NotificationDeliveryRepository extends JpaRepository<NotificationDelivery, String> {

    /**
     * Pending deliveries whose time has come, oldest first. The status is a literal, not a parameter,
     * so every plan (also a cached generic one) uses the partial index idx_notification_delivery_due.
     */
    @Query("""
        SELECT d FROM NotificationDelivery d
        WHERE d.status = com.vyra.be_virtual_your_assets.constant.DeliveryStatus.PENDING
          AND d.deliverAfter <= :now
        ORDER BY d.deliverAfter, d.id
        """)
    List<NotificationDelivery> findDuePending(@Param("now") LocalDateTime now, Pageable pageable);
}
