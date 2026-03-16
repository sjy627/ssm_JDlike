package cn.leizhang.dao;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import cn.leizhang.domain.CartItem;
import cn.leizhang.domain.Goods;


public interface GoodsMapper {

	Goods selectGoodsByID(String id);
	int selectCountGoods();
	List<Goods> selectNewGoods();
	List<Goods> selectPromotionGoods();
	List<Goods> selectSpecialGoods();
	List<Goods> selectGoodsByPageNumber(int pageNumber);
	
	/**
	 * 查询商品库存
	 * @param goodsId 商品ID
	 * @return 库存数量
	 */
	int selectStockByGoodsId(String goodsId);
	
	/**
	 * 扣减商品库存（使用乐观锁防止超卖）
	 * @param goodsId 商品ID
	 * @param quantity 扣减数量
	 * @return 影响行数，大于0表示扣减成功
	 */
	int deductStock(@Param("goodsId") String goodsId, @Param("quantity") int quantity);
	
	/**
	 * 恢复商品库存
	 * @param goodsId 商品ID
	 * @param quantity 恢复数量
	 * @return 影响行数
	 */
	int restoreStock(@Param("goodsId") String goodsId, @Param("quantity") int quantity);
	
}
