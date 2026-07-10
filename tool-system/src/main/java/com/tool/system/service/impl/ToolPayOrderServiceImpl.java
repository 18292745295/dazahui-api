package com.tool.system.service.impl;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.security.PrivateKey;
import java.security.Signature;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.tool.common.core.domain.AjaxResult;
import com.tool.common.core.domain.entity.SysUser;
import com.tool.common.core.domain.model.LoginUser;
import com.tool.common.enums.VipType;
import com.tool.common.utils.DateUtils;
import com.tool.common.utils.SecurityUtils;
import com.tool.common.utils.StringUtils;
import com.tool.common.utils.WxPayConfig;
import com.tool.system.domain.ToolGoods;
import com.tool.system.domain.vo.PayOrderVo;
import com.tool.system.mapper.SysUserMapper;
import com.tool.system.mapper.ToolGoodsMapper;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;      // 字符集
import java.util.function.Function;
import java.util.stream.Collectors;

import com.tool.system.utils.DouyinParseUtil;
import jakarta.annotation.Resource;
import org.apache.http.HttpResponse;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.tool.system.mapper.ToolPayOrderMapper;
import com.tool.system.domain.ToolPayOrder;
import com.tool.system.service.IToolPayOrderService;
import org.springframework.transaction.annotation.Transactional;

/**
 * 订单Service业务层处理
 */
@Service
public class ToolPayOrderServiceImpl implements IToolPayOrderService {

    private Logger logger = LoggerFactory.getLogger(ToolPayOrderServiceImpl.class);

    private static final SimpleDateFormat yyyyMMdd = new SimpleDateFormat("yyyy-MM-dd");

    private static final SimpleDateFormat yyyyMMddHHmmss = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    @Autowired
    private ToolGoodsMapper toolGoodsMapper;;

    // 原有的 CRUD 方法（省略，您已有）
    @Override
    public ToolPayOrder selectToolPayOrderById(Long id) {
        return payOrderMapper.selectToolPayOrderById(id);
    }
    @Override
    public List<ToolPayOrder> selectToolPayOrderList(ToolPayOrder toolPayOrder) {

        List<ToolGoods> toolGoods = toolGoodsMapper.selectToolGoodsList(null);
        Map<Long, String> goodMap = toolGoods.stream().collect(Collectors.toMap(ToolGoods::getId, ToolGoods::getGoodsName));

        List<ToolPayOrder> toolPayOrders = payOrderMapper.selectToolPayOrderList(toolPayOrder);
        toolPayOrders.forEach(order -> {
            order.setGoodsName(goodMap.get(order.getGoodsId()));
            Long payStatus = order.getPayStatus();
            if (payStatus != null && payStatus == 0) {
                order.setPayStatusName("待支付");
            } else if (payStatus != null && payStatus == 1) {
                order.setPayStatusName("已支付");
            } else if (payStatus != null && payStatus == 2) {
                order.setPayStatusName("已全额退款");
            } else {
                order.setPayStatusName("未知");
            }
        });
        return toolPayOrders;
    }
    @Override
    public int insertToolPayOrder(ToolPayOrder toolPayOrder) {
        toolPayOrder.setCreateTime(DateUtils.getNowDate());
        return payOrderMapper.insertToolPayOrder(toolPayOrder);
    }
    @Override
    public int updateToolPayOrder(ToolPayOrder toolPayOrder) {
        toolPayOrder.setUpdateTime(DateUtils.getNowDate());
        return payOrderMapper.updateToolPayOrder(toolPayOrder);
    }
    @Override
    public int deleteToolPayOrderByIds(Long[] ids) {
        return payOrderMapper.deleteToolPayOrderByIds(ids);
    }
    @Override
    public int deleteToolPayOrderById(Long id) {
        return payOrderMapper.deleteToolPayOrderById(id);
    }

    // ======================== 新增支付相关 ========================
    @Resource
    private ToolPayOrderMapper payOrderMapper;
    @Resource
    private ToolGoodsMapper goodsMapper;
    @Resource
    private SysUserMapper userMapper;
    @Resource
    private WxPayConfig wxPayConfig;  // 自定义配置（含 notifyUrl 等）

    private final ObjectMapper objectMapper = new ObjectMapper();



    // ========== 1. 获取商品列表 ==========
    public List<ToolGoods> getGoodsList() {
        ToolGoods toolGoods = new ToolGoods();
        toolGoods.setStatus(1L);
        return goodsMapper.selectToolGoodsList(toolGoods);
    }

