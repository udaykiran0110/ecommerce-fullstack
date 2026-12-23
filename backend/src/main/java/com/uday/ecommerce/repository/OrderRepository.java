package com.uday.ecommerce.repository;

import java.util.Optional;

import org.hibernate.boot.models.JpaAnnotations;
import org.springframework.boot.data.autoconfigure.web.DataWebProperties.Pageable;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.uday.ecommerce.entity.Order;
import java.util.List;


@Repository
public interface OrderRepository extends JpaRepository<Order,Long>  {

    Optional<Order> findByOrderNumber(String orderNumber);
    
    Page<Order> findByUserId(Long userId,Pageable pageable);

    Optional<Order> findByIdAndUserId(Long orderId,Long userId);
    
}
