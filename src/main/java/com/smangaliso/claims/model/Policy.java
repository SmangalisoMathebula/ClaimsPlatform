package com.smangaliso.claims.model;

import java.math.BigDecimal;
import java.sql.Date;

public class Policy {
    private int id;
    private String policyNumber;
    private int customerId;
    private String policyType;
    private BigDecimal coverAmount;
    private BigDecimal excess;
    private Date startDate;
    private Date endDate;
    private String status;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getPolicyNumber() { return policyNumber; }
    public void setPolicyNumber(String policyNumber) { this.policyNumber = policyNumber; }

    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }

    public String getPolicyType() { return policyType; }
    public void setPolicyType(String policyType) { this.policyType = policyType; }

    public BigDecimal getCoverAmount() { return coverAmount; }
    public void setCoverAmount(BigDecimal coverAmount) { this.coverAmount = coverAmount; }

    public BigDecimal getExcess() { return excess; }
    public void setExcess(BigDecimal excess) { this.excess = excess; }

    public Date getStartDate() { return startDate; }
    public void setStartDate(Date startDate) { this.startDate = startDate; }

    public Date getEndDate() { return endDate; }
    public void setEndDate(Date endDate) { this.endDate = endDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}