package cn.leizhang.domain;

public class OrderDetail {
	private Long detailid;
	private Long orderid;
	private Long goodsid;
	private String goodsname;
	private Float goodsprice;
	private Integer quantity;
	private Float subtotal;

	// 非数据库字段
	private Goods goods;

	public Long getDetailid() {
		return detailid;
	}
	public void setDetailid(Long detailid) {
		this.detailid = detailid;
	}
	public Long getOrderid() {
		return orderid;
	}
	public void setOrderid(Long orderid) {
		this.orderid = orderid;
	}
	public Long getGoodsid() {
		return goodsid;
	}
	public void setGoodsid(Long goodsid) {
		this.goodsid = goodsid;
	}
	public String getGoodsname() {
		return goodsname;
	}
	public void setGoodsname(String goodsname) {
		this.goodsname = goodsname;
	}
	public Float getGoodsprice() {
		return goodsprice;
	}
	public void setGoodsprice(Float goodsprice) {
		this.goodsprice = goodsprice;
	}
	public Integer getQuantity() {
		return quantity;
	}
	public void setQuantity(Integer quantity) {
		this.quantity = quantity;
	}
	public Float getSubtotal() {
		return subtotal;
	}
	public void setSubtotal(Float subtotal) {
		this.subtotal = subtotal;
	}
	public Goods getGoods() {
		return goods;
	}
	public void setGoods(Goods goods) {
		this.goods = goods;
	}
}
