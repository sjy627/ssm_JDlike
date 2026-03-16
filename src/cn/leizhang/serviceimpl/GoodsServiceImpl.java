package cn.leizhang.serviceimpl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import cn.leizhang.dao.GoodsMapper;
import cn.leizhang.domain.CartItem;
import cn.leizhang.domain.Goods;
import cn.leizhang.domain.SalesStatistics;
import cn.leizhang.domain.StockLog;

import cn.leizhang.service.GoodsService;

public class GoodsServiceImpl implements GoodsService{

	@Autowired
	private GoodsMapper goodsMapper;
	public List<Goods> selectRandomGoods() {
		int num=goodsMapper.selectCountGoods();
		Random rd=new Random();
		ArrayList<Goods> arr=new ArrayList<Goods>();
		Set<Integer> set=new HashSet<Integer>();
		while(set.size()<2)
		{
			int id=rd.nextInt(num)+1;
			set.add(id);
			//System.out.println(id);
		}
		for(int i:set)
		{
			Goods good=goodsMapper.selectGoodsByID(String.valueOf(i));
			arr.add(good);
		}


		return arr;
	}
	@Override
	public List<Goods> selectNewGoods() {
		List<Goods> goods=goodsMapper.selectNewGoods();

		return goods;
	}
	@Override
	public List<Goods> selectPromotionGoods() {

		return goodsMapper.selectPromotionGoods();
	}
	@Override
	public List<Goods> selectSpecialGoods() {

		return goodsMapper.selectSpecialGoods();
	}
	@Override
	public Goods selectGoodsById(String id) {

		return goodsMapper.selectGoodsByID(id);
	}
	@Override
	public List<Goods> selectGoodsByPageNumber(int pageNumber) {

		return goodsMapper.selectGoodsByPageNumber(pageNumber);
	}
	@Override
	public int seletCountGoods() {

		return goodsMapper.selectCountGoods();
	}

	@Override
	public List<Goods> selectAllGoods() {
		return goodsMapper.selectAllGoods();
	}

	@Override
	@Transactional
	public boolean updateGoodsStock(String goodsid, Integer newStock, String operator) {
		// 先查询当前库存
		Goods goods = goodsMapper.selectGoodsByID(goodsid);
		if (goods == null) {
			return false;
		}

		Integer beforeStock = goods.getStock();
		if (beforeStock == null) {
			beforeStock = 0;
		}

		// 更新库存
		goods.setStock(newStock);
		int result = goodsMapper.updateGoodsStock(goods);

		// 记录库存变动日志
		if (result > 0) {
			StockLog log = new StockLog();
			log.setGoodsid(Long.valueOf(goodsid));
			log.setChangeType("adjust");
			log.setChangeQuantity(newStock - beforeStock);
			log.setBeforeStock(beforeStock);
			log.setAfterStock(newStock);
			log.setOperator(operator);
			log.setRemark("管理员调整库存");
			goodsMapper.insertStockLog(log);
		}

		return result > 0;
	}

	@Override
	public boolean updateGoodsStockWarning(String goodsid, Integer threshold) {
		Goods goods = new Goods();
		goods.setGoodsid(goodsid);
		goods.setStockWarningThreshold(threshold);
		return goodsMapper.updateGoodsStockWarning(goods) > 0;
	}

	@Override
	public List<Goods> selectLowStockGoods() {
		return goodsMapper.selectLowStockGoods();
	}

	@Override
	@Transactional
	public boolean reduceStock(String goodsid, Integer quantity, String orderNo) {
		// 先查询当前库存
		Goods goods = goodsMapper.selectGoodsByID(goodsid);
		if (goods == null || goods.getStock() == null) {
			return false;
		}

		Integer beforeStock = goods.getStock();

		// 扣减库存
		Map<String, Object> params = new HashMap<String, Object>();
		params.put("goodsid", goodsid);
		params.put("quantity", quantity);
		int result = goodsMapper.reduceStock(params);

		if (result > 0) {
			// 记录库存变动日志
			StockLog log = new StockLog();
			log.setGoodsid(Long.valueOf(goodsid));
			log.setChangeType("reduce");
			log.setChangeQuantity(quantity);
			log.setBeforeStock(beforeStock);
			log.setAfterStock(beforeStock - quantity);
			log.setOrderNo(orderNo);
			log.setRemark("订单扣减库存");
			goodsMapper.insertStockLog(log);
		}

		return result > 0;
	}

	@Override
	public List<StockLog> selectStockLogByGoodsId(Long goodsid) {
		return goodsMapper.selectStockLogByGoodsId(goodsid);
	}

	@Override
	public List<SalesStatistics> selectDailySales(String startDate, String endDate) {
		Map<String, Object> params = new HashMap<String, Object>();
		params.put("startDate", startDate);
		params.put("endDate", endDate);
		return goodsMapper.selectDailySales(params);
	}

	@Override
	public List<SalesStatistics> selectWeeklySales(String startDate, String endDate) {
		Map<String, Object> params = new HashMap<String, Object>();
		params.put("startDate", startDate);
		params.put("endDate", endDate);
		return goodsMapper.selectWeeklySales(params);
	}

	@Override
	public List<SalesStatistics> selectMonthlySales(String startDate, String endDate) {
		Map<String, Object> params = new HashMap<String, Object>();
		params.put("startDate", startDate);
		params.put("endDate", endDate);
		return goodsMapper.selectMonthlySales(params);
	}


}
