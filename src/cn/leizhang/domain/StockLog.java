package cn.leizhang.domain;

import java.util.Date;

public class StockLog {
	private Long logid;
	private Long goodsid;
	private String changeType;
	private Integer changeQuantity;
	private Integer beforeStock;
	private Integer afterStock;
	private String orderNo;
	private String operator;
	private String remark;
	private Date createTime;

	// 非数据库字段
	private String goodsname;

	public Long getLogid() {
		return logid;
	}
	public void setLogid(Long logid) {
		this.logid = logid;
	}
	public Long getGoodsid() {
		return goodsid;
	}
	public void setGoodsid(Long goodsid) {
		this.goodsid = goodsid;
	}
	public String getChangeType() {
		return changeType;
	}
	public void setChangeType(String changeType) {
		this.changeType = changeType;
	}
	public Integer getChangeQuantity() {
		return changeQuantity;
	}
	public void setChangeQuantity(Integer changeQuantity) {
		this.changeQuantity = changeQuantity;
	}
	public Integer getBeforeStock() {
		return beforeStock;
	}
	public void setBeforeStock(Integer beforeStock) {
		this.beforeStock = beforeStock;
	}
	public Integer getAfterStock() {
		return afterStock;
	}
	public void setAfterStock(Integer afterStock) {
		this.afterStock = afterStock;
	}
	public String getOrderNo() {
		return orderNo;
	}
	public void setOrderNo(String orderNo) {
		this.orderNo = orderNo;
	}
	public String getOperator() {
		return operator;
	}
	public void setOperator(String operator) {
		this.operator = operator;
	}
	public String getRemark() {
		return remark;
	}
	public void setRemark(String remark) {
		this.remark = remark;
	}
	public Date getCreateTime() {
		return createTime;
	}
	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}
	public String getGoodsname() {
		return goodsname;
	}
	public void setGoodsname(String goodsname) {
		this.goodsname = goodsname;
	}
}