    // ========== 2. 创建支付订单（核心方法） ==========
    @Transactional(rollbackFor = Exception.class)
    public Map<String, String> createPayOrder(PayOrderVo payOrderVo) throws Exception {
        logger.info("{}开始创建订单...", DateUtils.getTime());
        Integer goodsId = payOrderVo.getGoodsId();
        // 2.1 查询商品
        ToolGoods goods = goodsMapper.selectToolGoodsById(Long.valueOf(goodsId));
        if (goods == null || goods.getStatus() != 1) {
            throw new RuntimeException("商品不存在或已下架");
        }

        String userId = payOrderVo.getUserId();
        SysUser sysUser = userMapper.selectUserById(Long.valueOf(userId));
        String openId = sysUser.getOpenId();
        if (sysUser == null || StringUtils.isEmpty(openId)) {
            throw new RuntimeException("用户不存在");
        }

        // 2.2 生成订单号
        String orderNo = "PAY" + DateTimeFormatter.ofPattern("yyyyMMddHHmmss").format(LocalDateTime.now())
                + UUID.randomUUID().toString().substring(0, 6);

        logger.info("{}订单号：{}", DateUtils.getTime(), orderNo);

        // 2.3 插入订单
        ToolPayOrder order = new ToolPayOrder();
        order.setOrderNo(orderNo);
        order.setOpenid(openId);
        order.setGoodsId(Long.valueOf(goodsId));
        order.setTotalAmount(goods.getPrice());
        order.setPayStatus(0L);
        payOrderMapper.insertToolPayOrder(order);

        // 2.4 调用微信预下单接口（HTTP 方式）
        String prepayId = createWechatPrepay(orderNo, openId, goods);

        // 2.5 生成小程序支付签名
        Map<String, String> payParams = buildPayParams(prepayId);

        // 2.6 组装返回参数
        Map<String, String> resultMap = new HashMap<>();
        resultMap.put("orderNo", orderNo);
        resultMap.put("timeStamp", payParams.get("timeStamp"));
        resultMap.put("nonceStr", payParams.get("nonceStr"));
        resultMap.put("package", payParams.get("package"));
        resultMap.put("signType", "RSA");
        resultMap.put("paySign", payParams.get("paySign"));
        return resultMap;
    }

    // ========== 3. 调用微信预下单接口 ==========
    private String createWechatPrepay(String orderNo, String openid, ToolGoods goods) throws Exception {
        // 3.1 构建请求体
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("appid", wxPayConfig.getAppId());
        body.put("mchid", wxPayConfig.getMchId());
        body.put("description", goods.getGoodsName());
        body.put("out_trade_no", orderNo);
        body.put("notify_url", wxPayConfig.getNotifyUrl());

        // 金额（单位：分）
        Map<String, Object> amount = new HashMap<>();
        amount.put("total", goods.getPrice().multiply(new BigDecimal("100")).intValue());
        amount.put("currency", "CNY");
        body.put("amount", amount);

        // 付款人
        Map<String, String> payer = new HashMap<>();
        payer.put("openid", openid);
        body.put("payer", payer);

        logger.info("{}实际回调地址: {}", DateUtils.getTime(), wxPayConfig.getNotifyUrl());

        String jsonBody = objectMapper.writeValueAsString(body);

        // 3.2 构建 HTTP 请求
        String url = "https://api.mch.weixin.qq.com/v3/pay/transactions/jsapi";
        HttpPost httpPost = new HttpPost(url);
        httpPost.setHeader("Content-Type", "application/json");
        httpPost.setHeader("Accept", "application/json");
        httpPost.setHeader("User-Agent", "WeChatPay-Java/0.2.17");

        // 3.3 生成签名（Authorization 头）
        String authorization = buildAuthorization("POST", "/v3/pay/transactions/jsapi", jsonBody);
        httpPost.setHeader("Authorization", authorization);

        httpPost.setEntity(new StringEntity(jsonBody, StandardCharsets.UTF_8));

        // 3.4 发送请求
        try (CloseableHttpClient client = HttpClients.createDefault();
             CloseableHttpResponse response = client.execute(httpPost)) {

            String respBody = new BufferedReader(
                    new InputStreamReader(response.getEntity().getContent(), StandardCharsets.UTF_8))
                    .lines().collect(Collectors.joining("\n"));

            if (response.getStatusLine().getStatusCode() != 200) {
                throw new RuntimeException("微信下单失败: " + respBody);
            }

            // 3.5 解析 prepay_id
            Map<String, Object> respMap = objectMapper.readValue(respBody, Map.class);

            return (String) respMap.get("prepay_id");
        }
    }

