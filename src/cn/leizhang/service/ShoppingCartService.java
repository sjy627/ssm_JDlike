package cn.leizhang.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.servlet.http.Cookie;

import cn.leizhang.domain.CartItem;
import cn.leizhang.domain.Goods;
import cn.leizhang.domain.ShoppingCart;

public interface ShoppingCartService {
	public String addShoppingCart(Cookie cookie,String id);
	public Cookie cookieSearch(Cookie[] cookie);
	public ArrayList<Goods> getGoods(Map<String, Integer> hsm);
	public String subShoppingCart(Cookie cookie, String id);
	public String subShoppingCartById(Cookie cookie, String id);
	public List<CartItem> generateCartItem(ShoppingCart shopcart);
	
	/**
	 * 带库存校验的添加购物车
	 * @param cookie 购物车cookie
	 * @param id 商品ID
	 * @return 操作结果，包含成功或失败信息
	 */
	public AddToCartResult addShoppingCartWithStockCheck(Cookie cookie, String id);
	
	/**
	 * 检查购物车中所有商品的库存是否充足
	 * @param shopcart 购物车对象
	 * @return 库存检查结果
	 */
	public StockCheckResult checkCartStock(ShoppingCart shopcart);
	
	/**
	 * 带库存校验的增加商品数量
	 * @param cookie 购物车cookie
	 * @param id 商品ID
	 * @return 操作结果
	 */
	public AddToCartResult addGoodsWithStockCheck(Cookie cookie, String id);
	
	/**
	 * 添加购物车结果类
	 */
	public static class AddToCartResult {
		private boolean success;
		private String message;
		private String cookieValue;
		
		public AddToCartResult(boolean success, String message, String cookieValue) {
			this.success = success;
			this.message = message;
			this.cookieValue = cookieValue;
		}
		
		public boolean isSuccess() { return success; }
		public String getMessage() { return message; }
		public String getCookieValue() { return cookieValue; }
	}
	
	/**
	 * 库存检查结果类
	 */
	public static class StockCheckResult {
		private boolean allInStock;
		private List<StockItem> insufficientItems;
		
		public StockCheckResult(boolean allInStock, List<StockItem> insufficientItems) {
			this.allInStock = allInStock;
			this.insufficientItems = insufficientItems;
		}
		
		public boolean isAllInStock() { return allInStock; }
		public List<StockItem> getInsufficientItems() { return insufficientItems; }
	}
	
	/**
	 * 库存项
	 */
	public static class StockItem {
		private String goodsId;
		private String goodsName;
		private int requestedQuantity;
		private int availableStock;
		
		public StockItem(String goodsId, String goodsName, int requestedQuantity, int availableStock) {
			this.goodsId = goodsId;
			this.goodsName = goodsName;
			this.requestedQuantity = requestedQuantity;
			this.availableStock = availableStock;
		}
		
		public String getGoodsId() { return goodsId; }
		public String getGoodsName() { return goodsName; }
		public int getRequestedQuantity() { return requestedQuantity; }
		public int getAvailableStock() { return availableStock; }
	}
	
}
