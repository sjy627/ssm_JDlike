<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<!DOCTYPE html PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN" "http://www.w3.org/TR/html4/loose.dtd">
<html>
<head>
<meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
<title>订单详情 - 易购书店</title>
<link rel="stylesheet" href="css/header.css">
<link rel="stylesheet" href="css/content.css">
<link rel="stylesheet" href="css/footer.css">
<style>
.order-container {
	width: 900px;
	margin: 20px auto;
	padding: 20px;
	background: #fff;
	border: 1px solid #ddd;
}
.order-title {
	font-size: 20px;
	font-weight: bold;
	margin-bottom: 20px;
	padding-bottom: 10px;
	border-bottom: 2px solid #990000;
	color: #990000;
}
.section {
	margin-bottom: 30px;
}
.section h3 {
	font-size: 16px;
	margin-bottom: 15px;
	color: #333;
	border-left: 4px solid #990000;
	padding-left: 10px;
}
.info-box {
	background: #f9f9f9;
	padding: 20px;
	border-radius: 5px;
}
.info-row {
	display: flex;
	margin-bottom: 10px;
}
.info-label {
	width: 100px;
	font-weight: bold;
	color: #666;
}
.info-value {
	flex: 1;
}
.status-pending {
	color: #ff6600;
	font-weight: bold;
}
.status-paid {
	color: #009900;
	font-weight: bold;
}
.status-shipped {
	color: #0066cc;
	font-weight: bold;
}
.status-completed {
	color: #666;
	font-weight: bold;
}
.status-cancelled {
	color: #999;
	font-weight: bold;
}
.detail-table {
	width: 100%;
	border-collapse: collapse;
}
.detail-table th, .detail-table td {
	border: 1px solid #ddd;
	padding: 12px;
	text-align: center;
}
.detail-table th {
	background: #f5f5f5;
	font-weight: bold;
}
.total-row {
	background: #fff3cd !important;
	font-weight: bold;
}
.total-row td {
	color: #990000;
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
.btn-group {
	margin-top: 20px;
	text-align: center;
}
.btn {
	display: inline-block;
	padding: 10px 30px;
	margin: 0 10px;
	background: #990000;
	color: #fff;
	text-decoration: none;
	border-radius: 5px;
	border: none;
	cursor: pointer;
	font-size: 14px;
}
.btn:hover {
	background: #770000;
}
.btn-pay {
	background: #009900;
}
.btn-pay:hover {
	background: #007700;
}
.btn-cancel {
	background: #cc0000;
}
.btn-cancel:hover {
	background: #aa0000;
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
<jsp:include page="head.jsp"></jsp:include>

<div class="order-container">
	<div class="order-title">订单详情</div>

	<a href="myOrders.action" class="back-link">&larr; 返回订单列表</a>

	<c:choose>
		<c:when test="${empty order}">
			<div class="empty-message">订单不存在</div>
		</c:when>
		<c:otherwise>
			<div class="section">
				<h3>订单信息</h3>
				<div class="info-box">
					<div class="info-row">
						<div class="info-label">订单编号：</div>
						<div class="info-value">${order.orderNo}</div>
					</div>
					<div class="info-row">
						<div class="info-label">订单状态：</div>
						<div class="info-value">
							<c:choose>
								<c:when test="${order.status == 'pending'}">
									<span class="status-pending">待支付</span>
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
						</div>
					</div>
					<div class="info-row">
						<div class="info-label">创建时间：</div>
						<div class="info-value">
							<fmt:formatDate value="${order.createTime}" pattern="yyyy-MM-dd HH:mm:ss"/>
						</div>
					</div>
					<c:if test="${not empty order.payTime}">
					<div class="info-row">
						<div class="info-label">支付时间：</div>
						<div class="info-value">
							<fmt:formatDate value="${order.payTime}" pattern="yyyy-MM-dd HH:mm:ss"/>
						</div>
					</div>
					</c:if>
				</div>
			</div>

			<div class="section">
				<h3>收货信息</h3>
				<div class="info-box">
					<div class="info-row">
						<div class="info-label">收货人：</div>
						<div class="info-value">${order.receiverName}</div>
					</div>
					<div class="info-row">
						<div class="info-label">联系电话：</div>
						<div class="info-value">${order.receiverPhone}</div>
					</div>
					<div class="info-row">
						<div class="info-label">收货地址：</div>
						<div class="info-value">${order.shippingAddress}</div>
					</div>
				</div>
			</div>

			<div class="section">
				<h3>商品明细</h3>
				<table class="detail-table">
					<thead>
						<tr>
							<th>商品名称</th>
							<th>单价</th>
							<th>数量</th>
							<th>小计</th>
						</tr>
					</thead>
					<tbody>
						<c:forEach items="${order.orderDetails}" var="detail">
						<tr>
							<td>${detail.goodsname}</td>
							<td>￥<fmt:formatNumber value="${detail.goodsprice}" pattern="#,##0.00"/></td>
							<td>${detail.quantity}</td>
							<td style="color: #990000; font-weight: bold;">
								￥<fmt:formatNumber value="${detail.subtotal}" pattern="#,##0.00"/>
							</td>
						</tr>
						</c:forEach>
						<tr class="total-row">
							<td colspan="3" style="text-align: right;">订单总计：</td>
							<td>￥<fmt:formatNumber value="${order.totalAmount}" pattern="#,##0.00"/></td>
						</tr>
					</tbody>
				</table>
			</div>

			<c:if test="${order.status == 'pending'}">
			<div class="btn-group">
				<button class="btn btn-pay" onclick="payOrder('${order.orderNo}')">立即支付</button>
				<button class="btn btn-cancel" onclick="cancelOrder('${order.orderNo}')">取消订单</button>
			</div>
			</c:if>
		</c:otherwise>
	</c:choose>
</div>

<jsp:include page="footer.jsp"></jsp:include>

<script>
function payOrder(orderNo) {
	if (!confirm('确认支付该订单吗？')) {
		return;
	}

	var xhr = new XMLHttpRequest();
	xhr.open('POST', 'payOrder.action', true);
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
	xhr.send('orderNo=' + orderNo);
}

function cancelOrder(orderNo) {
	if (!confirm('确认取消该订单吗？取消后库存将恢复。')) {
		return;
	}

	var xhr = new XMLHttpRequest();
	xhr.open('POST', 'cancelOrder.action', true);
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
	xhr.send('orderNo=' + orderNo);
}
</script>

</body>
</html>
