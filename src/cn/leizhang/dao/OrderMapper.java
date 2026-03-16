package cn.leizhang.dao;

import java.util.List;
import java.util.Map;

import cn.leizhang.domain.Order;
import cn.leizhang.domain.OrderDetail;

public interface OrderMapper {

	// 订单相关
	int insertOrder(Order order);
	int updateOrderStatus(Order order);
	Order selectOrderById(Long orderid);
	Order selectOrderByOrderNo(String orderNo);
	List<Order> selectOrdersByUserId(Long userid);
	List<Order> selectAllOrders(Map<String, Object> params);

	// 订单详情相关
	int insertOrderDetail(OrderDetail orderDetail);
	List<OrderDetail> selectOrderDetailsByOrderId(Long orderid);

	// 生成订单号
	String generateOrderNo();
}
