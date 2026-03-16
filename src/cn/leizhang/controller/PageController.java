package cn.leizhang.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class PageController {

	@RequestMapping(value="/myaccount")
	public String myaccount()
	{
		return "myaccount";
	}
	@RequestMapping(value="/update")
	public String updateAccount()
	{

		return "update";
	}
	@RequestMapping(value="/about")
	public String about()
	{

		return "about";
	}
	//跳转注册界面的方法
	@RequestMapping(value="/register")
	public String register()
	{

		return "register";
	}
	//跳转协议
		@RequestMapping(value="/protocal")
		public String protocal()
		{

			return "protocal";
		}


		//留言页面
		@RequestMapping(value="/contact")
		public String contact()
		{

			return "contact";
		}

		// 管理员库存管理页面
		@RequestMapping(value="/admin/stock")
		public String adminStock()
		{
			return "admin/stock";
		}

		// 管理员库存预警页面
		@RequestMapping(value="/admin/stockWarning")
		public String adminStockWarning()
		{
			return "admin/stockWarning";
		}

		// 管理员库存日志页面
		@RequestMapping(value="/admin/stockLog")
		public String adminStockLog()
		{
			return "admin/stockLog";
		}

		// 管理员销售统计页面
		@RequestMapping(value="/admin/salesStatistics")
		public String adminSalesStatistics()
		{
			return "admin/salesStatistics";
		}

		// 管理员订单管理页面
		@RequestMapping(value="/admin/orders")
		public String adminOrders()
		{
			return "admin/orders";
		}

		// 管理员订单详情页面
		@RequestMapping(value="/admin/orderDetail")
		public String adminOrderDetail()
		{
			return "admin/orderDetail";
		}

		// 确认订单页面
		@RequestMapping(value="/confirmOrder")
		public String confirmOrder()
		{
			return "confirmOrder";
		}

		// 订单成功页面
		@RequestMapping(value="/orderSuccess")
		public String orderSuccess()
		{
			return "orderSuccess";
		}

		// 我的订单页面
		@RequestMapping(value="/myOrders")
		public String myOrders()
		{
			return "myOrders";
		}

		// 订单详情页面
		@RequestMapping(value="/orderDetail")
		public String orderDetail()
		{
			return "orderDetail";
		}



}
