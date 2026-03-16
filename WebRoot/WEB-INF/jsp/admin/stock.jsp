<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<!DOCTYPE html PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN" "http://www.w3.org/TR/html4/loose.dtd">
<html>
<head>
<meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
<title>库存管理 - 管理员</title>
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
.stock-table {
	width: 100%;
	border-collapse: collapse;
}
.stock-table th, .stock-table td {
	border: 1px solid #ddd;
	padding: 10px;
	text-align: center;
}
.stock-table th {
	background: #f5f5f5;
	font-weight: bold;
}
.stock-table tr:hover {
	background: #f9f9f9;
}
.stock-input {
	width: 60px;
	padding: 5px;
	border: 1px solid #ccc;
	text-align: center;
}
.btn-save {
	padding: 5px 15px;
	background: #990000;
	color: #fff;
	border: none;
	cursor: pointer;
	border-radius: 3px;
}
.btn-save:hover {
	background: #770000;
}
.btn-log {
	padding: 3px 10px;
	background: #0066cc;
	color: #fff;
	border: none;
	cursor: pointer;
	border-radius: 3px;
	font-size: 12px;
}
.low-stock {
	color: #ff0000;
	font-weight: bold;
}
.warning-badge {
	background: #ff0000;
	color: #fff;
	padding: 2px 6px;
	border-radius: 10px;
	font-size: 12px;
}
.message {
	padding: 10px;
	margin-bottom: 15px;
	border-radius: 3px;
}
.message.success {
	background: #d4edda;
	color: #155724;
	border: 1px solid #c3e6cb;
}
.message.error {
	background: #f8d7da;
	color: #721c24;
	border: 1px solid #f5c6cb;
}
</style>
</head>
<body>
<jsp:include page="../head.jsp"></jsp:include>

<div class="admin-container">
	<div class="admin-title">库存管理</div>

	<div class="admin-menu">
		<a href="stock.action" class="active">库存管理</a>
		<a href="stockWarning.action">库存预警 <c:if test="${warningCount > 0}"><span class="warning-badge">${warningCount}</span></c:if></a>
		<a href="salesStatistics.action">销售统计</a>
		<a href="orders.action">订单管理</a>
	</div>

	<div id="message"></div>

	<table class="stock-table">
		<thead>
			<tr>
				<th>商品ID</th>
				<th>商品名称</th>
				<th>当前库存</th>
				<th>预警阈值</th>
				<th>状态</th>
				<th>操作</th>
			</tr>
		</thead>
		<tbody>
			<c:forEach items="${goodsList}" var="goods">
			<tr>
				<td>${goods.goodsid}</td>
				<td>${goods.goodsname}</td>
				<td>
					<input type="number" class="stock-input" id="stock_${goods.goodsid}"
						value="${goods.stock != null ? goods.stock : 0}" min="0">
				</td>
				<td>
					<input type="number" class="stock-input" id="threshold_${goods.goodsid}"
						value="${goods.stockWarningThreshold != null ? goods.stockWarningThreshold : 10}" min="0">
				</td>
				<td>
					<c:choose>
						<c:when test="${goods.stockLow}">
							<span class="low-stock">库存不足</span>
						</c:when>
						<c:otherwise>
							<span style="color: green;">库存充足</span>
						</c:otherwise>
					</c:choose>
				</td>
				<td>
					<button class="btn-save" onclick="updateStock('${goods.goodsid}')">保存</button>
					<button class="btn-log" onclick="viewLog('${goods.goodsid}')">查看日志</button>
				</td>
			</tr>
			</c:forEach>
		</tbody>
	</table>
</div>

<jsp:include page="../footer.jsp"></jsp:include>

<script>
function updateStock(goodsid) {
	var stock = document.getElementById('stock_' + goodsid).value;
	var threshold = document.getElementById('threshold_' + goodsid).value;

	// 更新库存
	var xhr1 = new XMLHttpRequest();
	xhr1.open('POST', 'updateStock.action', true);
	xhr1.setRequestHeader('Content-Type', 'application/x-www-form-urlencoded');
	xhr1.onreadystatechange = function() {
		if (xhr1.readyState == 4 && xhr1.status == 200) {
			var response = JSON.parse(xhr1.responseText);
			showMessage(response.message, response.success);
		}
	};
	xhr1.send('goodsid=' + goodsid + '&stock=' + stock);

	// 更新预警阈值
	var xhr2 = new XMLHttpRequest();
	xhr2.open('POST', 'updateStockWarning.action', true);
	xhr2.setRequestHeader('Content-Type', 'application/x-www-form-urlencoded');
	xhr2.onreadystatechange = function() {
		if (xhr2.readyState == 4 && xhr2.status == 200) {
			var response = JSON.parse(xhr2.responseText);
			showMessage(response.message, response.success);
		}
	};
	xhr2.send('goodsid=' + goodsid + '&threshold=' + threshold);
}

function viewLog(goodsid) {
	window.location.href = 'stockLog.action?goodsid=' + goodsid;
}

function showMessage(msg, isSuccess) {
	var msgDiv = document.getElementById('message');
	msgDiv.className = 'message ' + (isSuccess ? 'success' : 'error');
	msgDiv.innerHTML = msg;
	setTimeout(function() {
		msgDiv.innerHTML = '';
		msgDiv.className = '';
	}, 3000);
}
</script>

</body>
</html>
