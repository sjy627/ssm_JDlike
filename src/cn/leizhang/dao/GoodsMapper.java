package cn.leizhang.dao;

import java.util.List;
import java.util.Map;

import cn.leizhang.domain.Goods;
import cn.leizhang.domain.SalesStatistics;
import cn.leizhang.domain.StockLog;


public interface GoodsMapper {

	Goods selectGoodsByID(String id);
	int selectCountGoods();
	List<Goods> selectNewGoods();
	List<Goods> selectPromotionGoods();
	List<Goods> selectSpecialGoods();
	List<Goods> selectGoodsByPageNumber(int pageNumber);

	// 库存管理相关方法
	List<Goods> selectAllGoods();
	int updateGoodsStock(Goods goods);
	int updateGoodsStockWarning(Goods goods);
	List<Goods> selectLowStockGoods();

	// 扣减库存
	int reduceStock(Map<String, Object> params);

	// 库存日志
	int insertStockLog(StockLog stockLog);
	List<StockLog> selectStockLogByGoodsId(Long goodsid);

	// 销售统计
	List<SalesStatistics> selectDailySales(Map<String, Object> params);
	List<SalesStatistics> selectWeeklySales(Map<String, Object> params);
	List<SalesStatistics> selectMonthlySales(Map<String, Object> params);

}
