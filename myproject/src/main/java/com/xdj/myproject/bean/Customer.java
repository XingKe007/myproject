package com.xdj.myproject.bean;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.xdj.myproject.annotation.Sensitive;
import com.xdj.myproject.enums.SensitiveType;
import lombok.Data;

/**
 * 客户信息
 */
@Data
@TableName("customer")
public class Customer {

    @TableField("NAME")
    private String name;

    @Sensitive(SensitiveType.PHONE)
    @TableField("PHONE")
    private String phone;

    @Sensitive(SensitiveType.ID_CARD)
    @TableField("ID_CARD")
    private String idCard;

    @Sensitive(SensitiveType.BANK_CARD)
    @TableField("BANK_CARD")
    private String bankCard;

    @Sensitive(SensitiveType.EMAIL)
    @TableField("EMAIL")
    private String email;

    @Sensitive(SensitiveType.ADDRESS)
    @TableField("ADDRESS")
    private String address;
}
