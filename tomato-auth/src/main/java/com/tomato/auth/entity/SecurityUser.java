package com.tomato.auth.entity;

import cn.hutool.core.collection.CollUtil;
import com.tomato.common.constant.SysConstant;
import com.tomato.tomatobean.entity.SysRole;
import com.tomato.tomatobean.entity.SysUser;
import com.tomato.tomatobean.entity.UserDTO;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/***
 * @Description: 登录用户信息
 * @Author: wujs
 * @Date: 2021-9-29 16:19
 */

public class SecurityUser implements UserDetails {

    /**
     * ID
     */
    private BigDecimal id;
    /**
     * 用户名
     */
    private String username;
    private String realName;
    /**
     * 用户密码
     */
    private String password;
    /**
     * 用户状态
     */
    private Boolean enabled;
    /**
     * 权限数据
     */
    private Collection<SimpleGrantedAuthority> authorities;

    public SecurityUser() {

    }

    public SecurityUser(SysUser sysUser, List<SysRole> roleList) {
        this.setId(sysUser.getId());
        this.setUsername(sysUser.getName());
        this.setPassword(sysUser.getPasswd());
        this.setEnabled(sysUser.getStatus().equals(SysConstant.STATUS_USE));
        this.setRealName(sysUser.getRealName());
        if (CollUtil.isNotEmpty(roleList)) {
            authorities = new ArrayList<>();
            roleList.forEach(item -> authorities.add(new SimpleGrantedAuthority(item.getRole())));
        }
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return this.authorities;
    }

    @Override
    public String getPassword() {
        return this.password;
    }

    @Override
    public String getUsername() {
        return this.username;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return this.enabled;
    }

    public BigDecimal getId() {
        return id;
    }

    public void setId(BigDecimal id) {
        this.id = id;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Boolean getEnabled() {
        return enabled;
    }

    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }

    public void setAuthorities(Collection<SimpleGrantedAuthority> authorities) {
        this.authorities = authorities;
    }

    public String getRealName() {
        return realName;
    }

    public void setRealName(String realName) {
        this.realName = realName;
    }
}
