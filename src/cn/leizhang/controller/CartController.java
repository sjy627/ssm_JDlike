package cn.leizhang.controller;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import net.sf.json.JSONObject;

import org.apache.commons.codec.binary.Base64;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import cn.leizhang.domain.CartItem;
import cn.leizhang.domain.ShoppingCart;
import cn.leizhang.service.ShoppingCartService;
import cn.leizhang.service.ShoppingCartService.AddToCartResult;

@Controller
public class CartController {
	@Autowired
	private ShoppingCartService shoppingCartService;

	/**
	 * 添加商品到购物车（带库存校验）
	 */
	@RequestMapping(value = "addtoCart.action")
	public String addCart(String id, HttpServletResponse response,
			HttpServletRequest request, HttpSession session) {
		Cookie[] cookies = request.getCookies();
		Cookie cookie = shoppingCartService.cookieSearch(cookies);
		
		AddToCartResult result;
		byte[] by = null;
		
		if (cookie != null) {
			result = shoppingCartService.addShoppingCartWithStockCheck(cookie, id);
			if (result.isSuccess()) {
				cookie.setValue(Base64.encodeBase64String(result.getCookieValue().getBytes()));
				cookie.setMaxAge(60 * 60 * 24 * 6);
				response.addCookie(cookie);
				by = Base64.decodeBase64(cookie.getValue().getBytes());
			} else {
				// 库存不足，设置错误消息
				session.setAttribute("stockError", result.getMessage());
				return "redirect:/cart";
			}
		} else {
			Cookie newcookie = new Cookie("shoppingcart", "initial");
			result = shoppingCartService.addShoppingCartWithStockCheck(newcookie, id);
			if (result.isSuccess()) {
				newcookie.setValue(Base64.encodeBase64String(result.getCookieValue().getBytes()));
				newcookie.setMaxAge(60 * 60 * 24 * 6);
				response.addCookie(newcookie);
				by = Base64.decodeBase64(newcookie.getValue().getBytes());
			} else {
				session.setAttribute("stockError", result.getMessage());
				return "redirect:/cart";
			}
		}
		
		JSONObject scc = JSONObject.fromObject(new String(by));
		ShoppingCart shopcart = (ShoppingCart) JSONObject.toBean(scc, ShoppingCart.class);
		session.setAttribute("shoppingcart2", shopcart);
		List<CartItem> cartItem = shoppingCartService.generateCartItem(shopcart);
		session.setAttribute("cartItem", cartItem);
		return "cart";
	}
	
	/**
	 * AJAX添加商品到购物车（带库存校验）
	 */
	@RequestMapping(value = "addtoCartAjax.action")
	@ResponseBody
	public void addCartAjax(String id, HttpServletResponse response,
			HttpServletRequest request, HttpSession session) throws IOException {
		response.setContentType("application/json;charset=UTF-8");
		PrintWriter out = response.getWriter();
		
		Cookie[] cookies = request.getCookies();
		Cookie cookie = shoppingCartService.cookieSearch(cookies);
		
		AddToCartResult result;
		byte[] by = null;
		
		if (cookie != null) {
			result = shoppingCartService.addShoppingCartWithStockCheck(cookie, id);
			if (result.isSuccess()) {
				cookie.setValue(Base64.encodeBase64String(result.getCookieValue().getBytes()));
				cookie.setMaxAge(60 * 60 * 24 * 6);
				response.addCookie(cookie);
				by = Base64.decodeBase64(cookie.getValue().getBytes());
			}
		} else {
			Cookie newcookie = new Cookie("shoppingcart", "initial");
			result = shoppingCartService.addShoppingCartWithStockCheck(newcookie, id);
			if (result.isSuccess()) {
				newcookie.setValue(Base64.encodeBase64String(result.getCookieValue().getBytes()));
				newcookie.setMaxAge(60 * 60 * 24 * 6);
				response.addCookie(newcookie);
				by = Base64.decodeBase64(newcookie.getValue().getBytes());
			}
		}
		
		JSONObject json = new JSONObject();
		json.put("success", result.isSuccess());
		json.put("message", result.getMessage());
		
		if (result.isSuccess() && by != null) {
			JSONObject scc = JSONObject.fromObject(new String(by));
			ShoppingCart shopcart = (ShoppingCart) JSONObject.toBean(scc, ShoppingCart.class);
			session.setAttribute("shoppingcart2", shopcart);
			List<CartItem> cartItem = shoppingCartService.generateCartItem(shopcart);
			session.setAttribute("cartItem", cartItem);
			json.put("cartCount", shopcart.getTotal_Goods());
		}
		
		out.print(json.toString());
		out.flush();
		out.close();
	}

