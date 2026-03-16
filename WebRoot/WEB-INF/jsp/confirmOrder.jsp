<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<!DOCTYPE html PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN" "http://www.w3.org/TR/html4/loose.dtd">
<html>
<head>
<meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
<title>确认订单 - 易购书店</title>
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
.address-form {
	background: #f9f9f9;
	padding: 20px;
	border-radius: 5px;
}
.form-row {
	margin-bottom: 15px;
}
.form-row label {
	display: inline-block;
	width: 100px;
	font-weight: bold;
	color: #666;
}
.form-row input[type="text"], .form-row textarea {
	width: 400px;
	padding: 8px;
	border: 1px solid #ccc;
	border-radius: 3px;
}
.form-row textarea {
	height: 60px;
	resize: vertical;
}
.goods-table {
	width: 100%;
	border-collapse: collapse;
}
.goods-table th, .goods-table td {
	border: 1px solid #ddd;
	padding: 12px;
	text-align: center;
}
.goods-table th {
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
.submit-btn {
	width: 200px;
	padding: 15px;
	background: #990000;
	color: #fff;
	border: none;
	font-size: 16px;
	cursor: pointer;
	border-radius: 5px;
	margin-top: 20px;
}
.submit-btn:hover {
	background: #770000;
}
.back-link {
	display: inline-block;
	margin-top: 20px;
	color: #666;
	text-decoration: none;
}
.back-link:hover {
	color: #990000;
}
</style>
</head>
<body>
<jsp:include page="head.jsp"></jsp:include>

<div class="order-container">
	<div class="order-title">确认订单</div>

	<div class="section">
		<h3>收货信息</h3>
		<div class="address-form">
			<div class="form-row">
				<label>收货人：</label>
				<input type="text" id="receiverName" value="${user.truename != null ? user.truename : user.username}">
			</div>
			<div class="form-row">
				<label>联系电话：</label>
				<input type="text" id="receiverPhone" value="${user.phone != null ? user.phone : ''}">
			</div>
			<div class="form-row">
				<label>收货地址：</label>
				<textarea id="shippingAddress">${user.address_ != null ? user.address_ : ''}</textarea>
			</div>
		</div>
	</div>

	<div class="section">
		<h3>商品信息</h3>
		<table class="goods-table">
			<thead>
				<tr>
					<th>商品名称</th>
					<th>单价</th>
					<th>数量</th>
					<th>小计</th>
				</tr>
			</thead>
			<tbody>
				<c:forEach items="${cartItem}" var="item">
				<tr>
					<td>${item.goodsname}</td>
					<td>￥<fmt:formatNumber value="${item.goodsprice}" pattern="#,##0.00"/></td>
					<td>${item.num}</td>
					<td style="color: #990000; font-weight: bold;">
						￥<fmt:formatNumber value="${item.goodsprice * item.num}" pattern="#,##0.00"/>
					</td>
				</tr>
				</c:forEach>
				<tr class="total-row">
					<td colspan="3" style="text-align: right;">订单总计：</td>
					<td>￥<fmt:formatNumber value="${shoppingCart.total_Money}" pattern="#,##0.00"/></td>
				</tr>
			</tbody>
		</table>
	</div>

	<div style="text-align: center;">
		<button class="submit-btn" onclick="submitOrder()">提交订单</button>
		<br>
		<a href="cart.action" class="back-link">返回购物车</a>
	</div>
</div>

<jsp:include page="footer.jsp"></jsp:include>

<script>
function submitOrder() {
	var receiverName = document.getElementById('receiverName').value.trim();
	var receiverPhone = document.getElementById('receiverPhone').value.trim();
	var shippingAddress = document.getElementById('shippingAddress').value.trim();

	if (!receiverName) {
		alert('请输入收货人姓名');
		return;
	}
	if (!receiverPhone) {
		alert('请输入联系电话');
		return;
	}
	if (!shippingAddress) {
		alert('请输入收货地址');
		return;
	}

	var xhr = new XMLHttpRequest();
	xhr.open('POST', 'createOrder.action', true);
	xhr.setRequestHeader('Content-Type', 'application/x-www-form-urlencoded');
	xhr.onreadystatechange = function() {
		if (xhr.readyState == 4 && xhr.status == 200) {
			var response = JSON.parse(xhr.responseText);
			if (response.success) {
				alert('订单创建成功！');
				window.location.href = 'orderSuccess.action?orderNo=' + response.orderNo;
			} else {
				alert(response.message);
			}
		}
	};
	xhr.send('shippingAddress=' + encodeURIComponent(shippingAddress) +
			 '&receiverName=' + encodeURIComponent(receiverName) +
			 '&receiverPhone=' + encodeURIComponent(receiverPhone));
}
</script>

</body>
</html>
