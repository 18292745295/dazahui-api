package com.tool.web.controller.api;
import com.tool.common.core.domain.AjaxResult;
import com.tool.system.domain.ToolPayOrder;
import com.tool.system.domain.vo.PayOrderVo;
import com.tool.system.service.IToolPayOrderService;
import com.wechat.pay.java.core.notification.NotificationParser;
import com.wechat.pay.java.core.notification.RequestParam;
import com.wechat.pay.java.service.payments.model.Transaction;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

/*
 * @Discription: 支付
 * @Author: bx.zhao
 * @Date: 2026/6/22 10:15
 */
@RestController
@RequestMapping("/api/pay")
public class PayControllerV1 {

    private Logger logger = LoggerFactory.getLogger(PayControllerV1.class);

    @Resource
    private IToolPayOrderService payService;

    @Resource
    private NotificationParser notificationParser;

    /*
     * @Discription: 商品列表
     * @Author: bx.zhao
     * @Date: 2026/6/27 20:28
     * @Return com.tool.common.core.domain.AjaxResult
     */
    @GetMapping("/goods/list")
    public AjaxResult goodsList() {
        return AjaxResult.success(payService.getGoodsList());
    }

    /*
     * @Discription: 创建订单
     * @Author: bx.zhao
     * @Date: 2026/6/27 20:29
     * @param payOrderVo
     * @Return com.tool.common.core.domain.AjaxResult
     */
    @PostMapping("/create")
    public AjaxResult createPay(@RequestBody PayOrderVo payOrderVo) throws Exception  {
        return AjaxResult.success(payService.createPayOrder(payOrderVo));
    }

    /*
     * @Discription: 查询订单详情
     * @Author: bx.zhao
     * @Date: 2026/6/27 20:29
     * @param orderNo
     * @Return com.tool.system.domain.ToolPayOrder
     */
    @GetMapping("/order/detail/{orderNo}")
    public ToolPayOrder orderDetail(@PathVariable String orderNo) {
        return payService.getOrderDetail(orderNo);
    }

    /*
     * @Discription: 支付回调
     * @Author: bx.zhao
     * @Date: 2026/6/27 20:29
     * @param body
     * @param serialNumber
     * @param signature
     * @param timestamp
     * @param nonce
     * @Return java.lang.String
     */
//    @PostMapping("/callback")
    @ResponseBody
    public String payCallback(
            @RequestBody String body,
            @RequestHeader("Wechatpay-Serial") String serialNumber,
            @RequestHeader("Wechatpay-Signature") String signature,
            @RequestHeader("Wechatpay-Timestamp") String timestamp,
            @RequestHeader("Wechatpay-Nonce") String nonce) throws Exception {

        // 使用参数构建 RequestParam
        RequestParam param = new RequestParam.Builder()
                .serialNumber(serialNumber)
                .signature(signature)
                .timestamp(timestamp)
                .nonce(nonce)
                .body(body)
                .build();

        try {
            // 验签+解密
            Transaction transaction = notificationParser.parse(param, Transaction.class);
            String orderNo = transaction.getOutTradeNo();
            String transactionId = transaction.getTransactionId();
            String openid = transaction.getPayer().getOpenid();
            return payService.payNotify(orderNo, transactionId, openid);
        } catch (Exception e) {
            // 记录日志，但必须返回 "FAIL" 让微信重试
            logger.error("回调处理失败", e);
            return "FAIL";
        }
    }

    /*
     * @Discription: 邀请提示内容
     * @Author: bx.zhao
     * @Date: 2026/6/27 20:30
     * @Return com.tool.common.core.domain.AjaxResult
     */
    @GetMapping("/getPrice")
    public AjaxResult getPrice() throws Exception  {
        return AjaxResult.success(payService.getPrice());
    }


    /*
     * @Discription: 我的订单列表
     * @Author: bx.zhao
     * @Date: 2026/6/28 15:52
     * @param page
     * @param pageSize
     * @param status
     * @Return com.tool.common.core.domain.AjaxResult
     */
    @GetMapping("/getMeOrderList")
    public AjaxResult getMeOrderList(Integer page, Integer pageSize, Integer status) {
        return payService.getMeOrderList(page, pageSize, status);
    }
}