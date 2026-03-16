<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<!DOCTYPE html PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN" "http://www.w3.org/TR/html4/loose.dtd">
<html>
<head>
<meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
<title>销售统计 - 管理员</title>
<link rel="stylesheet" href="../css/header.css">
<link rel="stylesheet" href="../css/content.css">
<link rel="stylesheet" href="../css/footer.css">
<style>
.admin-container {
	width: 900px;
	margin: 20px auto;
	padding: 20px;
	background: #fff;
	border: 1px solid #ddd;
}
.admin-title {
	font-size: 20px;
	font-weight: bold;
	margin-bottom: 20px;
	padding-bottom: 10px;
	border-bottom: 2px solid #990000;
	color: #990000;
}
.admin-menu {
	margin-bottom: 20px;
}
.admin-menu a {
	display: inline-block;
	padding: 8px 15px;
	margin-right: 10px;
	background: #f0f0f0;
	color: #333;
	text-decoration: none;
	border-radius: 3px;
}
.admin-menu a:hover, .admin-menu a.active {
	background: #990000;
	color: #fff;
}
.filter-form {
	background: #f5f5f5;
	padding: 15px;
	margin-bottom: 20px;
	border-radius: 3px;
}
.filter-form label {
	margin-right: 10px;
}
.filter-form input[type="date"] {
	padding: 5px;
	border: 1px solid #ccc;
	border-radius: 3px;
}
.filter-form button {
	padding: 5px 20px;
	background: #990000;
	color: #fff;
	border: none;
	cursor: pointer;
	border-radius: 3px;
	margin-left: 10px;
}
.filter-form button:hover {
	background: #770000;
}
.stats-type {
	margin-bottom: 20px;
}
.stats-type a {
	display: inline-block;
	padding: 8px 20px;
	margin-right: 10px;
	background: #e0e0e0;
	color: #333;
	text-decoration: none;
	border-radius: 3px;
}
.stats-type a:hover, .stats-type a.active {
	background: #0066cc;
	color: #fff;
}
.summary-cards {
	display: flex;
	justify-content: space-between;
	margin-bottom: 20px;
}
.summary-card {
	flex: 1;
	background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
	color: #fff;
	padding: 20px;
	margin: 0 10px;
	border-radius: 8px;
	text-align: center;
}
.summary-card:first-child {
	margin-left: 0;
}
.summary-card:last-child {
	margin-right: 0;
}
.summary-card h4 {
	margin: 0 0 10px 0;
	font-size: 14px;
	opacity: 0.9;
}
.summary-card .value {
	font-size: 28px;
	font-weight: bold;
}
.stats-table {
	width: 100%;
	border-collapse: collapse;
}
.stats-table th, .stats-table td {
	border: 1px solid #ddd;
	padding: 12px;
	text-align: center;
}
.stats-table th {
	background: #f5f5f5;
	font-weight: bold;
}
.stats-table tr:hover {
	background: #f9f9f9;
}
.empty-message {
	padding: 50px;
	text-align: center;
	color: #666;
	font-size: 16px;
}
.chart-container {
	margin-top: 30px;
	padding: 20px;
	background: #f9f9f9;
	border-radius: 8px;
}
.chart-title {
	font-size: 16px;
	font-weight: bold;
	margin-bottom: 15px;
	color: #333;
}
</style>
</head>
<body>
<jsp:include page="../head.jsp"></jsp:include>

<div class="admin-container">
	<div class="admin-title">销售统计</div>

	<div class="admin-menu">
		<a href="stock.action">库存管理</a>
		<a href="stockWarning.action">库存预警</a>
		<a href="salesStatistics.action" class="active">销售统计</a>
		<a href="orders.action">订单管理</a>
	</div>

	<div class="stats-type">
		<a href="salesStatistics.action?type=daily" class="${type == 'daily' ? 'active' : ''}">日统计</a>
		<a href="salesStatistics.action?type=weekly" class="${type == 'weekly' ? 'active' : ''}">周统计</a>
		<a href="salesStatistics.action?type=monthly" class="${type == 'monthly' ? 'active' : ''}">月统计</a>
	</div>

	<form class="filter-form" method="get" action="salesStatistics.action">
		<input type="hidden" name="type" value="${type}">
		<label>开始日期：</label>
		<input type="date" name="startDate" value="${startDate}">
		<label>结束日期：</label>
		<input type="date" name="endDate" value="${endDate}">
		<button type="submit">查询</button>
	</form>

	<div class="summary-cards">
		<div class="summary-card">
			<h4>总销售额</h4>
			<div class="value">￥<fmt:formatNumber value="${totalSales}" pattern="#,##0.00"/></div>
		</div>
		<div class="summary-card" style="background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);">
			<h4>订单总数</h4>
			<div class="value">${totalOrders}</div>
		</div>
		<div class="summary-card" style="background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);">
			<h4>销售数量</h4>
			<div class="value">${totalQuantity}</div>
		</div>
	</div>

	<c:choose>
		<c:when test="${empty statistics}">
			<div class="empty-message">暂无销售数据</div>
		</c:when>
		<c:otherwise>
			<table class="stats-table">
				<thead>
					<tr>
						<c:choose>
							<c:when test="${type == 'daily'}">
								<th>日期</th>
							</c:when>
							<c:otherwise>
								<th>时间段</th>
							</c:otherwise>
						</c:choose>
						<th>订单数</th>
						<th>销售额</th>
						<th>销售数量</th>
						<th>平均订单金额</th>
					</tr>
				</thead>
				<tbody>
					<c:forEach items="${statistics}" var="stat">
					<tr>
						<td>
							<c:choose>
								<c:when test="${type == 'daily'}">
									<fmt:formatDate value="${stat.saleDate}" pattern="yyyy-MM-dd"/>
								</c:when>
								<c:otherwise>
									${stat.periodLabel}
								</c:otherwise>
							</c:choose>
						</td>
						<td>${stat.orderCount}</td>
						<td style="color: #990000; font-weight: bold;">
							￥<fmt:formatNumber value="${stat.totalSales}" pattern="#,##0.00"/>
						</td>
						<td>${stat.totalQuantity}</td>
						<td>
							<c:if test="${stat.orderCount > 0}">
								￥<fmt:formatNumber value="${stat.totalSales / stat.orderCount}" pattern="#,##0.00"/>
							</c:if>
							<c:if test="${stat.orderCount == 0}">-</c:if>
						</td>
					</tr>
					</c:forEach>
				</tbody>
			</table>
		</c:otherwise>
	</c:choose>
</div>

<jsp:include page="../footer.jsp"></jsp:include>

</body>
</html>
