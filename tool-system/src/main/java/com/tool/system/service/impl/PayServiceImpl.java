package com.tool.system.service.impl;

import cn.hutool.http.ContentType;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.alibaba.fastjson.JSONObject;
import com.tool.common.core.domain.entity.SysUser;
import com.tool.common.enums.VipType;
import com.tool.common.utils.SecurityUtils;
import com.tool.common.utils.StringUtils;
import com.tool.common.utils.WechatMsgUtil;
import com.tool.system.domain.ToolGoods;
import com.tool.system.domain.ToolPayOrder;
import com.tool.system.domain.vo.PayOrderVo;
import com.tool.system.mapper.SysUserMapper;
import com.tool.system.mapper.ToolGoodsMapper;
import com.tool.system.mapper.ToolPayOrderMapper;
import com.tool.system.service.PayService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import okhttp3.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StreamUtils;
import org.springframework.web.client.RestTemplate;

import javax.crypto.Cipher;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

import static org.apache.commons.codec.digest.HmacUtils.hmacSha256Hex;

@Service
public class PayServiceImpl implements PayService {

    private static final Logger logger = LoggerFactory.getLogger(PayServiceImpl.class);

    private static final SimpleDateFormat yyyyMMdd = new SimpleDateFormat("yyyy-MM-dd");

    private static final SimpleDateFormat yyyyMMddHHmmss = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");


    @Resource
    private RestTemplate restTemplate;

    @Value("${wechat.appid}")
    private String appid;

    @Value("${wechat.offerId}")
    private String offerId;

    @Value("${wechat.appKey}")          // 正式环境 AppKey
    private String appKey;

    @Value("${wechat.secret}")          // 正式环境 AppKey
    private String appSecret;

    @Value("${wechat.sandboxAppKey}")          // 正式环境 AppKey
    private String sandboxAppKey;

    @Value("${wechat.env:0}")
    private int env;  // 0=正式，1=沙箱

    // 这些 Mapper 需要您自行注入
    private final ToolGoodsMapper goodsMapper;
    private final ToolPayOrderMapper payOrderMapper;
    private final SysUserMapper userMapper;