    // ========== 4. 构建 Authorization 签名头 ==========
    private String buildAuthorization(String method, String urlPath, String body) throws Exception {
        String timestamp = String.valueOf(System.currentTimeMillis() / 1000);
        String nonceStr = UUID.randomUUID().toString().replace("-", "").substring(0, 32);
        String message = method + "\n" + urlPath + "\n" + timestamp + "\n" + nonceStr + "\n" + body + "\n";

        // 直接拿缓存私钥，不再读文件
        PrivateKey privateKey = wxPayConfig.getMerchantPrivateKey();
        Signature sign = Signature.getInstance("SHA256withRSA");
        sign.initSign(privateKey);
        sign.update(message.getBytes(StandardCharsets.UTF_8));
        String signature = Base64.getEncoder().encodeToString(sign.sign());

        return "WECHATPAY2-SHA256-RSA2048 " +
                "mchid=\"" + wxPayConfig.getMchId() + "\"," +
                "nonce_str=\"" + nonceStr + "\"," +
                "timestamp=\"" + timestamp + "\"," +
                "serial_no=\"" + wxPayConfig.getMchSerialNo() + "\"," +
                "signature=\"" + signature + "\"";
    }

    // ========== 6. 生成小程序支付签名 ==========
    private Map<String, String> buildPayParams(String prepayId) throws Exception {
        String appId = wxPayConfig.getAppId();
        String timeStamp = String.valueOf(System.currentTimeMillis() / 1000);
        String nonceStr = UUID.randomUUID().toString().replace("-", "").substring(0, 32);
        String packageStr = "prepay_id=" + prepayId;

        // 6.1 构建待签名字符串（4行，每行以 \n 结尾）[reference:3]
        String signMessage = appId + "\n" + timeStamp + "\n" + nonceStr + "\n" + packageStr + "\n";

        // 6.2 用商户私钥签名
        PrivateKey privateKey = wxPayConfig.getMerchantPrivateKey();
        Signature sign = Signature.getInstance("SHA256withRSA");
        sign.initSign(privateKey);
        sign.update(signMessage.getBytes(StandardCharsets.UTF_8));
        String paySign = Base64.getEncoder().encodeToString(sign.sign());

        // 6.3 返回支付参数
        Map<String, String> params = new HashMap<>();
        params.put("appId", appId);
        params.put("timeStamp", timeStamp);
        params.put("nonceStr", nonceStr);
        params.put("package", packageStr);
        params.put("paySign", paySign);
        return params;
    }

    // ========== 7. 支付回调处理 ==========
    @Transactional(rollbackFor = Exception.class)
    public String payNotify(String orderNo, String transactionId, String openid) {
        ToolPayOrder toolPayOrder = new ToolPayOrder();
        toolPayOrder.setOrderNo(orderNo);
        List<ToolPayOrder> toolPayOrders = payOrderMapper.selectToolPayOrderList(toolPayOrder);
        ToolPayOrder order = toolPayOrders != null && !toolPayOrders.isEmpty() ? toolPayOrders.get(0) : null;
        if (order == null || order.getPayStatus() != 0) {
            return "SUCCESS";
        }

        // 更新订单
        order.setPayStatus(1L);
        order.setTransactionId(transactionId);
        order.setPayTime(new Date());
        payOrderMapper.updateToolPayOrder(order);

        // 发放权益
        ToolGoods goods = goodsMapper.selectToolGoodsById(order.getGoodsId());
        SysUser user = userMapper.selectUserByOpenId(openid);

        // ==================== VIP 时长处理（精确到秒） ====================
        if (goods.getVipDays() != null && goods.getVipDays() > 0) {
            // 1. 获取新购买的等级
            VipType newType = VipType.fromDays(goods.getVipDays());
            int newLevel = (newType != null) ? newType.getLevel() : 0;
            int addDays = goods.getVipDays().intValue(); // 购买的天数

            // 2. 获取当前用户等级
            Long currentLevelLong = user.getVipLevel();
            int currentLevel = (currentLevelLong != null) ? currentLevelLong.intValue() : 0;

            // 3. 计算新的到期时间
            Calendar cal = Calendar.getInstance();
            Date now = new Date();

            if (currentLevel > 0 && user.getVipEnd() != null && !user.getVipEnd().isEmpty()) {
                // ----- 已是VIP：续费累加 -----
                try {
                    Date currentEnd = yyyyMMddHHmmss.parse(user.getVipEnd());
                    // 如果当前到期时间晚于现在，从到期时间开始累加；否则从当前时间开始
                    if (currentEnd.after(now)) {
                        cal.setTime(currentEnd);
                    } else {
                        // 已过期，从当前时刻重新开始
                        cal.setTime(now);
                    }
                } catch (ParseException e) {
                    // 解析失败，从当前时刻重新开始
                    cal.setTime(now);
                }
                // 累加购买的天数
                cal.add(Calendar.DAY_OF_MONTH, addDays);
                user.setVipEnd(yyyyMMddHHmmss.format(cal.getTime()));

                // 等级升级：取较高者（买低等级/同等级不降级）
                if (newLevel > currentLevel) {
                    user.setVipLevel((long) newLevel);
                }

                logger.info("用户 {} 续费VIP，新增天数：{}，新到期时间：{}，当前等级：{}",
                        user.getOpenId(), addDays, user.getVipEnd(), user.getVipLevel());

            } else {
                // ----- 首次开通VIP：从当前时刻开始 -----
                // 开始时间精确到秒
                user.setVipStart(yyyyMMddHHmmss.format(now));

                // 结束时间 = 当前时间 + 购买天数
                cal.setTime(now);
                cal.add(Calendar.DAY_OF_MONTH, addDays);
                user.setVipEnd(yyyyMMddHHmmss.format(cal.getTime()));

                // 设置VIP等级
                user.setVipLevel((long) newLevel);

                logger.info("用户 {} 首次开通VIP，等级：{}，到期时间：{}",
                        user.getOpenId(), newLevel, user.getVipEnd());
            }
            // 统一更新用户
            userMapper.updateUser(user);
        } else {
            // ----- 次数包处理 -----
            user.setAdvancedNum(user.getAdvancedNum() + goods.getGiveNum().intValue());
            userMapper.updateUser(user);
            logger.info("用户 {} 增加次数包：{} 次", user.getOpenId(), goods.getGiveNum());
        }
        userMapper.updateUser(user);
        return "SUCCESS";
    }

