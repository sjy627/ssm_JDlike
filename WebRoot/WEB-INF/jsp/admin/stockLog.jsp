<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<!DOCTYPE html PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN" "http://www.w3.org/TR/html4/loose.dtd">
<html>
<head>
<meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
<title>库存变动日志 - 管理员</title>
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
.goods-info {
	background: #f5f5f5;
	padding: 15px;
	margin-bottom: 20px;
	border-radius: 3px;
}
.goods-info h3 {
	margin: 0 0 10px 0;
	color: #333;
}
.log-table {
	width: 100%;
	border-collapse: collapse;
}
.log-table th, .log-table td {
	border: 1px solid #ddd;
	padding: 10px;
	text-align: center;
}
.log-table th {
	background: #f5f5f5;
	font-weight: bold;
}
.log-table tr:hover {
	background: #f9f9f9;
}
.type-reduce {
	color: #ff0000;
}
.type-add {
	color: #00aa00;
}
.type-adjust {
	color: #0066cc;
}
.empty-message {
	padding: 50px;
	text-align: center;
	color: #666;
	font-size: 16px;
}
.back-link {
	display: inline-block;
	margin-bottom: 15px;
	color: #990000;
	text-decoration: none;
}
.back-link:hover {
	text-decoration: underline;
}
</style>
</head>
<body>
<jsp:include page="../head.jsp"></jsp:include>

<div class="admin-container">
	<div class="admin-title">库存变动日志</div>

	<div class="admin-menu">
		<a href="stock.action">库存管理</a>
		<a href="stockWarning.action">库存预警</a>
		<a href="salesStatistics.action">销售统计</a>
		<a href="orders.action">订单管理</a>
	</div>

	<a href="stock.action" class="back-link">&larr; 返回库存管理</a>

	<c:if test="${goods != null}">
	<div class="goods-info">
		<h3>商品信息</h3>
		<p><strong>商品ID：</strong>${goods.goodsid}</p>
		<p><strong>商品名称：</strong>${goods.goodsname}</p>
		<p><strong>当前库存：</strong>${goods.stock != null ? goods.stock : 0}</p>
		<p><strong>预警阈值：</strong>${goods.stockWarningThreshold != null ? goods.stockWarningThreshold : 10}</p>
	</div>
	</c:if>

	<c:choose>
		<c:when test="${empty logList}">
			<div class="empty-message">暂无库存变动记录</div>
		</c:when>
		<c:otherwise>
			<table class="log-table">
				<thead>
					<tr>
						<th>记录ID</th>
						<th>变动类型</th>
						<th>变动数量</th>
						<th>变动前库存</th>
						<th>变动后库存</th>
						<th>关联订单</th>
						<th>操作人</th>
						<th>备注</th>
						<th>操作时间</th>
					</tr>
				</thead>
				<tbody>
					<c:forEach items="${logList}" var="log">
					<tr>
						<td>${log.logid}</td>
						<td>
							<c:choose>
								<c:when test="${log.changeType == 'reduce'}">
									<span class="type-reduce">扣减</span>
								</c:when>
								<c:when test="${log.changeType == 'add'}">
									<span class="type-add">增加</span>
								</c:when>
								<c:otherwise>
									<span class="type-adjust">调整</span>
								</c:otherwise>
							</c:choose>
						</td>
						<td>${log.changeQuantity}</td>
						<td>${log.beforeStock}</td>
						<td>${log.afterStock}</td>
						<td>
							<c:if test="${not empty log.orderNo}">
								${log.orderNo}
							</c:if>
							<c:if test="${empty log.orderNo}">-</c:if>
						</td>
						<td>
							<c:if test="${not empty log.operator}">
								${log.operator}
							</c:if>
							<c:if test="${empty log.operator}">系统</c:if>
						</td>
						<td>${log.remark}</td>
						<td>
							<fmt:formatDate value="${log.createTime}" pattern="yyyy-MM-dd HH:mm:ss"/>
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
