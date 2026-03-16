package cn.leizhang.serviceimpl;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import cn.leizhang.dao.GoodsMapper;
import cn.leizhang.dao.OrderMapper;
import cn.leizhang.domain.CartItem;
import cn.leizhang.domain.Goods;
import cn.leizhang.domain.Order;
import cn.leizhang.domain.OrderDetail;
import cn.leizhang.domain.ShoppingCart;
import cn.leizhang.service.GoodsService;
import cn.leizhang.service.OrderService;
import cn.leizhang.service.ShoppingCartService;

public class OrderServiceImpl implements OrderService {

	@Autowired
	private OrderMapper orderMapper;

	@Autowired
	private GoodsMapper goodsMapper;

	@Autowired
	private GoodsService goodsService;

	@Autowired
	private ShoppingCartService shoppingCartService;

	@Override
	@Transactional
	public Order createOrder(Long userid, ShoppingCart shoppingCart, String shippingAddress,
							 String receiverName, String receiverPhone) {
		if (shoppingCart == null || shoppingCart.getGoodsList() == null ||
			shoppingCart.getGoodsList().isEmpty()) {
			return null;
		}

		// 生成订单号
		String orderNo = orderMapper.generateOrderNo();

		// 创建订单对象
		Order order = new Order();
		order.setUserid(userid);
		order.setOrderNo(orderNo);
		order.setTotalAmount(shoppingCart.getTotal_Money());
		order.setStatus("pending");
		order.setShippingAddress(shippingAddress);
		order.setReceiverName(receiverName);
		order.setReceiverPhone(receiverPhone);

		// 先扣减库存，再创建订单
		List<CartItem> cartItems = shoppingCartService.generateCartItem(shoppingCart);

		// 检查库存是否充足
		for (CartItem item : cartItems) {
			Goods goods = goodsMapper.selectGoodsByID(item.getGoodsid());
			if (goods == null || goods.getStock() == null || goods.getStock() < item.getNum()) {
				throw new RuntimeException("商品【" + item.getGoodsname() + "】库存不足，当前库存：" +
					(goods != null && goods.getStock() != null ? goods.getStock() : 0));
			}
		}

		// 扣减库存
		for (CartItem item : cartItems) {
			boolean success = goodsService.reduceStock(item.getGoodsid(), item.getNum(), orderNo);
			if (!success) {
				throw new RuntimeException("扣减商品【" + item.getGoodsname() + "】库存失败");
			}
		}

		// 插入订单
		orderMapper.insertOrder(order);

		// 插入订单详情
		for (CartItem item : cartItems) {
			OrderDetail detail = new OrderDetail();
			detail.setOrderid(order.getOrderid());
			detail.setGoodsid(Long.valueOf(item.getGoodsid()));
			detail.setGoodsname(item.getGoodsname());
			detail.setGoodsprice(item.getGoodsprice());
			detail.setQuantity(item.getNum());
			detail.setSubtotal(item.getGoodsprice() * item.getNum());
			orderMapper.insertOrderDetail(detail);
		}

		return order;
	}

	@Override
	@Transactional
	public boolean payOrder(String orderNo) {
		Order order = orderMapper.selectOrderByOrderNo(orderNo);
		if (order == null || !"pending".equals(order.getStatus())) {
			return false;
		}

		order.setStatus("paid");
		order.setPayTime(new Date());
		return orderMapper.updateOrderStatus(order) > 0;
	}

	@Override
	@Transactional
	public boolean cancelOrder(String orderNo) {
		Order order = orderMapper.selectOrderByOrderNo(orderNo);
		if (order == null || !"pending".equals(order.getStatus())) {
			return false;
		}

		// 恢复库存
		List<OrderDetail> details = orderMapper.selectOrderDetailsByOrderId(order.getOrderid());
		for (OrderDetail detail : details) {
			Goods goods = goodsMapper.selectGoodsByID(String.valueOf(detail.getGoodsid()));
			if (goods != null) {
				Integer beforeStock = goods.getStock() != null ? goods.getStock() : 0;
				Integer newStock = beforeStock + detail.getQuantity();
				goods.setStock(newStock);
				goodsMapper.updateGoodsStock(goods);

				// 记录库存恢复日志
				cn.leizhang.domain.StockLog log = new cn.leizhang.domain.StockLog();
				log.setGoodsid(detail.getGoodsid());
				log.setChangeType("add");
				log.setChangeQuantity(detail.getQuantity());
				log.setBeforeStock(beforeStock);
				log.setAfterStock(newStock);
				log.setOrderNo(orderNo);
				log.setRemark("订单取消，恢复库存");
				goodsMapper.insertStockLog(log);
			}
		}

		order.setStatus("cancelled");
		return orderMapper.updateOrderStatus(order) > 0;
	}

	@Override
	public Order selectOrderById(Long orderid) {
		return orderMapper.selectOrderById(orderid);
	}

	@Override
	public Order selectOrderByOrderNo(String orderNo) {
		return orderMapper.selectOrderByOrderNo(orderNo);
	}

	@Override
	public List<Order> selectOrdersByUserId(Long userid) {
		return orderMapper.selectOrdersByUserId(userid);
	}

	@Override
	public List<Order> selectAllOrders(String status, String startDate, String endDate) {
		Map<String, Object> params = new HashMap<String, Object>();
		params.put("status", status);
		params.put("startDate", startDate);
		params.put("endDate", endDate);
		return orderMapper.selectAllOrders(params);
	}

	@Override
	public List<OrderDetail> selectOrderDetailsByOrderId(Long orderid) {
		return orderMapper.selectOrderDetailsByOrderId(orderid);
	}

	@Override
	public String generateOrderNo() {
		return orderMapper.generateOrderNo();
	}
}
