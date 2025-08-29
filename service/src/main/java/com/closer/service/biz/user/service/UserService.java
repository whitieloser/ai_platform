package com.closer.service.biz.user.service;

import com.closer.service.biz.user.dto.*;
import com.closer.service.biz.user.dto.vo.LoginUserVO;
import com.closer.service.biz.user.dto.vo.UserVO;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.service.IService;
import com.closer.service.biz.user.entity.User;

import java.util.List;

/**
 * 用户 服务层。
 *
 * @author closer
 */
public interface UserService extends IService<User> {

    /**
     * 用户注册
     *
     * @param params 用户注册信息
     * @return 新用户 id
     */
    long userRegister(UserRegisterRequest params);

    /**
     * 获取加密密码
     * @param userPassword 用户密码
     * @return 加密密码
     */
    String getEncryptPassword(String userPassword);

    /**
     * 获取脱敏的已登录用户信息
     *
     * @return 脱敏后的用户信息
     */
    LoginUserVO getLoginUserVO(User user);

    /**
     * 用户登录
     *
     * @param params 用户登录信息
     * @return 脱敏后的用户信息
     */
    LoginUserVO userLogin(UserLoginRequest params);

    /**
     * 获取脱敏的用户信息
     *
     * @param user 用户
     * @return 脱敏后的用户信息
     */
    UserVO getUserVO(User user);

    /**
     * 获取脱敏的用户信息列表
     *
     * @param userList 用户列表
     * @return 脱敏后的用户信息列表
     */
    List<UserVO> getUserVOList(List<User> userList);

    /**
     * 添加用户
     *
     * @param params 用户信息
     * @return 新用户 id
     */
    long add(UserAddRequest params);

    /**
     * 更新用户
     *
     * @param params 用户信息
     * @return 用户
     */
    boolean updateUser(UserUpdateRequest params);

    /**
     * 分页获取用户列表
     *
     * @param params 查询条件
     * @return 用户列表
     */
    Page<UserVO> listUserVOByPage(UserQueryRequest params);
    /**
     * 获取查询条件
     *
     * @param userQueryRequest 查询条件
     * @return 查询条件
     */
    QueryWrapper getQueryWrapper(UserQueryRequest userQueryRequest);
}
