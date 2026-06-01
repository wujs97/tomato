package com.tomato.tomatoadmin.service;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.tomato.common.api.CommonResult;
import com.tomato.common.constant.RedisConstant;
import com.tomato.common.constant.SysConstant;
import com.tomato.common.query.PageRequest;
import com.tomato.common.service.BaseService;
import com.tomato.common.utils.*;
import com.tomato.tomatoadmin.mapper.SequenceMapper;
import com.tomato.tomatoadmin.mapper.SysUserMapper;
import com.tomato.tomatoadmin.microservice.consumer.PasswordEncoderService;
import com.tomato.tomatobean.entity.LoginUserInfo;
import com.tomato.tomatobean.entity.SysRole;
import com.tomato.tomatobean.entity.SysUser;
import com.tomato.tomatobean.entity.SysUserRole;
import com.tomato.tomatobean.entity.vo.SysUserVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * <p>
 * $!{table.comment} 服务类
 * </p>
 *
 * @author wujs
 * @since 2021-09-28
 */
@Service
public class SysUserService extends ServiceImpl<SysUserMapper, SysUser> implements BaseService {

	@Autowired
	private SysUserMapper sysUserMapper;

	@Autowired
	private SequenceMapper sequenceMapper;


	@Autowired
	private PasswordEncoderService passwordEncoderService;

	@Autowired
	private SysUserRoleService sysUserRoleService;

	@Autowired
	private RedisUtil redisUtil;

	@Autowired
	private SysRoleService sysRoleService;

	@Autowired
	private DingMsgUtil dingMsgUtil;

	public CommonResult listInfo(PageRequest pageRequest) {
		PageHelper.startPage(pageRequest.getPage(), pageRequest.getLimit());
		List<SysUser> sysUsers = sysUserMapper.listInfo(pageRequest);
		return CommonResult.success(new PageInfo<>(sysUsers));
	}

	/**
	 * @param id
	 * @return com.tomato.common.api.CommonResult
	 * @description: 根据用户获取角色id集合
	 * @author wujs
	 * @date 2021/12/19 21:24
	 */
	public CommonResult getUserRoleByUserId(BigDecimal id) {
		return CommonResult.success(
				sysUserRoleService.getBaseMapper()
						.selectList(
								new QueryWrapper<SysUserRole>()
										.eq("user_id", id)
						)
						.stream()
						.map(SysUserRole::getRoleId)
						.collect(Collectors.toList()));
	}

	/**
	 * @param sysUserVo
	 * @return com.tomato.common.api.CommonResult
	 * @description: 保存或者新增用户
	 * @author wujs
	 * @date 2021/12/19 21:50
	 */
	public CommonResult saveUser(SysUserVo sysUserVo) {
		LoginUserInfo user = UserInfo.loginUser();
		SysUser sysUser = null;
		if (null != sysUserVo.getId()) {
			sysUser = sysUserMapper.selectById(sysUserVo.getId());
			sysUser.setModifyTime(new Date());
			sysUser.setModifyUserId(user.getId());
			sysUser.setModifyUserName(user.getReal_name());
			if (SysConstant.STATUS_YES.equals(sysUserVo.getInitPasswd())) {
				//初始化密码
				sysUser.setPasswd(passwordEncoderService.encoder(SysConstant.DEFAULT_PASSWORD));
			} else {
				sysUser.setPasswd(sysUser.getPasswd());
			}
		} else {
			sysUser = new SysUser();
			sysUser.setCreateTime(new Date());
			sysUser.setCreateUserId(user.getId());
			sysUser.setCreateUsername(user.getReal_name());
			sysUser.setId(sequenceMapper.getSeq("seq_sys_user"));
			sysUser.setPasswd(passwordEncoderService.encoder(SysConstant.DEFAULT_PASSWORD));
		}
		sysUser.setName(sysUserVo.getName());
		sysUser.setStatus(sysUserVo.getStatus());
		sysUser.setEmail(sysUserVo.getEmail());
		sysUser.setAddress(sysUserVo.getAddress());
		sysUser.setIsDeleted(SysConstant.NO_DELETE);
		sysUser.setRemark(sysUserVo.getRemark());
		sysUser.setIsDeleted(SysConstant.NO_DELETE);
		sysUser.setRealName(sysUserVo.getRealName());

		try {
			saveOrUpdate(sysUser);
			//默认角色
			saveUserRole(sysUser.getId(), Arrays.asList(SysConstant.DEFAULT_ROLE_ID));
		} catch (Exception e) {
			e.printStackTrace();
			return CommonResult.failed("操作失败：" + e.getMessage());
		}
		return CommonResult.success("操作成功");
	}

