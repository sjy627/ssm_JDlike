package cn.leizhang.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import cn.leizhang.domain.Goods;
import cn.leizhang.domain.Order;
import cn.leizhang.domain.SalesStatistics;
import cn.leizhang.domain.StockLog;
import cn.leizhang.domain.User;
import cn.leizhang.service.GoodsService;
import cn.leizhang.service.OrderService;

@Controller
public class AdminController {

	@Autowired
	private GoodsService goodsService;

	@Autowired
	private OrderService orderService;

	// 检查是否是管理员
	private boolean isAdmin(HttpSession session) {
		User user = (User) session.getAttribute("LoginUser");
		return user != null && "管理员".equals(user.getGrade());
	}

	// ==================== 库存管理 ====================

	// 商品库存管理页面
	@RequestMapping(value = "/admin/stock")
	public String stockManagement(HttpSession session, Model model) {
		if (!isAdmin(session)) {
			return "redirect:/login";
		}

		List<Goods> goodsList = goodsService.selectAllGoods();
		model.addAttribute("goodsList", goodsList);
		return "admin/stock";
	}

	// 修改商品库存
	@RequestMapping(value = "/admin/updateStock")
	@ResponseBody
	public Map<String, Object> updateStock(@RequestParam("goodsid") String goodsid,
									   @RequestParam("stock") Integer stock,
									   HttpSession session) {
		Map<String, Object> result = new HashMap<String, Object>();

		if (!isAdmin(session)) {
			result.put("success", false);
			result.put("message", "无权限操作");
			return result;
		}

		User user = (User) session.getAttribute("LoginUser");
		boolean success = goodsService.updateGoodsStock(goodsid, stock, user.getUsername());

		result.put("success", success);
		result.put("message", success ? "库存修改成功" : "库存修改失败");
		return result;
	}

	// 修改库存预警阈值
	@RequestMapping(value = "/admin/updateStockWarning")
	@ResponseBody
	public Map<String, Object> updateStockWarning(@RequestParam("goodsid") String goodsid,
											  @RequestParam("threshold") Integer threshold,
											  HttpSession session) {
		Map<String, Object> result = new HashMap<String, Object>();

		if (!isAdmin(session)) {
			result.put("success", false);
			result.put("message", "无权限操作");
			return result;
		}

		boolean success = goodsService.updateGoodsStockWarning(goodsid, threshold);

		result.put("success", success);
		result.put("message", success ? "预警阈值设置成功" : "预警阈值设置失败");
		return result;
	}

	// 库存预警列表
	@RequestMapping(value = "/admin/stockWarning")
	public String stockWarning(HttpSession session, Model model) {
		if (!isAdmin(session)) {
			return "redirect:/login";
		}

		List<Goods> lowStockGoods = goodsService.selectLowStockGoods();
		model.addAttribute("lowStockGoods", lowStockGoods);
		return "admin/stockWarning";
	}

	// 获取库存预警数量（用于页面提醒）
	@RequestMapping(value = "/admin/getStockWarningCount")
	@ResponseBody
	public Map<String, Object> getStockWarningCount(HttpSession session) {
		Map<String, Object> result = new HashMap<String, Object>();

		if (!isAdmin(session)) {
			result.put("count", 0);
			return result;
		}

		List<Goods> lowStockGoods = goodsService.selectLowStockGoods();
		result.put("count", lowStockGoods.size());
		result.put("goodsList", lowStockGoods);
		return result;
	}

	// 查看库存变动日志
	@RequestMapping(value = "/admin/stockLog")
	public String stockLog(@RequestParam("goodsid") Long goodsid,
						 HttpSession session, Model model) {
		if (!isAdmin(session)) {
			return "redirect:/login";
		}

		List<StockLog> logList = goodsService.selectStockLogByGoodsId(goodsid);
		Goods goods = goodsService.selectGoodsById(String.valueOf(goodsid));

		model.addAttribute("logList", logList);
		model.addAttribute("goods", goods);
		return "admin/stockLog";
	}

	// ==================== 销售统计 ====================

	// 销售统计页面
	@RequestMapping(value = "/admin/salesStatistics")
	public String salesStatistics(HttpSession session, Model model,
								  @RequestParam(value = "type", defaultValue = "daily") String type,
								  @RequestParam(value = "startDate", required = false) String startDate,
								  @RequestParam(value = "endDate", required = false) String endDate) {
		if (!isAdmin(session)) {
			return "redirect:/login";
		}

		List<SalesStatistics> statistics = null;

		switch (type) {
			case "weekly":
				statistics = goodsService.selectWeeklySales(startDate, endDate);
				break;
			case "monthly":
				statistics = goodsService.selectMonthlySales(startDate, endDate);
				break;
			default:
				statistics = goodsService.selectDailySales(startDate, endDate);
				break;
		}

		// 计算总计
		float totalSales = 0;
		int totalOrders = 0;
		int totalQuantity = 0;

		if (statistics != null) {
			for (SalesStatistics stat : statistics) {
				totalSales += stat.getTotalSales() != null ? stat.getTotalSales() : 0;
				totalOrders += stat.getOrderCount() != null ? stat.getOrderCount() : 0;
				totalQuantity += stat.getTotalQuantity() != null ? stat.getTotalQuantity() : 0;
			}
		}

		model.addAttribute("statistics", statistics);
		model.addAttribute("type", type);
		model.addAttribute("startDate", startDate);
		model.addAttribute("endDate", endDate);
		model.addAttribute("totalSales", totalSales);
		model.addAttribute("totalOrders", totalOrders);
		model.addAttribute("totalQuantity", totalQuantity);

		return "admin/salesStatistics";
	}

	// ==================== 订单管理 ====================

	// 订单列表
	@RequestMapping(value = "/admin/orders")
	public String orderList(HttpSession session, Model model,
						@RequestParam(value = "status", required = false) String status,
						@RequestParam(value = "startDate", required = false) String startDate,
						@RequestParam(value = "endDate", required = false) String endDate) {
		if (!isAdmin(session)) {
			return "redirect:/login";
		}

		List<Order> orders = orderService.selectAllOrders(status, startDate, endDate);
		model.addAttribute("orders", orders);
		model.addAttribute("status", status);
		model.addAttribute("startDate", startDate);
		model.addAttribute("endDate", endDate);

		return "admin/orders";
	}

	// 订单详情
	@RequestMapping(value = "/admin/orderDetail")
	public String orderDetail(@RequestParam("orderid") Long orderid,
							HttpSession session, Model model) {
		if (!isAdmin(session)) {
			return "redirect:/login";
		}

		Order order = orderService.selectOrderById(orderid);
		if (order != null) {
			List<cn.leizhang.domain.OrderDetail> details = orderService.selectOrderDetailsByOrderId(orderid);
			order.setOrderDetails(details);
		}

		model.addAttribute("order", order);
		return "admin/orderDetail";
	}

	// 更新订单状态
	@RequestMapping(value = "/admin/updateOrderStatus")
	@ResponseBody
	public Map<String, Object> updateOrderStatus(@RequestParam("orderNo") String orderNo,
											 @RequestParam("status") String status,
											 HttpSession session) {
		Map<String, Object> result = new HashMap<String, Object>();

		if (!isAdmin(session)) {
			result.put("success", false);
			result.put("message", "无权限操作");
			return result;
		}

		boolean success = false;
		if ("paid".equals(status)) {
			success = orderService.payOrder(orderNo);
		} else if ("cancelled".equals(status)) {
			success = orderService.cancelOrder(orderNo);
		}

		result.put("success", success);
		result.put("message", success ? "状态更新成功" : "状态更新失败");
		return result;
	}
}
