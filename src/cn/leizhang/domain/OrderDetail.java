package cn.leizhang.domain;

public class OrderDetail {
    private Long detailid;
    private Long orderid;
    private String goodsid;
    private String goodsname;
    private Float goodsprice;
    private Integer quantity;
    private Float subtotal;
    
    public Long getDetailid() {
        return detailid;
    }
    public void setDetailid(Long detailid) {
        this.detailid = detailid;
    }
    public Long getOrderid() {
        return orderid;
    }
    public void setOrderid(Long orderid) {
        this.orderid = orderid;
    }
    public String getGoodsid() {
        return goodsid;
    }
    public void setGoodsid(String goodsid) {
        this.goodsid = goodsid;
    }
    public String getGoodsname() {
        return goodsname;
    }
    public void setGoodsname(String goodsname) {
        this.goodsname = goodsname;
    }
    public Float getGoodsprice() {
        return goodsprice;
    }
    public void setGoodsprice(Float goodsprice) {
        this.goodsprice = goodsprice;
    }
    public Integer getQuantity() {
        return quantity;
    }
    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
    public Float getSubtotal() {
        return subtotal;
    }
    public void setSubtotal(Float subtotal) {
        this.subtotal = subtotal;
    }
}
