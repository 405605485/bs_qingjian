package com.cl.entity;

import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import java.lang.reflect.InvocationTargetException;
import java.util.Date;
import org.apache.commons.beanutils.BeanUtils;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * 商家
 */
@TableName("shangjia")
@JsonIgnoreProperties(ignoreUnknown = true)
public class ShangjiaEntity<T> implements Serializable {
    private static final long serialVersionUID = 1L;

    public ShangjiaEntity() {
    }

    public ShangjiaEntity(T t) {
        try {
            BeanUtils.copyProperties(this, t);
        } catch (IllegalAccessException | InvocationTargetException e) {
            e.printStackTrace();
        }
    }

    @TableId
    private Long id;

    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat
    private Date addtime;

    private String zhanghao;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String mima;

    private String shangjiaxingming;

    private String dianpumingcheng;

    private String xingbie;

    private String shouji;

    private String youxiang;

    private String shenfenzheng;

    private String touxiang;

    private String dianpujieshao;

    private String dianputupian;

    private String jingyingfanwei;

    private String yingyezhizhao;

    private Double money;

    private Integer creditScore;

    private String creditLevel;

    private String status;

    private String shenheStatus;

    private String shenheRemark;

    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat
    private Date shenheTime;

    private Integer tradeSuccessCount;

    private Integer tradeCancelCount;

    private Integer reportCount;

    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat
    private Date lastLoginTime;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Date getAddtime() { return addtime; }
    public void setAddtime(Date addtime) { this.addtime = addtime; }

    public String getZhanghao() { return zhanghao; }
    public void setZhanghao(String zhanghao) { this.zhanghao = zhanghao; }

    public String getMima() { return mima; }
    public void setMima(String mima) { this.mima = mima; }

    public String getShangjiaxingming() { return shangjiaxingming; }
    public void setShangjiaxingming(String shangjiaxingming) { this.shangjiaxingming = shangjiaxingming; }

    public String getDianpumingcheng() { return dianpumingcheng; }
    public void setDianpumingcheng(String dianpumingcheng) { this.dianpumingcheng = dianpumingcheng; }

    public String getXingbie() { return xingbie; }
    public void setXingbie(String xingbie) { this.xingbie = xingbie; }

    public String getShouji() { return shouji; }
    public void setShouji(String shouji) { this.shouji = shouji; }

    public String getYouxiang() { return youxiang; }
    public void setYouxiang(String youxiang) { this.youxiang = youxiang; }

    public String getShenfenzheng() { return shenfenzheng; }
    public void setShenfenzheng(String shenfenzheng) { this.shenfenzheng = shenfenzheng; }

    public String getTouxiang() { return touxiang; }
    public void setTouxiang(String touxiang) { this.touxiang = touxiang; }

    public String getDianpujieshao() { return dianpujieshao; }
    public void setDianpujieshao(String dianpujieshao) { this.dianpujieshao = dianpujieshao; }

    public String getDianputupian() { return dianputupian; }
    public void setDianputupian(String dianputupian) { this.dianputupian = dianputupian; }

    public String getJingyingfanwei() { return jingyingfanwei; }
    public void setJingyingfanwei(String jingyingfanwei) { this.jingyingfanwei = jingyingfanwei; }

    public String getYingyezhizhao() { return yingyezhizhao; }
    public void setYingyezhizhao(String yingyezhizhao) { this.yingyezhizhao = yingyezhizhao; }

    public Double getMoney() { return money; }
    public void setMoney(Double money) { this.money = money; }

    public Integer getCreditScore() { return creditScore; }
    public void setCreditScore(Integer creditScore) { this.creditScore = creditScore; }

    public String getCreditLevel() { return creditLevel; }
    public void setCreditLevel(String creditLevel) { this.creditLevel = creditLevel; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getShenheStatus() { return shenheStatus; }
    public void setShenheStatus(String shenheStatus) { this.shenheStatus = shenheStatus; }

    public String getShenheRemark() { return shenheRemark; }
    public void setShenheRemark(String shenheRemark) { this.shenheRemark = shenheRemark; }

    public Date getShenheTime() { return shenheTime; }
    public void setShenheTime(Date shenheTime) { this.shenheTime = shenheTime; }

    public Integer getTradeSuccessCount() { return tradeSuccessCount; }
    public void setTradeSuccessCount(Integer tradeSuccessCount) { this.tradeSuccessCount = tradeSuccessCount; }

    public Integer getTradeCancelCount() { return tradeCancelCount; }
    public void setTradeCancelCount(Integer tradeCancelCount) { this.tradeCancelCount = tradeCancelCount; }

    public Integer getReportCount() { return reportCount; }
    public void setReportCount(Integer reportCount) { this.reportCount = reportCount; }

    public Date getLastLoginTime() { return lastLoginTime; }
    public void setLastLoginTime(Date lastLoginTime) { this.lastLoginTime = lastLoginTime; }
}
