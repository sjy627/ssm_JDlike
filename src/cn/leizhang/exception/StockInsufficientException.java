package cn.leizhang.exception;

public class StockInsufficientException extends RuntimeException {
	
	private String goodsId;
	private String goodsName;
	private int requestedQuantity;
	private int availableStock;
	
	public StockInsufficientException(String message) {
		super(message);
	}
	
	public StockInsufficientException(String goodsId, String goodsName, int requestedQuantity, int availableStock) {
		super(String.format("商品[%s]库存不足，请求数量：%d，可用库存：%d", goodsName, requestedQuantity, availableStock));
		this.goodsId = goodsId;
		this.goodsName = goodsName;
		this.requestedQuantity = requestedQuantity;
		this.availableStock = availableStock;
	}

	public String getGoodsId() {
		return goodsId;
	}

	public String getGoodsName() {
		return goodsName;
	}

	public int getRequestedQuantity() {
		return requestedQuantity;
	}

	public int getAvailableStock() {
		return availableStock;
	}
}
