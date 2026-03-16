package cn.leizhang.service;

import java.util.List;

import cn.leizhang.domain.Order;
import cn.leizhang.domain.OrderDetail;
import cn.leizhang.domain.ShoppingCart;

public interface OrderService {
    
    /**
     * 从购物车创建订单（带库存校验和扣减）
     * @param shopcart 购物车
     * @param userid 用户ID
     * @param shippingAddress 收货地址
     * @param receiverName 收货人姓名
     * @param receiverPhone 收货人电话
     * @return 创建的订单
     */
    Order createOrderFromCart(ShoppingCart shopcart, Long userid, 
            String shippingAddress, String receiverName, String receiverPhone);
    
    /**
     * 支付订单（再次校验库存并扣减）
     * @param orderId 订单ID
     * @return 是否支付成功
     */
    boolean payOrder(Long orderId);
    
    /**
     * 取消订单（恢复库存）
     * @param orderId 订单ID
     * @return 是否取消成功
     */
    boolean cancelOrder(Long orderId);
    
    /**
     * 根据ID查询订单
     */
    Order getOrderById(Long orderId);
    
    /**
     * 根据用户ID查询订单列表
     */
    List<Order> getOrdersByUserId(Long userid);
    
    /**
     * 创建订单结果类
     */
    public static class CreateOrderResult {
        private boolean success;
        private String message;
        private Order order;
        
        public CreateOrderResult(boolean success, String message, Order order) {
            this.success = success;
            this.message = message;
            this.order = order;
        }
        
        public boolean isSuccess() { return success; }
        public String getMessage() { return message; }
        public Order getOrder() { return order; }
    }
}
