package cn.leizhang.dao;

import java.util.HashMap;
import java.util.List;

import cn.leizhang.domain.Order;
import cn.leizhang.domain.OrderDetail;

public interface OrderMapper {
    
    /**
     * 插入订单
     */
    int insertOrder(Order order);
    
    /**
     * 更新订单状态
     */
    int updateOrderStatus(Order order);
    
    /**
     * 根据ID查询订单
     */
    Order selectOrderById(Long orderid);
    
    /**
     * 根据订单号查询订单
     */
    Order selectOrderByOrderNo(String orderNo);
    
    /**
     * 根据用户ID查询订单
     */
    List<Order> selectOrdersByUserId(Long userid);
    
    /**
     * 查询所有订单（管理员用）
     */
    List<Order> selectAllOrders(HashMap<String, Object> params);
    
    /**
     * 生成订单号
     */
    String generateOrderNo();
    
    /**
     * 插入订单详情
     */
    int insertOrderDetail(OrderDetail detail);
    
    /**
     * 根据订单ID查询订单详情
     */
    List<OrderDetail> selectOrderDetailsByOrderId(Long orderid);
}
