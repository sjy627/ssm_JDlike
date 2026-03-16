<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<!DOCTYPE html PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN" "http://www.w3.org/TR/html4/loose.dtd">
<html>
<head>
<meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
<title>订单管理 - 管理员</title>
<link rel="stylesheet" href="../css/header.css">
<link rel="stylesheet" href="../css/content.css">
<link rel="stylesheet" href="../css/footer.css">
<style>
.admin-container {
	width: 1000px;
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
.filter-form select, .filter-form input[type="date"] {
	padding: 5px;
	border: 1px solid #ccc;
	border-radius: 3px;
	margin-right: 15px;
}
.filter-form button {
	padding: 5px 20px;
	background: #990000;
	color: #fff;
	border: none;
	cursor: pointer;
	border-radius: 3px;
}
.filter-form button:hover {
	background: #770000;
}
.order-table {
	width: 100%;
	border-collapse: collapse;
	font-size: 13px;
}
.order-table th, .order-table td {
	border: 1px solid #ddd;
	padding: 10px;
	text-align: center;
}
.order-table th {
	background: #f5f5f5;
	font-weight: bold;
}
.order-table tr:hover {
	background: #f9f9f9;
}
.status-pending {
	color: #ff6600;
}
.status-paid {
	color: #009900;
}
.status-shipped {
	color: #0066cc;
}
.status-completed {
	color: #666;
}
.status-cancelled {
	color: #999;
	text-decoration: line-through;
}
.btn-detail {
	padding: 3px 10px;
	background: #0066cc;
	color: #fff;
	border: none;
	cursor: pointer;
	border-radius: 3px;
	font-size: 12px;
	text-decoration: none;
	display: inline-block;
}
.btn-detail:hover {
	background: #0055aa;
}
.btn-action {
	padding: 3px 10px;
	margin: 0 2px;
	border: none;
	cursor: pointer;
	border-radius: 3px;
	font-size: 12px;
}
.btn-pay {
	background: #009900;
	color: #fff;
}
.btn-cancel {
	background: #cc0000;
	color: #fff;
}
.empty-message {
	padding: 50px;
	text-align: center;
	color: #666;
	font-size: 16px;
}
</style>
</head>
<body>
<jsp:include page="../head.jsp"></jsp:include>

<div class="admin-container">
	<div class="admin-title">订单管理</div>

	<div class="admin-menu">
		<a href="stock.action">库存管理</a>
		<a href="stockWarning.action">库存预警</a>
		<a href="salesStatistics.action">销售统计</a>
		<a href="orders.action" class="active">订单管理</a>
	</div>

	<form class="filter-form" method="get" action="orders.action">
		<label>订单状态：</label>
		<select name="status">
			<option value="">全部</option>
			<option value="pending" ${status == 'pending' ? 'selected' : ''}>待处理</option>
			<option value="paid" ${status == 'paid' ? 'selected' : ''}>已支付</option>
			<option value="shipped" ${status == 'shipped' ? 'selected' : ''}>已发货</option>
			<option value="completed" ${status == 'completed' ? 'selected' : ''}>已完成</option>
			<option value="cancelled" ${status == 'cancelled' ? 'selected' : ''}>已取消</option>
		</select>
		<label>开始日期：</label>
		<input type="date" name="startDate" value="${startDate}">
		<label>结束日期：</label>
		<input type="date" name="endDate" value="${endDate}">
		<button type="submit">筛选</button>
	</form>

	<c:choose>
		<c:when test="${empty orders}">
			<div class="empty-message">暂无订单数据</div>
		</c:when>
		<c:otherwise>
			<table class="order-table">
				<thead>
					<tr>
						<th>订单号</th>
						<th>用户名</th>
						<th>收货人</th>
						<th>订单金额</th>
						<th>状态</th>
						<th>创建时间</th>
						<th>操作</th>
					</tr>
				</thead>
				<tbody>
					<c:forEach items="${orders}" var="order">
					<tr>
						<td>${order.orderNo}</td>
						<td>${order.username}</td>
						<td>${order.receiverName}</td>
						<td style="color: #990000; font-weight: bold;">
							￥<fmt:formatNumber value="${order.totalAmount}" pattern="#,##0.00"/>
						</td>
						<td>
							<c:choose>
								<c:when test="${order.status == 'pending'}">
									<span class="status-pending">待处理</span>
								</c:when>
								<c:when test="${order.status == 'paid'}">
									<span class="status-paid">已支付</span>
								</c:when>
								<c:when test="${order.status == 'shipped'}">
									<span class="status-shipped">已发货</span>
								</c:when>
								<c:when test="${order.status == 'completed'}">
									<span class="status-completed">已完成</span>
								</c:when>
								<c:when test="${order.status == 'cancelled'}">
									<span class="status-cancelled">已取消</span>
								</c:when>
							</c:choose>
						</td>
						<td>
							<fmt:formatDate value="${order.createTime}" pattern="yyyy-MM-dd HH:mm"/>
						</td>
						<td>
							<a href="orderDetail.action?orderid=${order.orderid}" class="btn-detail">详情</a>
							<c:if test="${order.status == 'pending'}">
								<button class="btn-action btn-pay" onclick="updateStatus('${order.orderNo}', 'paid')">确认支付</button>
								<button class="btn-action btn-cancel" onclick="updateStatus('${order.orderNo}', 'cancelled')">取消</button>
							</c:if>
						</td>
					</tr>
					</c:forEach>
				</tbody>
			</table>
		</c:otherwise>
	</c:choose>
</div>

<jsp:include page="../footer.jsp"></jsp:include>

<script>
function updateStatus(orderNo, status) {
	var msg = status == 'paid' ? '确认该订单已支付吗？' : '确认取消该订单吗？';
	if (!confirm(msg)) {
		return;
	}

	var xhr = new XMLHttpRequest();
	xhr.open('POST', 'updateOrderStatus.action', true);
	xhr.setRequestHeader('Content-Type', 'application/x-www-form-urlencoded');
	xhr.onreadystatechange = function() {
		if (xhr.readyState == 4 && xhr.status == 200) {
			var response = JSON.parse(xhr.responseText);
			alert(response.message);
			if (response.success) {
				window.location.reload();
			}
		}
	};
	xhr.send('orderNo=' + orderNo + '&status=' + status);
}
</script>

</body>
</html>
