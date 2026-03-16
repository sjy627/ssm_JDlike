package cn.leizhang.domain;

public class Goods {
	private String goodsid;
	public String getGoodsid() {
		return goodsid;
	}
	public void setGoodsid(String goodsid) {
		this.goodsid = goodsid;
	}
	private String goodsname;
	private String breifintroduction;
	private String detailintroduction;
	private float goodsprice;
	private String photo;
	private String categroy;
	private int num;

	// 库存相关字段
	private Integer stock;
	private Integer stockWarningThreshold;

	public Integer getStock() {
		return stock;
	}
	public void setStock(Integer stock) {
		this.stock = stock;
	}
	public Integer getStockWarningThreshold() {
		return stockWarningThreshold;
	}
	public void setStockWarningThreshold(Integer stockWarningThreshold) {
		this.stockWarningThreshold = stockWarningThreshold;
	}

	// 判断是否库存不足
	public boolean isStockLow() {
		return stock != null && stockWarningThreshold != null && stock <= stockWarningThreshold;
	}

	public int getNum() {
		return num;
	}
	public void setNum(int num) {
		this.num = num;
	}

	public String getGoodsname() {
		return goodsname;
	}
	public void setGoodsname(String goodsname) {
		this.goodsname = goodsname;
	}
	public String getBreifintroduction() {
		return breifintroduction;
	}
	public void setBreifintroduction(String breifintroduction) {
		this.breifintroduction = breifintroduction;
	}
	public String getDetailintroduction() {
		return detailintroduction;
	}
	public void setDetailintroduction(String detailintroduction) {
		this.detailintroduction = detailintroduction;
	}
	public float getGoodsprice() {
		return goodsprice;
	}
	public void setGoodsprice(float goodsprice) {
		this.goodsprice = goodsprice;
	}
	public String getPhoto() {
		return photo;
	}
	public void setPhoto(String photo) {
		this.photo = photo;
	}
	public String getCategroy() {
		return categroy;
	}
	public void setCategroy(String categroy) {
		this.categroy = categroy;
	}

}
