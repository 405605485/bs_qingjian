package com.cl.entity;

import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.io.Serializable;
import java.lang.reflect.InvocationTargetException;
import java.math.BigDecimal;
import java.util.Date;
import org.apache.commons.beanutils.BeanUtils;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * 商品信息
 * 数据库通用操作实体类（普通增删改查）
 */
@TableName("shangpinxinxi")
@JsonIgnoreProperties(ignoreUnknown = true)
public class ShangpinxinxiEntity<T> implements Serializable {
    private static final long serialVersionUID = 1L;

    public ShangpinxinxiEntity() {
    }

    public ShangpinxinxiEntity(T t) {
        try {
            BeanUtils.copyProperties(this, t);
        } catch (IllegalAccessException | InvocationTargetException e) {
            e.printStackTrace();
        }
    }

    @TableId
    private Long id;

    private String zhanghao;

    private String shangpinbiaoti;

    private String shangpinchengse;

    private String pinpai;

    private String shangpinleixing;

    private String shangpintupian;

    private String shangpinxiangqing;

    private Integer storeupnum;

    private Double price;

    private Integer onelimittimes;

    private Integer alllimittimes;

    private String status;

    private String auditRemark;

    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat
    private Date auditTime;

    private Long auditUserId;

    private String offShelfReason;

    private Integer clicknum;

    private BigDecimal recommendScore;

    private Integer isDeleted;

    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat
    private Date publishTime;

    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat
    private Date updateTime;

    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat
    private Date addtime;

    public Date getAddtime() {
        return addtime;
    }

    public void setAddtime(Date addtime) {
        this.addtime = addtime;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getZhanghao() {
        return zhanghao;
    }

    public void setZhanghao(String zhanghao) {
        this.zhanghao = zhanghao;
    }

    public String getShangpinbiaoti() {
        return shangpinbiaoti;
    }

    public void setShangpinbiaoti(String shangpinbiaoti) {
        this.shangpinbiaoti = shangpinbiaoti;
    }

    public String getShangpinchengse() {
        return shangpinchengse;
    }

    public void setShangpinchengse(String shangpinchengse) {
        this.shangpinchengse = shangpinchengse;
    }

    public String getPinpai() {
        return pinpai;
    }

    public void setPinpai(String pinpai) {
        this.pinpai = pinpai;
    }

    public String getShangpinleixing() {
        return shangpinleixing;
    }

    public void setShangpinleixing(String shangpinleixing) {
        this.shangpinleixing = shangpinleixing;
    }

    public String getShangpintupian() {
        return shangpintupian;
    }

    public void setShangpintupian(String shangpintupian) {
        this.shangpintupian = shangpintupian;
    }

    public String getShangpinxiangqing() {
        return shangpinxiangqing;
    }

    public void setShangpinxiangqing(String shangpinxiangqing) {
        this.shangpinxiangqing = shangpinxiangqing;
    }

    public Integer getStoreupnum() {
        return storeupnum;
    }

    public void setStoreupnum(Integer storeupnum) {
        this.storeupnum = storeupnum;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public Integer getOnelimittimes() {
        return onelimittimes;
    }

    public void setOnelimittimes(Integer onelimittimes) {
        this.onelimittimes = onelimittimes;
    }

    public Integer getAlllimittimes() {
        return alllimittimes;
    }

    public void setAlllimittimes(Integer alllimittimes) {
        this.alllimittimes = alllimittimes;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getAuditRemark() {
        return auditRemark;
    }

    public void setAuditRemark(String auditRemark) {
        this.auditRemark = auditRemark;
    }

    public Date getAuditTime() {
        return auditTime;
    }

    public void setAuditTime(Date auditTime) {
        this.auditTime = auditTime;
    }

    public Long getAuditUserId() {
        return auditUserId;
    }

    public void setAuditUserId(Long auditUserId) {
        this.auditUserId = auditUserId;
    }

    public String getOffShelfReason() {
        return offShelfReason;
    }

    public void setOffShelfReason(String offShelfReason) {
        this.offShelfReason = offShelfReason;
    }

    public Integer getClicknum() {
        return clicknum;
    }

    public void setClicknum(Integer clicknum) {
        this.clicknum = clicknum;
    }

    public BigDecimal getRecommendScore() {
        return recommendScore;
    }

    public void setRecommendScore(BigDecimal recommendScore) {
        this.recommendScore = recommendScore;
    }

    public Integer getIsDeleted() {
        return isDeleted;
    }

    public void setIsDeleted(Integer isDeleted) {
        this.isDeleted = isDeleted;
    }

    public Date getPublishTime() {
        return publishTime;
    }

    public void setPublishTime(Date publishTime) {
        this.publishTime = publishTime;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }
}

