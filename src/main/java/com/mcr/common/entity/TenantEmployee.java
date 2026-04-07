package com.mcr.common.entity;

import lombok.Data;

import java.io.Serializable;

@Data
public class TenantEmployee implements Serializable {
    private Long empId;
    private Integer empRoleUid;
    private Integer tenantUid;
    private String companyName;
    private String accountId;

    private String dbName;
    private String mediaPath;
    private String sidebarIconPath;
    private String sidebarWidthIconPath;
    private String mobileIconPath;
    private Boolean testVersion;

//    public TenantEmployee fetchTenant(SysTenantDTO tenantDTO) {
//        this.tenantUid = tenantDTO.getUid();
//        this.companyName = tenantDTO.getCompanyName();
//        this.accountId = tenantDTO.getAccountId();
//        this.dbName = tenantDTO.getDbPrefix();
//        this.mediaPath = tenantDTO.getMediaPath();
//        this.sidebarIconPath = tenantDTO.getSidebarIconPath();
//        this.sidebarWidthIconPath = tenantDTO.getSidebarWidthIconPath();
//        this.mobileIconPath = tenantDTO.getMobileIconPath();
//        this.testVersion = tenantDTO.getTestVersion();
//        return this;
//    }
}

