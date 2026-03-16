<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<!DOCTYPE html PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN" "http://www.w3.org/TR/html4/loose.dtd">
<html>
<head>
<meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
<title>库存预警 - 管理员</title>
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
.warning-table {
	width: 100%;
	border-collapse: collapse;
}
.warning-table th, .warning-table td {
	border: 1px solid #ddd;
	padding: 10px;
	text-align: center;
}
.warning-table th {
	background: #f5f5f5;
	font-weight: bold;
}
.warning-table tr:hover {
	background: #f9f9f9;
}
.critical {
	background: #ffe6e6 !important;
}
.critical td {
	color: #cc0000;
	font-weight: bold;
}
.warning-icon {
	color: #ff6600;
	font-size: 18px;
}
.btn-update {
	padding: 5px 15px;
	background: #990000;
	color: #fff;
	border: none;
	cursor: pointer;
	border-radius: 3px;
	text-decoration: none;
	display: inline-block;
}
.btn-update:hover {
	background: #770000;
}
.empty-message {
	padding: 50px;
	text-align: center;
	color: #666;
	font-size: 16px;
}
.summary {
	background: #fff3cd;
	border: 1px solid #ffeaa7;
	padding: 15px;
	margin-bottom: 20px;
	border-radius: 3px;
}
.summary strong {
	color: #856404;
}
</style>
</head>
<body>
<jsp:include page="../head.jsp"></jsp:include>

<div class="admin-container">
	<div class="admin-title">库存预警</div>

	<div class="admin-menu">
		<a href="stock.action">库存管理</a>
		<a href="stockWarning.action" class="active">库存预警</a>
		<a href="salesStatistics.action">销售统计</a>
		<a href="orders.action">订单管理</a>
	</div>

	<c:choose>
		<c:when test="${empty lowStockGoods}">
			<div class="summary">
				<strong>好消息！</strong> 当前所有商品库存充足，没有需要预警的商品。
			</div>
		</c:when>
		<c:otherwise>
			<div class="summary">
				<strong>注意！</strong> 当前有 <span style="color: #cc0000; font-weight: bold;">${lowStockGoods.size()}</span> 种商品库存不足，请及时补货。
			</div>

			<table class="warning-table">
				<thead>
					<tr>
						<th>预警级别</th>
						<th>商品ID</th>
						<th>商品名称</th>
						<th>当前库存</th>
						<th>预警阈值</th>
						<th>缺货数量</th>
						<th>操作</th>
					</tr>
				</thead>
				<tbody>
					<c:forEach items="${lowStockGoods}" var="goods">
					<tr <c:if test="${goods.stock == 0}">class="critical"</c:if>>
						<td>
							<c:choose>
								<c:when test="${goods.stock == 0}">
									<span class="warning-icon">严重</span>
								</c:when>
								<c:otherwise>
									<span class="warning-icon">警告</span>
								</c:otherwise>
							</c:choose>
						</td>
						<td>${goods.goodsid}</td>
						<td>${goods.goodsname}</td>
						<td style="color: #cc0000; font-weight: bold;">${goods.stock}</td>
						<td>${goods.stockWarningThreshold}</td>
						<td>${goods.stockWarningThreshold - goods.stock}</td>
						<td>
							<a href="stock.action" class="btn-update">去补货</a>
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
