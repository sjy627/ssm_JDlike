package cn.leizhang.service;

import java.util.List;
import java.util.Map;

import cn.leizhang.domain.Order;
import cn.leizhang.domain.OrderDetail;
import cn.leizhang.domain.ShoppingCart;

public interface OrderService {

	// 创建订单
	Order createOrder(Long userid, ShoppingCart shoppingCart, String shippingAddress,
					  String receiverName, String receiverPhone);

	// 支付订单
	boolean payOrder(String orderNo);

	// 取消订单
	boolean cancelOrder(String orderNo);

	// 查询订单
	Order selectOrderById(Long orderid);
	Order selectOrderByOrderNo(String orderNo);
	List<Order> selectOrdersByUserId(Long userid);
	List<Order> selectAllOrders(String status, String startDate, String endDate);

	// 查询订单详情
	List<OrderDetail> selectOrderDetailsByOrderId(Long orderid);

	// 生成订单号
	String generateOrderNo();
}
