package cn.leizhang.service;

import java.util.List;
import java.util.Map;

import cn.leizhang.domain.CartItem;
import cn.leizhang.domain.Goods;
import cn.leizhang.domain.SalesStatistics;
import cn.leizhang.domain.StockLog;



public interface GoodsService {
	public List<Goods> selectRandomGoods();
	public List<Goods> selectNewGoods();
	public List<Goods> selectPromotionGoods();
	public List<Goods> selectSpecialGoods();
	public Goods selectGoodsById(String id);
	public List<Goods> selectGoodsByPageNumber(int pageNumber);
	public int seletCountGoods();

	// 库存管理相关
	public List<Goods> selectAllGoods();
	public boolean updateGoodsStock(String goodsid, Integer newStock, String operator);
	public boolean updateGoodsStockWarning(String goodsid, Integer threshold);
	public List<Goods> selectLowStockGoods();

	// 扣减库存（下单时使用）
	public boolean reduceStock(String goodsid, Integer quantity, String orderNo);

	// 库存日志
	public List<StockLog> selectStockLogByGoodsId(Long goodsid);

	// 销售统计
	public List<SalesStatistics> selectDailySales(String startDate, String endDate);
	public List<SalesStatistics> selectWeeklySales(String startDate, String endDate);
	public List<SalesStatistics> selectMonthlySales(String startDate, String endDate);
}
