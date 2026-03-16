package cn.leizhang.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.apache.commons.codec.binary.Base64;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import cn.leizhang.domain.Order;
import cn.leizhang.domain.ShoppingCart;
import cn.leizhang.domain.User;
import cn.leizhang.service.OrderService;
import cn.leizhang.service.ShoppingCartService;

@Controller
public class OrderController {

	@Autowired
	private OrderService orderService;

	@Autowired
	private ShoppingCartService shoppingCartService;

	// 确认订单页面（从购物车进入）
	@RequestMapping(value = "/confirmOrder")
	public String confirmOrder(HttpSession session, Model model) {
		User user = (User) session.getAttribute("LoginUser");
		if (user == null) {
			return "redirect:/login";
		}

		ShoppingCart shoppingCart = (ShoppingCart) session.getAttribute("shoppingcart2");
		if (shoppingCart == null || shoppingCart.getGoodsList() == null ||
			shoppingCart.getGoodsList().isEmpty()) {
			return "redirect:/cart";
		}

		model.addAttribute("user", user);
		model.addAttribute("shoppingCart", shoppingCart);
		return "confirmOrder";
	}

	// 创建订单
	@RequestMapping(value = "/createOrder")
	@ResponseBody
	public Map<String, Object> createOrder(@RequestParam("shippingAddress") String shippingAddress,
									   @RequestParam("receiverName") String receiverName,
									   @RequestParam("receiverPhone") String receiverPhone,
									   HttpSession session,
									   HttpServletRequest request,
									   HttpServletResponse response) {
		Map<String, Object> result = new HashMap<String, Object>();

		User user = (User) session.getAttribute("LoginUser");
		if (user == null) {
			result.put("success", false);
			result.put("message", "请先登录");
			return result;
		}

		ShoppingCart shoppingCart = (ShoppingCart) session.getAttribute("shoppingcart2");
		if (shoppingCart == null || shoppingCart.getGoodsList() == null ||
			shoppingCart.getGoodsList().isEmpty()) {
			result.put("success", false);
			result.put("message", "购物车为空");
			return result;
		}

		try {
			Order order = orderService.createOrder(user.getUserid(), shoppingCart,
					shippingAddress, receiverName, receiverPhone);

			if (order != null) {
				// 清空购物车
				Cookie[] cookies = request.getCookies();
				Cookie cookie = shoppingCartService.cookieSearch(cookies);
				if (cookie != null) {
					cookie.setValue("");
					cookie.setMaxAge(0);
					response.addCookie(cookie);
				}
				session.removeAttribute("shoppingcart2");
				session.removeAttribute("cartItem");

				result.put("success", true);
				result.put("orderNo", order.getOrderNo());
				result.put("message", "订单创建成功");
			} else {
				result.put("success", false);
				result.put("message", "订单创建失败");
			}
		} catch (Exception e) {
			result.put("success", false);
			result.put("message", e.getMessage());
		}

		return result;
	}

	// 订单成功页面
	@RequestMapping(value = "/orderSuccess")
	public String orderSuccess(@RequestParam("orderNo") String orderNo,
							   Model model) {
		Order order = orderService.selectOrderByOrderNo(orderNo);
		if (order != null) {
			List<cn.leizhang.domain.OrderDetail> details = orderService.selectOrderDetailsByOrderId(order.getOrderid());
			order.setOrderDetails(details);
		}
		model.addAttribute("order", order);
		return "orderSuccess";
	}

	// 我的订单
	@RequestMapping(value = "/myOrders")
	public String myOrders(HttpSession session, Model model) {
		User user = (User) session.getAttribute("LoginUser");
		if (user == null) {
			return "redirect:/login";
		}

		List<Order> orders = orderService.selectOrdersByUserId(user.getUserid());
		model.addAttribute("orders", orders);
		return "myOrders";
	}

	// 订单详情
	@RequestMapping(value = "/orderDetail")
	public String orderDetail(@RequestParam("orderid") Long orderid,
							  HttpSession session, Model model) {
		User user = (User) session.getAttribute("LoginUser");
		if (user == null) {
			return "redirect:/login";
		}

		Order order = orderService.selectOrderById(orderid);
		if (order == null || !order.getUserid().equals(user.getUserid())) {
			return "redirect:/myOrders";
		}

		List<cn.leizhang.domain.OrderDetail> details = orderService.selectOrderDetailsByOrderId(orderid);
		order.setOrderDetails(details);

		model.addAttribute("order", order);
		return "orderDetail";
	}

	// 支付订单
	@RequestMapping(value = "/payOrder")
	@ResponseBody
	public Map<String, Object> payOrder(@RequestParam("orderNo") String orderNo,
									HttpSession session) {
		Map<String, Object> result = new HashMap<String, Object>();

		User user = (User) session.getAttribute("LoginUser");
		if (user == null) {
			result.put("success", false);
			result.put("message", "请先登录");
			return result;
		}

		boolean success = orderService.payOrder(orderNo);
		result.put("success", success);
		result.put("message", success ? "支付成功" : "支付失败");

		return result;
	}

	// 取消订单
	@RequestMapping(value = "/cancelOrder")
	@ResponseBody
	public Map<String, Object> cancelOrder(@RequestParam("orderNo") String orderNo,
									   HttpSession session) {
		Map<String, Object> result = new HashMap<String, Object>();

		User user = (User) session.getAttribute("LoginUser");
		if (user == null) {
			result.put("success", false);
			result.put("message", "请先登录");
			return result;
		}

		Order order = orderService.selectOrderByOrderNo(orderNo);
		if (order == null || !order.getUserid().equals(user.getUserid())) {
			result.put("success", false);
			result.put("message", "订单不存在");
			return result;
		}

		boolean success = orderService.cancelOrder(orderNo);
		result.put("success", success);
		result.put("message", success ? "订单取消成功" : "订单取消失败");

		return result;
	}
}
