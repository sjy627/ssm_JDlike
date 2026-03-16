package cn.leizhang.domain;

import java.util.Date;

public class SalesStatistics {
	private Date saleDate;
	private Integer orderCount;
	private Float totalSales;
	private Integer totalQuantity;

	// 用于周统计、月统计的额外字段
	private String periodLabel;
	private Integer weekNumber;
	private Integer year;
	private Integer month;

	public Date getSaleDate() {
		return saleDate;
	}
	public void setSaleDate(Date saleDate) {
		this.saleDate = saleDate;
	}
	public Integer getOrderCount() {
		return orderCount;
	}
	public void setOrderCount(Integer orderCount) {
		this.orderCount = orderCount;
	}
	public Float getTotalSales() {
		return totalSales;
	}
	public void setTotalSales(Float totalSales) {
		this.totalSales = totalSales;
	}
	public Integer getTotalQuantity() {
		return totalQuantity;
	}
	public void setTotalQuantity(Integer totalQuantity) {
		this.totalQuantity = totalQuantity;
	}
	public String getPeriodLabel() {
		return periodLabel;
	}
	public void setPeriodLabel(String periodLabel) {
		this.periodLabel = periodLabel;
	}
	public Integer getWeekNumber() {
		return weekNumber;
	}
	public void setWeekNumber(Integer weekNumber) {
		this.weekNumber = weekNumber;
	}
	public Integer getYear() {
		return year;
	}
	public void setYear(Integer year) {
		this.year = year;
	}
	public Integer getMonth() {
		return month;
	}
	public void setMonth(Integer month) {
		this.month = month;
	}
}
