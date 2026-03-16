package cn.leizhang.controller;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import net.sf.json.JSONObject;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import cn.leizhang.domain.Order;
import cn.leizhang.domain.ShoppingCart;
import cn.leizhang.domain.User;
import cn.leizhang.exception.StockInsufficientException;
import cn.leizhang.service.OrderService;
import cn.leizhang.service.ShoppingCartService;

@Controller
public class OrderController {

    @Autowired
    private OrderService orderService;
    
    @Autowired
    private ShoppingCartService shoppingCartService;
    
    /**
     * 创建订单页面
     */
    @RequestMapping(value = "/checkout")
    public String checkout(HttpSession session, Model model) {
        ShoppingCart shopcart = (ShoppingCart) session.getAttribute("shoppingcart2");
        if (shopcart == null || shopcart.getGoodsList() == null || shopcart.getGoodsList().isEmpty()) {
            return "redirect:/cart";
        }
        
        // 检查库存
        ShoppingCartService.StockCheckResult stockResult = shoppingCartService.checkCartStock(shopcart);
        if (!stockResult.isAllInStock()) {
            model.addAttribute("stockErrors", stockResult.getInsufficientItems());
            return "cart";
        }
        
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }
        
        model.addAttribute("shopcart", shopcart);
        return "checkout";
    }
    
    /**
     * 创建订单（带库存校验和扣减）
     */
    @RequestMapping(value = "/createOrder")
    @ResponseBody
    public void createOrder(HttpServletRequest request, HttpServletResponse response, 
            HttpSession session,
            @RequestParam(value = "shippingAddress", required = false) String shippingAddress,
            @RequestParam(value = "receiverName", required = false) String receiverName,
            @RequestParam(value = "receiverPhone", required = false) String receiverPhone) throws IOException {
        
        response.setContentType("application/json;charset=UTF-8");
        PrintWriter out = response.getWriter();
        JSONObject json = new JSONObject();
        
        try {
            ShoppingCart shopcart = (ShoppingCart) session.getAttribute("shoppingcart2");
            if (shopcart == null || shopcart.getGoodsList() == null || shopcart.getGoodsList().isEmpty()) {
                json.put("success", false);
                json.put("message", "购物车为空");
                out.print(json.toString());
                out.flush();
                out.close();
                return;
            }
            
            User user = (User) session.getAttribute("user");
            if (user == null) {
                json.put("success", false);
                json.put("message", "请先登录");
                out.print(json.toString());
                out.flush();
                out.close();
                return;
            }
            
            // 使用用户默认信息（如果没有提供）
            if (shippingAddress == null || shippingAddress.trim().isEmpty()) {
                shippingAddress = user.getAddress();
            }
            if (receiverName == null || receiverName.trim().isEmpty()) {
                receiverName = user.getTruename();
            }
            if (receiverPhone == null || receiverPhone.trim().isEmpty()) {
                receiverPhone = user.getPhone();
            }
            
            // 创建订单（内部会校验并扣减库存）
            Order order = orderService.createOrderFromCart(shopcart, user.getUserid(), 
                    shippingAddress, receiverName, receiverPhone);
            
            // 清空购物车
            session.removeAttribute("shoppingcart2");
            session.removeAttribute("cartItem");
            
            json.put("success", true);
            json.put("message", "订单创建成功");
            json.put("orderId", order.getOrderid());
            json.put("orderNo", order.getOrderNo());
            
        } catch (StockInsufficientException e) {
            json.put("success", false);
            json.put("message", e.getMessage());
            json.put("goodsId", e.getGoodsId());
            json.put("goodsName", e.getGoodsName());
            json.put("requestedQuantity", e.getRequestedQuantity());
            json.put("availableStock", e.getAvailableStock());
        } catch (Exception e) {
            json.put("success", false);
            json.put("message", "创建订单失败：" + e.getMessage());
        }
        
        out.print(json.toString());
        out.flush();
        out.close();
    }
    
    /**
     * 支付订单
     */
    @RequestMapping(value = "/payOrder")
    @ResponseBody
    public void payOrder(HttpServletResponse response, 
            @RequestParam("orderId") Long orderId) throws IOException {
        
        response.setContentType("application/json;charset=UTF-8");
        PrintWriter out = response.getWriter();
        JSONObject json = new JSONObject();
        
        try {
            boolean success = orderService.payOrder(orderId);
            json.put("success", success);
            json.put("message", "支付成功");
        } catch (Exception e) {
            json.put("success", false);
            json.put("message", "支付失败：" + e.getMessage());
        }
        
        out.print(json.toString());
        out.flush();
        out.close();
    }
    
    /**
     * 取消订单（恢复库存）
     */
    @RequestMapping(value = "/cancelOrder")
    @ResponseBody
    public void cancelOrder(HttpServletResponse response, 
            @RequestParam("orderId") Long orderId) throws IOException {
        
        response.setContentType("application/json;charset=UTF-8");
        PrintWriter out = response.getWriter();
        JSONObject json = new JSONObject();
        
        try {
            boolean success = orderService.cancelOrder(orderId);
            json.put("success", success);
            json.put("message", "订单已取消，库存已恢复");
        } catch (Exception e) {
            json.put("success", false);
            json.put("message", "取消失败：" + e.getMessage());
        }
        
        out.print(json.toString());
        out.flush();
        out.close();
    }
    
    /**
     * 查看订单详情
     */
    @RequestMapping(value = "/orderDetail")
    public String orderDetail(@RequestParam("orderId") Long orderId, 
            HttpSession session, Model model) {
        
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }
        
        Order order = orderService.getOrderById(orderId);
        if (order == null || !order.getUserid().equals(user.getUserid())) {
            return "redirect:/myOrders";
        }
        
        model.addAttribute("order", order);
        return "orderDetail";
    }
    
    /**
     * 我的订单列表
     */
    @RequestMapping(value = "/myOrders")
    public String myOrders(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }
        
        List<Order> orders = orderService.getOrdersByUserId(user.getUserid());
        model.addAttribute("orders", orders);
        return "myOrders";
    }
    
    /**
     * 检查购物车库存
     */
    @RequestMapping(value = "/checkCartStock")
    @ResponseBody
    public void checkCartStock(HttpServletResponse response, HttpSession session) throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        PrintWriter out = response.getWriter();
        JSONObject json = new JSONObject();
        
        ShoppingCart shopcart = (ShoppingCart) session.getAttribute("shoppingcart2");
        if (shopcart == null) {
            json.put("success", true);
            json.put("allInStock", true);
            out.print(json.toString());
            out.flush();
            out.close();
            return;
        }
        
        ShoppingCartService.StockCheckResult result = shoppingCartService.checkCartStock(shopcart);
        json.put("success", true);
        json.put("allInStock", result.isAllInStock());
        
        if (!result.isAllInStock()) {
            List<ShoppingCartService.StockItem> items = result.getInsufficientItems();
            JSONObject[] errors = new JSONObject[items.size()];
            for (int i = 0; i < items.size(); i++) {
                ShoppingCartService.StockItem item = items.get(i);
                JSONObject itemJson = new JSONObject();
                itemJson.put("goodsId", item.getGoodsId());
                itemJson.put("goodsName", item.getGoodsName());
                itemJson.put("requestedQuantity", item.getRequestedQuantity());
                itemJson.put("availableStock", item.getAvailableStock());
                errors[i] = itemJson;
            }
            json.put("errors", errors);
        }
        
        out.print(json.toString());
        out.flush();
        out.close();
    }
}
