package com.tool.system.service;

import com.tool.system.domain.ToolPayOrder;
import com.tool.system.domain.vo.PayOrderVo;
import jakarta.servlet.http.HttpServletRequest;

import java.util.Map;

public interface PayService {

    Map<String, Object> createOrder(PayOrderVo payOrderVo) throws Exception;

    String payNotify(String orderNo, String transactionId, String openId);

    ToolPayOrder getOrderByNo(String orderNo);

    String callback(String body);

    String midasNotify(String notifyBody) throws Exception;
}