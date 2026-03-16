package cn.leizhang.serviceimpl;


import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import javax.servlet.http.Cookie;

import net.sf.json.JSONObject;


import org.apache.commons.codec.binary.Base64;
import org.springframework.beans.factory.annotation.Autowired;

import cn.leizhang.domain.CartItem;
import cn.leizhang.domain.Goods;
import cn.leizhang.domain.ShoppingCart;
import cn.leizhang.service.GoodsService;
import cn.leizhang.service.ShoppingCartService;



public class ShoppingCartServiceImpl implements ShoppingCartService {

	@Autowired
	private GoodsService goodsService;
	
	//加入购物车
	public String addShoppingCart(Cookie cookie, String id) {

		Goods goods = goodsService.selectGoodsById(id);
		// 将cookie字符串值转成对象
		if (!cookie.getValue().equals("initial")) {
			  byte[] by = Base64.decodeBase64(cookie.getValue().getBytes());

				JSONObject scc = JSONObject.fromObject(new String(by));
					ShoppingCart shopcart = (ShoppingCart) JSONObject.toBean(scc,
							ShoppingCart.class);
			// 读取
			HashMap<String, Integer> hsm = shopcart.getGoodsList();
		
			boolean bl = hsm.containsKey(id);
			if (bl) {
				hsm.put(id, hsm.get(id) + 1);
				shopcart.setGoodsList(hsm);

			} else {
				hsm.put(id, 1);
				shopcart.setGoodsList(hsm);
			}
			// 将对象转成json字符串
			shopcart.setTotal_Goods(shopcart.getTotal_Goods() + 1);
			shopcart.setTotal_Money(shopcart.getTotal_Money()+ goods.getGoodsprice());
			String str = JSONObject.fromObject(shopcart).toString();
			return str;
		} else {
			ShoppingCart shopcart = new ShoppingCart();
			HashMap<String, Integer> hsm = new HashMap<String, Integer>();
			hsm.put(id, 1);
			shopcart.setGoodsList(hsm);
			shopcart.setTotal_Goods(1);
			shopcart.setTotal_Money(goods.getGoodsprice());
			// 将对象转成json字符串
			// shopcart.setTotal_Goods(shopcart.getTotal_Goods()+1);
			// shopcart.setTotal_Money(shopcart.getTotal_Money()+goods.getGoodsprice());
			String str = JSONObject.fromObject(shopcart).toString();
			return str;

		}
	}
	
	//带库存校验的加入购物车
	@Override
	public AddToCartResult addShoppingCartWithStockCheck(Cookie cookie, String id) {
		Goods goods = goodsService.selectGoodsById(id);
		if (goods == null) {
			return new AddToCartResult(false, "商品不存在", null);
		}
		
		int currentQuantity = 0;
		ShoppingCart shopcart = null;
		
		// 将cookie字符串值转成对象
		if (!cookie.getValue().equals("initial")) {
			byte[] by = Base64.decodeBase64(cookie.getValue().getBytes());
			JSONObject scc = JSONObject.fromObject(new String(by));
			shopcart = (ShoppingCart) JSONObject.toBean(scc, ShoppingCart.class);
			HashMap<String, Integer> hsm = shopcart.getGoodsList();
			
			// 获取当前购物车中该商品的数量
			if (hsm.containsKey(id)) {
				currentQuantity = hsm.get(id);
			}
		} else {
			shopcart = new ShoppingCart();
			shopcart.setGoodsList(new HashMap<String, Integer>());
			shopcart.setTotal_Goods(0);
			shopcart.setTotal_Money(0);
		}
		
		// 检查库存是否充足（购物车中数量 + 1 <= 库存）
		if (!goodsService.checkStock(id, currentQuantity + 1)) {
			return new AddToCartResult(false, 
				String.format("商品[%s]库存不足，当前购物车数量：%d，可用库存：%d", 
					goods.getGoodsname(), currentQuantity, goods.getNum()), 
				null);
		}
		
		// 执行添加购物车操作
		HashMap<String, Integer> hsm = shopcart.getGoodsList();
		boolean bl = hsm.containsKey(id);
		if (bl) {
			hsm.put(id, hsm.get(id) + 1);
		} else {
			hsm.put(id, 1);
		}
		shopcart.setGoodsList(hsm);
		shopcart.setTotal_Goods(shopcart.getTotal_Goods() + 1);
		shopcart.setTotal_Money(shopcart.getTotal_Money() + goods.getGoodsprice());
		
		String str = JSONObject.fromObject(shopcart).toString();
		return new AddToCartResult(true, "添加成功", str);
	}
	
	//检查购物车库存
	@Override
	public StockCheckResult checkCartStock(ShoppingCart shopcart) {
		List<StockItem> insufficientItems = new ArrayList<StockItem>();
		
		if (shopcart == null || shopcart.getGoodsList() == null || shopcart.getGoodsList().isEmpty()) {
			return new StockCheckResult(true, insufficientItems);
		}
		
		HashMap<String, Integer> hsm = shopcart.getGoodsList();
		for (Map.Entry<String, Integer> entry : hsm.entrySet()) {
			String goodsId = entry.getKey();
			int requestedQuantity = entry.getValue();
			
			Goods goods = goodsService.selectGoodsById(goodsId);
			if (goods == null) {
				insufficientItems.add(new StockItem(goodsId, "未知商品", requestedQuantity, 0));
				continue;
			}
			
			int availableStock = goods.getNum();
			if (availableStock < requestedQuantity) {
				insufficientItems.add(new StockItem(goodsId, goods.getGoodsname(), requestedQuantity, availableStock));
			}
		}
		
		return new StockCheckResult(insufficientItems.isEmpty(), insufficientItems);
	}
	
