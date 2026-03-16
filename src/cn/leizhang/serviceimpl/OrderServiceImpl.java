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
import cn.leizhang.domain.Goods;
import cn.leizhang.domain.Order;
import cn.leizhang.domain.OrderDetail;
import cn.leizhang.domain.ShoppingCart;
import cn.leizhang.exception.StockInsufficientException;
import cn.leizhang.service.GoodsService;
import cn.leizhang.service.OrderService;

public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderMapper orderMapper;
    
    @Autowired
    private GoodsService goodsService;
    
    @Autowired
    private GoodsMapper goodsMapper;
    
    /**
     * 从购物车创建订单（带库存校验）
     */
    @Override
    @Transactional
    public Order createOrderFromCart(ShoppingCart shopcart, Long userid, 
            String shippingAddress, String receiverName, String receiverPhone) {
        
        if (shopcart == null || shopcart.getGoodsList() == null || shopcart.getGoodsList().isEmpty()) {
            throw new RuntimeException("购物车为空");
        }
        
        // 1. 校验库存是否充足
        List<StockCheckItem> stockCheckItems = new ArrayList<StockCheckItem>();
        HashMap<String, Integer> goodsList = shopcart.getGoodsList();
        
        for (Map.Entry<String, Integer> entry : goodsList.entrySet()) {
            String goodsId = entry.getKey();
            int quantity = entry.getValue();
            
            Goods goods = goodsService.selectGoodsById(goodsId);
            if (goods == null) {
                throw new RuntimeException("商品不存在：" + goodsId);
            }
            
            // 检查库存
            if (!goodsService.checkStock(goodsId, quantity)) {
                throw new StockInsufficientException(goodsId, goods.getGoodsname(), 
                        quantity, goods.getNum());
            }
            
            stockCheckItems.add(new StockCheckItem(goodsId, quantity, goods));
        }
        
        // 2. 扣减库存（使用乐观锁）
        for (StockCheckItem item : stockCheckItems) {
            boolean deducted = goodsService.deductStock(item.goodsId, item.quantity);
            if (!deducted) {
                throw new StockInsufficientException(item.goodsId, item.goods.getGoodsname(), 
                        item.quantity, item.goods.getNum());
            }
        }
        
        // 3. 生成订单号
        String orderNo = orderMapper.generateOrderNo();
        
        // 4. 创建订单
        Order order = new Order();
        order.setUserid(userid);
        order.setOrderNo(orderNo);
        order.setTotalAmount(shopcart.getTotal_Money());
        order.setStatus(Order.STATUS_PENDING);
        order.setCreateTime(new Date());
        order.setShippingAddress(shippingAddress);
        order.setReceiverName(receiverName);
        order.setReceiverPhone(receiverPhone);
        
        orderMapper.insertOrder(order);
        
        // 5. 创建订单详情
        for (StockCheckItem item : stockCheckItems) {
            OrderDetail detail = new OrderDetail();
            detail.setOrderid(order.getOrderid());
            detail.setGoodsid(item.goodsId);
            detail.setGoodsname(item.goods.getGoodsname());
            detail.setGoodsprice(item.goods.getGoodsprice());
            detail.setQuantity(item.quantity);
            detail.setSubtotal(item.goods.getGoodsprice() * item.quantity);
            
            orderMapper.insertOrderDetail(detail);
        }
        
        return order;
    }
    
    /**
     * 支付订单
     */
    @Override
    @Transactional
    public boolean payOrder(Long orderId) {
        Order order = orderMapper.selectOrderById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        
        if (order.getStatus() != Order.STATUS_PENDING) {
            throw new RuntimeException("订单状态不正确，无法支付");
        }
        
        // 更新订单状态为已支付
        order.setStatus(Order.STATUS_PAID);
        order.setPayTime(new Date());
        orderMapper.updateOrderStatus(order);
        
        return true;
    }
    
    /**
     * 取消订单（恢复库存）
     */
    @Override
    @Transactional
    public boolean cancelOrder(Long orderId) {
        Order order = orderMapper.selectOrderById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        
        if (order.getStatus() != Order.STATUS_PENDING) {
            throw new RuntimeException("只能取消待支付订单");
        }
        
        // 恢复库存
        List<OrderDetail> details = orderMapper.selectOrderDetailsByOrderId(orderId);
        for (OrderDetail detail : details) {
            goodsService.restoreStock(detail.getGoodsid(), detail.getQuantity());
        }
        
        // 更新订单状态为已取消
        order.setStatus(Order.STATUS_CANCELLED);
        orderMapper.updateOrderStatus(order);
        
        return true;
    }
    
    @Override
    public Order getOrderById(Long orderId) {
        Order order = orderMapper.selectOrderById(orderId);
        if (order != null) {
            List<OrderDetail> details = orderMapper.selectOrderDetailsByOrderId(orderId);
            order.setOrderDetails(details);
        }
        return order;
    }
    
    @Override
    public List<Order> getOrdersByUserId(Long userid) {
        List<Order> orders = orderMapper.selectOrdersByUserId(userid);
        for (Order order : orders) {
            List<OrderDetail> details = orderMapper.selectOrderDetailsByOrderId(order.getOrderid());
            order.setOrderDetails(details);
        }
        return orders;
    }
    
    // 内部类用于库存检查
    private static class StockCheckItem {
        String goodsId;
        int quantity;
        Goods goods;
        
        StockCheckItem(String goodsId, int quantity, Goods goods) {
            this.goodsId = goodsId;
            this.quantity = quantity;
            this.goods = goods;
        }
    }
}
