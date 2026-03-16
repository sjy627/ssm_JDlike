package cn.leizhang.service;

import java.util.List;

import cn.leizhang.domain.CartItem;
import cn.leizhang.domain.Goods;



public interface GoodsService {
	public List<Goods> selectRandomGoods();
	public List<Goods> selectNewGoods();
	public List<Goods> selectPromotionGoods();
	public List<Goods> selectSpecialGoods();
	public Goods selectGoodsById(String id);
	public List<Goods> selectGoodsByPageNumber(int pageNumber);
	public int seletCountGoods();
	
	/**
	 * 检查商品库存是否充足
	 * @param goodsId 商品ID
	 * @param requestedQuantity 请求数量
	 * @return true-库存充足，false-库存不足
	 */
	public boolean checkStock(String goodsId, int requestedQuantity);
	
	/**
	 * 扣减商品库存
	 * @param goodsId 商品ID
	 * @param quantity 扣减数量
	 * @return true-扣减成功，false-扣减失败（库存不足）
	 */
	public boolean deductStock(String goodsId, int quantity);
	
	/**
	 * 恢复商品库存（用于订单取消等场景）
	 * @param goodsId 商品ID
	 * @param quantity 恢复数量
	 * @return true-恢复成功
	 */
	public boolean restoreStock(String goodsId, int quantity);
	
}