	//带库存校验的增加商品数量
	@Override
	public AddToCartResult addGoodsWithStockCheck(Cookie cookie, String id) {
		Goods goods = goodsService.selectGoodsById(id);
		if (goods == null) {
			return new AddToCartResult(false, "商品不存在", null);
		}
		
		byte[] by = Base64.decodeBase64(cookie.getValue().getBytes());
		JSONObject scc = JSONObject.fromObject(new String(by));
		ShoppingCart shopcart = (ShoppingCart) JSONObject.toBean(scc, ShoppingCart.class);
		
		HashMap<String, Integer> hsm = shopcart.getGoodsList();
		int currentQuantity = hsm.containsKey(id) ? hsm.get(id) : 0;
		
		// 检查库存
		if (!goodsService.checkStock(id, currentQuantity + 1)) {
			return new AddToCartResult(false, 
				String.format("商品[%s]库存不足，当前数量：%d，可用库存：%d", 
					goods.getGoodsname(), currentQuantity, goods.getNum()), 
				null);
		}
		
		// 执行增加操作
		if (hsm.containsKey(id)) {
			hsm.put(id, hsm.get(id) + 1);
		} else {
			hsm.put(id, 1);
		}
		shopcart.setGoodsList(hsm);
		shopcart.setTotal_Goods(shopcart.getTotal_Goods() + 1);
		shopcart.setTotal_Money(shopcart.getTotal_Money() + goods.getGoodsprice());
		
		String str = JSONObject.fromObject(shopcart).toString();
		return new AddToCartResult(true, "添加成功", str);
	}

	// 判断购物车是否存在？也就是购物车的cookie是否存在
	public Cookie cookieSearch(Cookie[] cookie) {
		if (cookie != null) {
			for (Cookie i : cookie) {
				if (i.getName().equals("shoppingcart")) {
					return i;

				}
			}
		}

		return null;
	}
	//得到商品
	public ArrayList<Goods> getGoods(Map<String, Integer> hsm){

		ArrayList<Goods> al = new ArrayList<Goods>();
		Iterator it = hsm.entrySet().iterator();
		while (it.hasNext()) {
			Map.Entry<String, Integer> entry = (Map.Entry<String, Integer>) it.next();
			String key = entry.getKey();
			// GoodsService gs=new GoodsService();
			Goods goods = goodsService.selectGoodsById(key);
			al.add(goods);
		}
		return al;

	}
	//商品减一
	public String subShoppingCart(Cookie cookie, String id)  {

		// GoodsService gs=new GoodsService();
		Goods goods = goodsService.selectGoodsById(id);
		// 将cookie字符串值转成对象

		  byte[] by = Base64.decodeBase64(cookie.getValue().getBytes());

			JSONObject scc = JSONObject.fromObject(new String(by));
				ShoppingCart shopcart = (ShoppingCart) JSONObject.toBean(scc,
						ShoppingCart.class);
		// 读取
		HashMap<String, Integer> hsm = shopcart.getGoodsList();
		if (hsm.get(id) > 1)
			hsm.put(id, hsm.get(id) - 1);
		else
			hsm.remove(id);
		shopcart.setGoodsList(hsm);

		// 将对象转成json字符串
		shopcart.setTotal_Goods(shopcart.getTotal_Goods() - 1);
		shopcart.setTotal_Money(shopcart.getTotal_Money()
				- goods.getGoodsprice());
		String str = JSONObject.fromObject(shopcart).toString();
		return str;
	}
	//删除某个商品
	public String subShoppingCartById(Cookie cookie, String id)
			 {
		// GoodsService gs=new GoodsService();
		Goods goods = goodsService.selectGoodsById(id);
		// 将cookie字符串值转成对象

		  byte[] by = Base64.decodeBase64(cookie.getValue().getBytes());

			JSONObject scc = JSONObject.fromObject(new String(by));
				ShoppingCart shopcart = (ShoppingCart) JSONObject.toBean(scc,
						ShoppingCart.class);
		// 读取
		HashMap<String, Integer> hsm = shopcart.getGoodsList();
		int num = hsm.get(id);
		float money = hsm.get(id) * goods.getGoodsprice();
		hsm.remove(id);
		shopcart.setGoodsList(hsm);

		// 将对象转成json字符串
		shopcart.setTotal_Goods(shopcart.getTotal_Goods() - num);
		shopcart.setTotal_Money(shopcart.getTotal_Money() - money);
		String str = JSONObject.fromObject(shopcart).toString();
		return str;

	}
	//根据购物车基本信息构造购物车列表
	public List<CartItem> generateCartItem(ShoppingCart shopcart)
	{
		 List<CartItem> list=new ArrayList<CartItem>();
		 HashMap<String,Integer> hsm=shopcart.getGoodsList();
		 CartItem ci=null;
		 Goods goods=null;
		 for(String str: hsm.keySet())
		 {
			
			 	goods=goodsService.selectGoodsById(str);
			 	 ci=new CartItem();
			 	ci.setGoodsname(goods.getGoodsname());
			 	ci.setGoodsprice(goods.getGoodsprice());
			 	ci.setPhoto(goods.getPhoto());
			 	ci.setGoodsid(goods.getGoodsid());
			 	ci.setSubtotal_num(hsm.get(str));
			 	ci.setSubtotal_money(hsm.get(str)*goods.getGoodsprice());
			 	
			 	list.add(ci);
			 	
		 }
		 
		return list;
	}
}