    // ========== 8. 查询订单 ==========
    public ToolPayOrder getOrderDetail(String orderNo) {
        ToolPayOrder toolPayOrder = new ToolPayOrder();
        toolPayOrder.setOrderNo(orderNo);
        List<ToolPayOrder> toolPayOrders = payOrderMapper.selectToolPayOrderList(toolPayOrder);
        return toolPayOrders != null && !toolPayOrders.isEmpty() ? toolPayOrders.get(0) : null;
    }



    @Override
    public Map<String, Object> getPrice() {
        Map<String, Object> result = new HashMap<>();
        ToolGoods toolGoods = new ToolGoods();
        toolGoods.setStatus(1L);
        List<ToolGoods> toolGoodsList = goodsMapper.selectToolGoodsList(toolGoods);
        String advancedText = "邀请1位新用户，得3次额度";
        String vipPriceText = toolGoodsList.stream().map(obj ->  obj.getPrice() + "元" + obj.getGoodsName().substring(0, 2)).collect(Collectors.joining(" "));
        result.put("advancedText", advancedText);
        result.put("vipPriceText", vipPriceText);
        return result;
    }

    @Override
    public AjaxResult getMeOrderList(Integer page, Integer pageSize, Integer status) {

        ToolGoods toolGood = new ToolGoods();
        toolGood.setStatus(1L);
        List<ToolGoods> toolGoods = toolGoodsMapper.selectToolGoodsList(toolGood);
        Map<Long, ToolGoods> toolGoodsMap = toolGoods.stream().collect(Collectors.toMap(obj -> obj.getId(), Function.identity()));

        Map<String, Object> hashMap = new HashMap<>();
        LoginUser loginUser = SecurityUtils.getLoginUser();
        SysUser sysUser = userMapper.selectUserById(loginUser.getUserId());

        // 处理分页偏移量
        page = page != null ? page : 1;
        pageSize = pageSize != null ? pageSize : 10;

        ToolPayOrder toolPayOrder = new ToolPayOrder();
        toolPayOrder.setOpenid(sysUser.getOpenId());
        if (status != null && status > -1) {
            toolPayOrder.setPayStatus(Long.valueOf(status));
        }

        List<ToolPayOrder> list = payOrderMapper.selectToolPayOrderList(toolPayOrder);
        List<ToolPayOrder> resList = list.stream().skip((page - 1) * pageSize).limit(pageSize).collect(Collectors.toList());
        if (resList != null && resList.size() > 0) {
            for (ToolPayOrder order : resList) {
                order.setGoodsName(toolGoodsMap.get(order.getGoodsId()).getGoodsName());
            }
        }
        hashMap.put("total", list != null ? list.size() : 0);
        hashMap.put("list", resList);
        return AjaxResult.success(hashMap);
    }

}