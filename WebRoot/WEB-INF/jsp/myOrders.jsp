<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<!DOCTYPE html PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN" "http://www.w3.org/TR/html4/loose.dtd">
<html>
<head>
<meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
<title>我的订单 - 易购书店</title>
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
	min-height: 400px;
}
.order-title {
	font-size: 20px;
	font-weight: bold;
	margin-bottom: 20px;
	padding-bottom: 10px;
	border-bottom: 2px solid #990000;
	color: #990000;
}
.order-table {
	width: 100%;
	border-collapse: collapse;
}
.order-table th, .order-table td {
	border: 1px solid #ddd;
	padding: 12px;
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
	padding: 5px 15px;
	background: #0066cc;
	color: #fff;
	border: none;
	cursor: pointer;
	border-radius: 3px;
	text-decoration: none;
	display: inline-block;
	font-size: 12px;
}
.btn-detail:hover {
	background: #0055aa;
}
.btn-pay {
	padding: 5px 15px;
	background: #009900;
	color: #fff;
	border: none;
	cursor: pointer;
	border-radius: 3px;
	font-size: 12px;
	margin-right: 5px;
}
.btn-pay:hover {
	background: #007700;
}
.btn-cancel {
	padding: 5px 15px;
	background: #cc0000;
	color: #fff;
	border: none;
	cursor: pointer;
	border-radius: 3px;
	font-size: 12px;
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
	<div class="order-title">我的订单</div>

	<c:choose>
		<c:when test="${empty orders}">
			<div class="empty-message">
				<p>您还没有订单</p>
				<p><a href="index.action" style="color: #990000;">去购物 &rarr;</a></p>
			</div>
		</c:when>
		<c:otherwise>
			<table class="order-table">
				<thead>
					<tr>
						<th>订单号</th>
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
						<td style="color: #990000; font-weight: bold;">
							￥<fmt:formatNumber value="${order.totalAmount}" pattern="#,##0.00"/>
						</td>
						<td>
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
						</td>
						<td>
							<fmt:formatDate value="${order.createTime}" pattern="yyyy-MM-dd HH:mm"/>
						</td>
						<td>
							<a href="orderDetail.action?orderid=${order.orderid}" class="btn-detail">详情</a>
							<c:if test="${order.status == 'pending'}">
								<button class="btn-pay" onclick="payOrder('${order.orderNo}')">支付</button>
								<button class="btn-cancel" onclick="cancelOrder('${order.orderNo}')">取消</button>
							</c:if>
						</td>
					</tr>
					</c:forEach>
				</tbody>
			</table>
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
