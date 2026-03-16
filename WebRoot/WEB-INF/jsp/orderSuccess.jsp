<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<!DOCTYPE html PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN" "http://www.w3.org/TR/html4/loose.dtd">
<html>
<head>
<meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
<title>订单提交成功 - 易购书店</title>
<link rel="stylesheet" href="css/header.css">
<link rel="stylesheet" href="css/content.css">
<link rel="stylesheet" href="css/footer.css">
<style>
.success-container {
	width: 800px;
	margin: 50px auto;
	padding: 40px;
	background: #fff;
	border: 1px solid #ddd;
	text-align: center;
}
.success-icon {
	font-size: 60px;
	color: #009900;
	margin-bottom: 20px;
}
.success-title {
	font-size: 24px;
	color: #333;
	margin-bottom: 20px;
}
.order-info {
	background: #f9f9f9;
	padding: 20px;
	margin: 20px 0;
	border-radius: 5px;
	text-align: left;
}
.order-info p {
	margin: 10px 0;
	font-size: 14px;
}
.order-info strong {
	color: #990000;
}
.btn-group {
	margin-top: 30px;
}
.btn {
	display: inline-block;
	padding: 12px 30px;
	margin: 0 10px;
	background: #990000;
	color: #fff;
	text-decoration: none;
	border-radius: 5px;
	font-size: 14px;
}
.btn:hover {
	background: #770000;
}
.btn-secondary {
	background: #666;
}
.btn-secondary:hover {
	background: #444;
}
</style>
</head>
<body>
<jsp:include page="head.jsp"></jsp:include>

<div class="success-container">
	<div class="success-icon">✓</div>
	<div class="success-title">订单提交成功！</div>

	<c:if test="${order != null}">
	<div class="order-info">
		<p><strong>订单编号：</strong>${order.orderNo}</p>
		<p><strong>订单金额：</strong>￥<fmt:formatNumber value="${order.totalAmount}" pattern="#,##0.00"/></p>
		<p><strong>收货人：</strong>${order.receiverName}</p>
		<p><strong>联系电话：</strong>${order.receiverPhone}</p>
		<p><strong>收货地址：</strong>${order.shippingAddress}</p>
		<p><strong>订单状态：</strong>待支付</p>
	</div>
	</c:if>

	<div class="btn-group">
		<a href="myOrders.action" class="btn">查看我的订单</a>
		<a href="index.action" class="btn btn-secondary">继续购物</a>
	</div>
</div>

<jsp:include page="footer.jsp"></jsp:include>

</body>
</html>