	// 跳转购物车
	@RequestMapping(value = "/cart")
	public String cart(HttpSession session) {
		if(session.getAttribute("shoppingcart2")!=null)
		{
		ShoppingCart shopcart=(ShoppingCart) session.getAttribute("shoppingcart2");
		
		List<CartItem> cartItem = shoppingCartService.generateCartItem(shopcart);
		session.setAttribute("cartItem", cartItem);
		}
		return "cart";
	}
	/**
	 * 增加商品数量（带库存校验）
	 */
	@RequestMapping(value="/addGoods")
	public void addGoods(HttpServletRequest request, HttpServletResponse response, HttpSession session, String id) throws IOException
	{	
		response.setContentType("application/json;charset=UTF-8");
		PrintWriter out = response.getWriter();
		
		Cookie[] cookies = request.getCookies();
		Cookie cookie = shoppingCartService.cookieSearch(cookies);
		
		AddToCartResult result = shoppingCartService.addGoodsWithStockCheck(cookie, id);
		
		if (result.isSuccess()) {
			cookie.setValue(Base64.encodeBase64String(result.getCookieValue().getBytes()));
			cookie.setMaxAge(60 * 60 * 24 * 6);
			response.addCookie(cookie);
			byte[] by = Base64.decodeBase64(cookie.getValue().getBytes());
			JSONObject scc = JSONObject.fromObject(new String(by));
			ShoppingCart shopcart = (ShoppingCart) JSONObject.toBean(scc, ShoppingCart.class);
			session.setAttribute("shoppingcart2", shopcart);
			List<CartItem> cartItem = shoppingCartService.generateCartItem(shopcart);
			session.setAttribute("cartItem", cartItem);
		}
		
		JSONObject json = new JSONObject();
		json.put("success", result.isSuccess());
		json.put("message", result.getMessage());
		out.print(json.toString());
		out.flush();
		out.close();
	}
	@RequestMapping(value="/subGoods")
	public void subGoods(HttpServletRequest request,HttpServletResponse response,HttpSession session,String id) throws IOException
	{	
		Cookie[] cookies = request.getCookies();
		Cookie cookie = shoppingCartService.cookieSearch(cookies);
		String cookievalue = Base64.encodeBase64String(shoppingCartService
				.subShoppingCart(cookie, id).getBytes());
		cookie.setValue(cookievalue);
		cookie.setMaxAge(60 * 60 * 24 * 6);// 设置cookie过期时间为6天
		response.addCookie(cookie);
		byte [] by =Base64.decodeBase64(cookie.getValue().getBytes());
		JSONObject scc = JSONObject.fromObject(new String(by));
		ShoppingCart shopcart = (ShoppingCart) JSONObject.toBean(scc,
				ShoppingCart.class);
		session.setAttribute("shoppingcart2", shopcart);
		List<CartItem> cartItem = shoppingCartService.generateCartItem(shopcart);
	
		session.setAttribute("cartItem", cartItem);
		
		//return null;
	}
	@RequestMapping(value="/removeGoods")
	public String removeGoods(HttpServletRequest request,HttpServletResponse response,HttpSession session,String id)
	{
		Cookie[] cookies = request.getCookies();
		Cookie cookie = shoppingCartService.cookieSearch(cookies);
		String cookievalue = Base64.encodeBase64String(shoppingCartService
				.subShoppingCartById(cookie, id).getBytes());
		cookie.setValue(cookievalue);
		cookie.setMaxAge(60 * 60 * 24 * 6);// 设置cookie过期时间为6天
		response.addCookie(cookie);
		byte [] by =Base64.decodeBase64(cookie.getValue().getBytes());
		JSONObject scc = JSONObject.fromObject(new String(by));
		ShoppingCart shopcart = (ShoppingCart) JSONObject.toBean(scc,
				ShoppingCart.class);
		session.setAttribute("shoppingcart2", shopcart);
		List<CartItem> cartItem = shoppingCartService.generateCartItem(shopcart);
	
		session.setAttribute("cartItem", cartItem);
		return "cart";
	}
	
}