	@Transactional
	public CommonResult deleteUser(BigDecimal id) {
		try {

			//1、删除用户-角色 关系数据 sys_user_role
			sysUserRoleService.getBaseMapper().delete(
					new QueryWrapper<SysUserRole>()
							.eq("user_id", id));
			//2、删除角色
			sysUserMapper.deleteById(id);
		} catch (Exception e) {
			e.printStackTrace();
			return CommonResult.failed("删除失败：" + e.getMessage());
		}
		return CommonResult.success("删除成功");
	}

	/**
	 * @param id
	 * @param roleIds
	 * @return com.tomato.common.api.CommonResult
	 * @description: 分配角色
	 * @author wujs
	 * @date 2021/12/19 21:55
	 */
	public CommonResult saveUserRole(BigDecimal id, Object roleIds) {

		try {

			//1、删除旧的用户-角色关系数据
			sysUserRoleService.getBaseMapper().delete(
					new QueryWrapper<SysUserRole>().eq("user_id", id));
			//2、保存新的用户-角色关系数据
			List<Integer> list = ObjectCastUtil.toList(roleIds, Integer.class);
			ArrayList<SysUserRole> userRoles = new ArrayList<>();
			for (Integer roleId : list) {
				SysUserRole userRole = new SysUserRole();
				userRole.setRoleId(new BigDecimal(roleId));
				userRole.setUserId(id);
				userRoles.add(userRole);
			}

			sysUserRoleService.saveBatch(userRoles);
			//缓存用户_角色信息
			cacheUserRole(id, list);
		} catch (Exception e) {
			e.printStackTrace();
			return CommonResult.failed("分配角色失败：" + e.getMessage());
		}
		return CommonResult.success("分配角色成功");
	}

	//缓存更改的用户_角色信息
	private void cacheUserRole(BigDecimal id, List<Integer> list) {
		//查出这个用户的角色信息
		List<SysRole> sysRoles = sysRoleService.getBaseMapper().selectBatchIds(list.stream().map(it -> new BigDecimal(it)).collect(Collectors.toList()));
		redisUtil.del(RedisConstant.USER_ROLE_LIST + id);
		redisUtil.set(RedisConstant.USER_ROLE_LIST + id, sysRoles);
	}

	public void register(SysUserVo sysUserVo) {
		SysUser sysUser = new SysUser();
		sysUser.setCreateTime(new Date());
		sysUser.setId(sequenceMapper.getSeq("seq_sys_user"));
		sysUser.setPasswd(passwordEncoderService.encoder(SysConstant.DEFAULT_PASSWORD));
		sysUser.setName(sysUserVo.getPhone());
		sysUser.setStatus(SysConstant.STATUS_USE);
		sysUser.setIsDeleted(SysConstant.NO_DELETE);
		sysUser.setRemark("手机号码注册");
		sysUser.setPhone(sysUserVo.getPhone());
		sysUser.setRealName(sysUserVo.getPhone());

		try {
			saveOrUpdate(sysUser);
			//默认角色
			saveUserRole(sysUser.getId(), Arrays.asList(SysConstant.DEFAULT_ROLE_ID));
			dingMsgUtil.sendMsg("用户:" + sysUserVo.getPhone() + " 注册成功;注册时间:" + DateUtil.toStr("yyyy-MM-dd HH:mm:ss", new Date()));
		} catch (Exception e) {
			e.printStackTrace();
		}

	}
}
