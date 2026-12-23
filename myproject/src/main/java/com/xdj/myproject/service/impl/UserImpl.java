package com.xdj.myproject.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.xdj.myproject.bean.XdjUser;
import com.xdj.myproject.bean.XdjUserVo;
import com.xdj.myproject.mapper.UserMapper;
import com.xdj.myproject.service.UserService;
import com.xdj.myproject.utils.RSAUtil;
import org.apache.shiro.util.CollectionUtils;
import org.redisson.api.RBucket;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class UserImpl implements UserService {
    @Autowired
    UserMapper userMapper;

    @Autowired
    RedissonClient redissonClient;

    @Override
    public  PageInfo<XdjUser> queryUser(XdjUserVo userVo) {
        PageHelper.startPage(userVo.getPageNum(),userVo.getPageSize());
        //startPage后紧跟的这个查询就是分页查询
        List<XdjUser> userBeanList = userMapper.queryUser();
        if(CollectionUtils.isEmpty(userBeanList)) {
           return  null;
        }

//使用PageInfo包装查询结果，只需要将pageInfo交给页面就可以
        PageInfo pageInfo = new PageInfo<>(userBeanList);
//pageINfo封装了分页的详细信息，也可以指定连续显示的页数
        Map<String, Object> init = RSAUtil.init();
        String privateKey = RSAUtil.getPrivateKey(init);
        String publicKey = RSAUtil.getPublicKey(init);
        System.out.println("privateKey:" +privateKey);
        System.out.println("publicKey:" +publicKey);

        // 发送方：先签名，再用公钥加密
        String rawName = userBeanList.get(0).getName();
        String sign = RSAUtil.sign(rawName, privateKey);
        String encryptingStr = RSAUtil.encryptByPublic(rawName, publicKey);
        System.out.println("sign: " + sign);
        System.out.println("encryptingStr: " + encryptingStr);

        // 接收方：先解密，再验签
        String decryptingStr = RSAUtil.decryptByPrivate(encryptingStr, privateKey);
        System.out.println("decryptingStr: " + decryptingStr);
        System.out.println("verify: " + RSAUtil.verify(decryptingStr, publicKey, sign));
        RBucket<Object> bucket = redissonClient.getBucket("xdj");
        Object o = bucket.get();
        bucket.set("123");
        RBucket<Object> bucket2 = redissonClient.getBucket("xdj");
        Object o2 = bucket2.get();
        return pageInfo;
    }
    @Override
    public XdjUser queryUserByItems(XdjUser userBean) {
        List<XdjUser> stringList = userMapper.queryUserByItems(userBean);
        if(CollectionUtils.isEmpty(stringList)) {
            return  null;
        }
        return stringList.get(0);
    }
}
