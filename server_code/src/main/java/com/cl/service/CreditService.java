package com.cl.service;

import com.cl.entity.OrdersEntity;

public interface CreditService {

    void onOrderMainStatusChanged(OrdersEntity<?> order, String oldStatus, String newStatus);

    void adjustUserCredit(Long userId, int changeScore, String reason, String bizType, Long bizId, Long operatorId);
}