    public PayServiceImpl(ToolGoodsMapper goodsMapper,
                          ToolPayOrderMapper payOrderMapper,
                          SysUserMapper userMapper) {
        this.goodsMapper = goodsMapper;
        this.payOrderMapper = payOrderMapper;
        this.userMapper = userMapper;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> createOrder(PayOrderVo payOrderVo) throws Exception {
        logger.info("========== 开始创建VIP会员虚拟支付订单 ==========");
        Integer goodsId = payOrderVo.getGoodsId();
        String userId = payOrderVo.getUserId();

        // 获取登录用户ID
        if (StringUtils.isEmpty(userId)) {
            userId = SecurityUtils.getUserId() + "";
            if (StringUtils.isEmpty(userId)) {
                throw new RuntimeException("用户未登录，请重新授权");
            }
        }

        // 1. 查询VIP套餐商品
        ToolGoods goods = goodsMapper.selectToolGoodsById(Long.valueOf(goodsId));
        if (goods == null || goods.getStatus() != 1) {
            throw new RuntimeException("VIP套餐不存在或已下架");
        }

        // 2. 查询用户openId、sessionKey（小程序校验签名必备）
        SysUser sysUser = userMapper.selectUserById(Long.valueOf(userId));
        if (sysUser == null || StringUtils.isEmpty(sysUser.getOpenId())) {
            throw new RuntimeException("用户信息异常，请重新登录");
        }
        String openId = sysUser.getOpenId();
        String sessionKey = sysUser.getSessionKey();
        if (StringUtils.isEmpty(sessionKey)) {
            throw new RuntimeException("登录信息已过期，请重新登录获取授权");
        }

        // 3. 生成唯一外部订单号 outTradeNo
        String orderNo = "PAY" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + UUID.randomUUID().toString().substring(0, 6);

        // 4. 数据库保存待支付订单
        ToolPayOrder order = new ToolPayOrder();
        order.setOrderNo(orderNo);
        order.setOpenid(openId);
        order.setGoodsId(Long.valueOf(goodsId));
        order.setTotalAmount(goods.getPrice());
        order.setPayStatus(0L); // 0未支付 1已支付
        payOrderMapper.insertToolPayOrder(order);
        logger.info("VIP订单入库成功，订单号：{}", orderNo);

        // ========== 5. 构造米大师标准signData TreeMap（VIP道具专用 short_series_goods） ==========
        Map<String, Object> signDataMap = new TreeMap<>();
        signDataMap.put("offerId", offerId);
        signDataMap.put("env", env);
        signDataMap.put("mode", "short_series_goods"); // 单次付费道具/会员固定值
        signDataMap.put("currencyType", "CNY");
        signDataMap.put("buyQuantity", 1); // 单次购买1份会员
        signDataMap.put("productId", String.valueOf(goods.getId()));
        // 价格转分为数字类型，解决-15016字段类型报错
        int priceCent = goods.getPrice().multiply(new BigDecimal("100")).intValue();
        signDataMap.put("goodsPrice", priceCent);
        signDataMap.put("outTradeNo", orderNo);
        signDataMap.put("attach", "");

        // FastJSON稳定序列化，避免格式差异导致签名失效
        String signDataStr = JSON.toJSONString(signDataMap,
                SerializerFeature.WriteNullStringAsEmpty,
                SerializerFeature.DisableCircularReferenceDetect
        );
        logger.info("标准signDataStr：{}", signDataStr);

        // ========== 6. 区分环境选取对应AppKey ==========
        String selectedAppKey = env == 1 ? sandboxAppKey : appKey;
        logger.info("当前环境env={}, 使用密钥AppKey={}", env, selectedAppKey);

        // ========== 7. 生成paySig（修复核心：删除小游戏前缀，仅原始signDataStr签名） ==========
        String paySig = generatePaySig(signDataStr, selectedAppKey);
        logger.info("生成paySig：{}", paySig);

        // ========== 8. 生成用户侧signature（sessionKey签名，无修改） ==========
        String signature = generateSignature(signDataStr, sessionKey);
        logger.info("生成signature：{}", signature);

        // ========== 9. 返回前端支付参数 ==========
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("orderNo", orderNo);
        result.put("offerId", offerId);
        result.put("goodsPrice", priceCent);
        result.put("paySig", paySig);
        result.put("signature", signature);
        result.put("signData", signDataMap);
        result.put("signDataStr", signDataStr);
        result.put("attach", "");
        return result;
    }

    /**
     * 小程序VIP道具付费 paySig 签名（无小游戏前缀，适配short_series_goods）
     */
    private String generatePaySig(String signDataStr, String appKey) throws Exception {
        // 必须拼接固定前缀 requestVirtualPayment&
        String signSource = "requestVirtualPayment&" + signDataStr;
        return hmacSha256Hex(signSource, appKey);
    }

    /**
     * 用户sessionKey签名，用于前端校验
     */
    private String generateSignature(String signDataStr, String sessionKey) throws Exception {
        return hmacSha256Hex(signDataStr, sessionKey);
    }

    /**
     * 标准HMAC-SHA256 输出全小写16进制（米大师统一标准）
     */
    /*private String hmacSha256Hex(String data, String secret) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        SecretKeySpec keySpec = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        mac.init(keySpec);
        byte[] hashBytes = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
        StringBuilder hexSb = new StringBuilder();
        for (byte b : hashBytes) {
            hexSb.append(String.format("%02x", b));
        }
        return hexSb.toString();
    }*/
    private String hmacSha256Hex(String data, String secret) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        SecretKeySpec keySpec = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        mac.init(keySpec);
        byte[] src = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        for (byte b : src) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) sb.append("0");
            sb.append(hex);
        }
        return sb.toString();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String payNotify(String orderNo, String transactionId, String openId) {
        // 1. 幂等处理
        ToolPayOrder order = payOrderMapper.selectToolPayOrderByOrderNo(orderNo);
        if (order == null) {
            logger.warn("订单不存在: {}", orderNo);
            return "SUCCESS";
        }
        if (order.getPayStatus() == 1) {
            logger.info("订单已处理: {}", orderNo);
            return "SUCCESS";
        }

        // 2. 更新订单
        order.setPayStatus(1L);
        order.setTransactionId(transactionId);
        order.setPayTime(new Date());
        payOrderMapper.updateToolPayOrder(order);

        // 3. 查询商品和用户
        ToolGoods goods = goodsMapper.selectToolGoodsById(order.getGoodsId());
        SysUser user = userMapper.selectUserByOpenId(openId);
        if (user == null) {
            logger.error("用户不存在，openId: {}", openId);
            return "FAIL";
        }

        // 4. 发放权益
        if (goods.getVipDays() != null && goods.getVipDays() > 0) {
            grantVip(user, goods);
        } else {
            user.setAdvancedNum(user.getAdvancedNum() + goods.getGiveNum().intValue());
            userMapper.updateUser(user);
            logger.info("用户 {} 增加次数 {} 次", openId, goods.getGiveNum());
        }
        return "SUCCESS";
    }

    private void grantVip(SysUser user, ToolGoods goods) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date now = new Date();
        Long addDays = goods.getVipDays();
        Long newLevel = getVipLevel(addDays);

        Calendar cal = Calendar.getInstance();
        if (user.getVipLevel() != null && user.getVipLevel() > 0 && user.getVipEnd() != null) {
            try {
                Date currentEnd = sdf.parse(user.getVipEnd());
                if (currentEnd.after(now)) {
                    cal.setTime(currentEnd);
                } else {
                    cal.setTime(now);
                }
            } catch (Exception e) {
                cal.setTime(now);
            }
            cal.add(Calendar.DAY_OF_MONTH, addDays.intValue());
            user.setVipEnd(sdf.format(cal.getTime()));
            if (newLevel > user.getVipLevel()) {
                user.setVipLevel(newLevel);
            }
        } else {
            user.setVipStart(sdf.format(now));
            cal.setTime(now);
            cal.add(Calendar.DAY_OF_MONTH, addDays.intValue());
            user.setVipEnd(sdf.format(cal.getTime()));
            user.setVipLevel(newLevel);
        }
        userMapper.updateUser(user);
        logger.info("用户 {} VIP 续费成功，等级 {}, 到期 {}", user.getOpenId(), user.getVipLevel(), user.getVipEnd());
    }

    private Long getVipLevel(Long days) {
        if (days >= 365) return 3L;
        if (days >= 90) return 2L;
        if (days >= 30) return 1L;
        return 0L;
    }

    @Override
    public ToolPayOrder getOrderByNo(String orderNo) {
        return payOrderMapper.selectToolPayOrderByOrderNo(orderNo);
    }

    @Override
    public String callback(String body) {
        try {
            logger.info("米大师支付回调原始报文:{}", body);
            Map<String, Object> notifyMap = JSON.parseObject(body, Map.class);
            String envStr = String.valueOf(notifyMap.getOrDefault("env", "0"));
            // 米大师验签密钥（区分沙箱/线上）
            String signKey = "1".equals(envStr) ? sandboxAppKey : appKey;

            // 解密密钥：仅小程序32位AppSecret，禁止拼接AppID
            String decryptRawKey = appSecret;
            logger.info("解密密钥AppSecret长度:{}", decryptRawKey.length());

            Map<String, Object> bizDataMap;
            String sign = (String) notifyMap.get("sign");
            if (sign != null) {
                // 明文推送分支
                String rawData = JSON.toJSONString(notifyMap, SerializerFeature.WriteMapNullValue);
                String calcSign = hmacSha256Hex("xpay_goods_deliver_notify&" + rawData, signKey);
                if (!calcSign.equals(sign)) {
                    logger.error("明文推送签名校验失败，calcSign:{},sign:{}", calcSign, sign);
                    return "FAIL";
                }
                bizDataMap = notifyMap;
            } else {
                // 加密推送分支（你当前场景）
                String encryptStr = (String) notifyMap.get("Encrypt");
                if (encryptStr == null || encryptStr.isEmpty()) {
                    logger.error("回调报文无sign、无Encrypt，非法请求");
                    return "FAIL";
                }
                // 清除密文所有换行、空格，防止Base64解码失败
                encryptStr = encryptStr.replaceAll("\\s+", "");
                // 解密
                String plainJson = decryptMidasEncrypt(encryptStr, decryptRawKey);
                logger.info("加密推送解密明文:{}", plainJson);
                bizDataMap = JSON.parseObject(plainJson, Map.class);
                // 内部报文验签
                String innerSign = (String) bizDataMap.get("sign");
                String innerRaw = JSON.toJSONString(bizDataMap, SerializerFeature.WriteMapNullValue);
                String innerCalcSign = hmacSha256Hex("xpay_goods_deliver_notify&" + innerRaw, signKey);
                if (!innerCalcSign.equals(innerSign)) {
                    logger.error("加密推送内部签名校验失败");
                    return "FAIL";
                }
            }

            // 兼容两种字段命名：驼峰/下划线
            String openId = (String) bizDataMap.getOrDefault("openid", bizDataMap.get("OpenId"));
            String outTradeNo = (String) bizDataMap.getOrDefault("out_trade_no", bizDataMap.get("outTradeNo"));
            String offerId = (String) bizDataMap.getOrDefault("offer_id", bizDataMap.get("offerId"));
            Object goodsPriceObj = bizDataMap.getOrDefault("goods_price", bizDataMap.get("goodsPrice"));
            Integer totalFee = goodsPriceObj == null ? 0 : Integer.parseInt(goodsPriceObj.toString());

            // 幂等校验
            ToolPayOrder order = payOrderMapper.selectToolPayOrderByOrderNo(outTradeNo);
            if (order == null) {
                logger.error("回调订单不存在:{}", outTradeNo);
                return "FAIL";
            }
            if (order.getPayStatus() == 1) {
                logger.info("订单已处理，直接返回成功:{}", outTradeNo);
                return "SUCCESS";
            }

            // 更新订单支付状态
            order.setPayStatus(1L);
            order.setTransactionId(outTradeNo);
            order.setPayTime(new Date());
            payOrderMapper.updateToolPayOrder(order);

            // 发放VIP/次数权益
            ToolGoods goods = goodsMapper.selectToolGoodsById(order.getGoodsId());
            SysUser user = userMapper.selectUserByOpenId(openId);

            if (goods.getVipDays() != null && goods.getVipDays() > 0) {
                VipType newType = VipType.fromDays(goods.getVipDays());
                int newLevel = (newType != null) ? newType.getLevel() : 0;
                int addDays = goods.getVipDays().intValue();
                Long currentLevelLong = user.getVipLevel();
                int currentLevel = (currentLevelLong != null) ? currentLevelLong.intValue() : 0;

                Calendar cal = Calendar.getInstance();
                Date now = new Date();
                if (currentLevel > 0 && user.getVipEnd() != null && !user.getVipEnd().isEmpty()) {
                    try {
                        Date currentEnd = yyyyMMddHHmmss.parse(user.getVipEnd());
                        if (currentEnd.after(now)) {
                            cal.setTime(currentEnd);
                        } else {
                            cal.setTime(now);
                        }
                    } catch (ParseException e) {
                        cal.setTime(now);
                    }
                    cal.add(Calendar.DAY_OF_MONTH, addDays);
                    user.setVipEnd(yyyyMMddHHmmss.format(cal.getTime()));
                    if (newLevel > currentLevel) {
                        user.setVipLevel((long) newLevel);
                    }
                    logger.info("用户 {} 续费VIP，新增天数：{}，新到期时间：{}，当前等级：{}", user.getOpenId(), addDays, user.getVipEnd(), user.getVipLevel());
                } else {
                    user.setVipStart(yyyyMMddHHmmss.format(now));
                    cal.setTime(now);
                    cal.add(Calendar.DAY_OF_MONTH, addDays);
                    user.setVipEnd(yyyyMMddHHmmss.format(cal.getTime()));
                    user.setVipLevel((long) newLevel);
                    logger.info("用户 {} 首次开通VIP，等级：{}，到期时间：{}", user.getOpenId(), newLevel, user.getVipEnd());
                }
                userMapper.updateUser(user);
            } else {
                user.setAdvancedNum(user.getAdvancedNum() + goods.getGiveNum().intValue());
                userMapper.updateUser(user);
                logger.info("用户 {} 增加次数包：{} 次", user.getOpenId(), goods.getGiveNum());
            }

            logger.info("订单{} 会员发放成功，用户{} VIP到期时间:{}", order.getOrderNo(), openId, user.getVipEnd());
            // 必须返回纯文本SUCCESS，无任何JSON包装
            return "SUCCESS";
        } catch (Exception e) {
            logger.error("米大师回调处理异常", e);
            return "FAIL";
        }
    }

    @Override
    public String midasNotify(String notifyBody) throws Exception {
        JSONObject rootJson = JSON.parseObject(notifyBody);
        String event = rootJson.getString("Event");
        // 只处理虚拟支付发货事件，其他事件直接返回成功
        if (!"xpay_goods_deliver_notify".equals(event)) {
            return "{\"code\":0}";
        }

        // ========== 1. 组装参与验签的参数（剔除无关字段） ==========
        Map<String, Object> signMap = new TreeMap<>();
        signMap.put("OpenId", rootJson.get("OpenId"));
        signMap.put("OutTradeNo", rootJson.get("OutTradeNo"));
        signMap.put("Env", rootJson.get("Env"));
        signMap.put("WeChatPayInfo", rootJson.get("WeChatPayInfo"));
        signMap.put("GoodsInfo", rootJson.get("GoodsInfo"));

        // 序列化待签名字符串
        String signSource = JSON.toJSONString(signMap, SerializerFeature.WriteNullStringAsEmpty);
        // 区分沙箱/线上推送密钥（虚拟支付后台的推送通知密钥，不是AppKey）
        String notifySecret = env == 1 ? sandboxAppKey : appKey;
        String calcSign = hmacSha256Hex(signSource, notifySecret);
        logger.info("事件推送计算签名：{}", calcSign);

        // ========== 2. 读取业务订单数据（大驼峰字段，解决订单号null问题） ==========
        String outTradeNo = rootJson.getString("OutTradeNo");
        JSONObject wechatPay = rootJson.getJSONObject("WeChatPayInfo");
        String transactionId = wechatPay.getString("TransactionId");
        Integer env = rootJson.getInteger("Env");
        // 虚拟支付发货通知默认payStatus=1（支付成功才会推送该事件）
        Integer payStatus = 1;

        // ========== 3. 业务发放权益逻辑，复用原有service ==========
        ToolPayOrder order = payOrderMapper.selectToolPayOrderByOrderNo(outTradeNo);
        if (order == null) {
            logger.error("回调订单不存在 outTradeNo:{}", outTradeNo);
            return "{\"code\":-1}";
        }
        // 幂等判断：已支付直接返回，防止重复发放权益
        if (order.getPayStatus() == 1) {
            logger.info("订单已处理，无需重复发放权益：{}", outTradeNo);
            return "{\"code\":0}";
        }
        boolean handleResult = handleMidasPayNotify(outTradeNo, transactionId, payStatus);
        return handleResult ? "{\"code\":0}" : "{\"code\":-1}";

    }

    public boolean handleMidasPayNotify(String outTradeNo, String transactionId, Integer payStatus) {
        logger.info("开始发放会员权益：{}", outTradeNo);
        // 幂等校验
        ToolPayOrder order = payOrderMapper.selectToolPayOrderByOrderNo(outTradeNo);
        if (order == null) {
            logger.error("回调订单不存在:{}", outTradeNo);
            return false;
        }
        if (order.getPayStatus() == 1) {
            logger.info("订单已处理，直接返回成功:{}", outTradeNo);
            return false;
        }
        // 更新订单支付状态
        order.setPayStatus(1L);
        order.setTransactionId(outTradeNo);
        order.setPayTime(new Date());
        payOrderMapper.updateToolPayOrder(order);

        // 发放VIP/次数权益
        ToolGoods goods = goodsMapper.selectToolGoodsById(order.getGoodsId());
        SysUser user = userMapper.selectUserByOpenId(order.getOpenid());

        if (goods.getVipDays() != null && goods.getVipDays() > 0) {
            VipType newType = VipType.fromDays(goods.getVipDays());
            int newLevel = (newType != null) ? newType.getLevel() : 0;
            int addDays = goods.getVipDays().intValue();
            Long currentLevelLong = user.getVipLevel();
            int currentLevel = (currentLevelLong != null) ? currentLevelLong.intValue() : 0;

            Calendar cal = Calendar.getInstance();
            Date now = new Date();
            if (currentLevel > 0 && user.getVipEnd() != null && !user.getVipEnd().isEmpty()) {
                try {
                    Date currentEnd = yyyyMMddHHmmss.parse(user.getVipEnd());
                    if (currentEnd.after(now)) {
                        cal.setTime(currentEnd);
                    } else {
                        cal.setTime(now);
                    }
                } catch (ParseException e) {
                    cal.setTime(now);
                }
                cal.add(Calendar.DAY_OF_MONTH, addDays);
                user.setVipEnd(yyyyMMddHHmmss.format(cal.getTime()));
                if (newLevel > currentLevel) {
                    user.setVipLevel((long) newLevel);
                }
                logger.info("用户 {} 续费VIP，新增天数：{}，新到期时间：{}，当前等级：{}", user.getOpenId(), addDays, user.getVipEnd(), user.getVipLevel());
            } else {
                user.setVipStart(yyyyMMddHHmmss.format(now));
                cal.setTime(now);
                cal.add(Calendar.DAY_OF_MONTH, addDays);
                user.setVipEnd(yyyyMMddHHmmss.format(cal.getTime()));
                user.setVipLevel((long) newLevel);
                logger.info("用户 {} 首次开通VIP，等级：{}，到期时间：{}", user.getOpenId(), newLevel, user.getVipEnd());
            }
            userMapper.updateUser(user);
        } else {
            user.setAdvancedNum(user.getAdvancedNum() + goods.getGiveNum().intValue());
            userMapper.updateUser(user);
            logger.info("用户 {} 增加次数包：{} 次", user.getOpenId(), goods.getGiveNum());
        }
        return true;
    }


    /**
     * 米大师虚拟支付道具推送AES解密
     * 密钥：小程序32位AppSecret，AES/ECB/PKCS5Padding
     */
    private String decryptMidasEncrypt(String encryptStr, String appSecret) throws Exception {
        // JDK Base64直接传字符串，不要手动getBytes
        byte[] encryptBytes = java.util.Base64.getDecoder().decode(encryptStr);
        SecretKeySpec keySpec = new SecretKeySpec(appSecret.getBytes(StandardCharsets.UTF_8), "AES");
        Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
        cipher.init(Cipher.DECRYPT_MODE, keySpec);
        byte[] plainBytes = cipher.doFinal(encryptBytes);
        return new String(plainBytes, StandardCharsets.UTF_8);
    }





}