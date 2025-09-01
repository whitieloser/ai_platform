package com.closer.service.api;

import com.closer.service.biz.app.dto.AppAddRequest;
import com.closer.service.biz.app.dto.AppAdminUpdateRequest;
import com.closer.service.biz.app.dto.AppQueryRequest;
import com.closer.service.biz.app.dto.AppUpdateRequest;
import com.closer.service.biz.app.dto.vo.AppVO;
import com.closer.service.biz.user.dto.vo.LoginUserVO;
import com.closer.service.support.annotation.AuthCheck;
import com.closer.service.support.common.BaseResponse;
import com.closer.service.support.common.DeleteRequest;
import com.closer.service.support.common.ResultUtils;
import com.closer.service.support.constant.UserConstant;
import com.mybatisflex.core.paginate.Page;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.beans.factory.annotation.Autowired;
import com.closer.service.biz.app.service.AppService;
import org.springframework.web.bind.annotation.RestController;

import static com.closer.service.support.constant.UserConstant.USER_LOGIN_STATE;

/**
 * 应用 控制层。
 *
 * @author closer
 */
@RestController
@RequestMapping("/app")
public class AppController {

    private final AppService appService;

    public AppController(@Autowired AppService appService) {
        this.appService = appService;
    }

    @PostMapping("/add")
    public BaseResponse<Long> addApp(@RequestBody AppAddRequest params, HttpServletRequest  request){
        var userObj = request.getSession().getAttribute(USER_LOGIN_STATE);
        var loginUser = (LoginUserVO) userObj;
        var result = appService.addApp(params, loginUser);
        return ResultUtils.success(result);
    }

    @PostMapping("/update")
    public BaseResponse<Boolean> updateApp(@RequestBody AppUpdateRequest params,HttpServletRequest  request){
        var userObj = request.getSession().getAttribute(USER_LOGIN_STATE);
        var loginUser = (LoginUserVO) userObj;
        var result = appService.updateApp(params, loginUser);
        return ResultUtils.success(result);
    }

    @PostMapping("/delete")
    public BaseResponse<Boolean> deleteApp(@RequestBody DeleteRequest params, HttpServletRequest  request){
        var userObj = request.getSession().getAttribute(USER_LOGIN_STATE);
        var loginUser = (LoginUserVO) userObj;
        var result = appService.delete(params,loginUser);
        return ResultUtils.success(result);
    }

    @GetMapping("/get/vo")
    public BaseResponse<AppVO> getAppVOById( Long id){
        var result = appService.getAppVO(id);
        return ResultUtils.success(result);
    }

    @PostMapping("/my/list/page/vo")
    public BaseResponse<Page<AppVO>> getMyAppVOByPage(@RequestBody AppQueryRequest params, HttpServletRequest  request){
        var userObj = request.getSession().getAttribute(USER_LOGIN_STATE);
        var loginUser = (LoginUserVO) userObj;
        var result = appService.getMyAppVOByPage(params, loginUser);
        return ResultUtils.success(result);
    }

    @PostMapping("/good/list/page/vo")
    public BaseResponse<Page<AppVO>> listGoodAppVOByPage(@RequestBody AppQueryRequest params){
        var result = appService.getGoodAppVOByPage(params);
        return ResultUtils.success(result);
    }

    /**
     * 管理员删除应用
     *
     * @param params 删除请求
     * @return 删除结果
     */
    @PostMapping("/admin/delete")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Boolean> deleteAppByAdmin(@RequestBody DeleteRequest params) {
        var result = appService.deleteByAdmin(params);
        return ResultUtils.success(result);
    }

    /**
     * 管理员更新应用
     *
     * @param params 更新请求
     * @return 更新结果
     */
    @PostMapping("/admin/update")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Boolean> updateAppByAdmin(@RequestBody AppAdminUpdateRequest params) {
        var result = appService.updateByAdmin(params);
        return ResultUtils.success(result);
    }

    /**
     * 管理员分页获取应用列表
     *
     * @param params 查询请求
     * @return 应用列表
     */
    @PostMapping("/admin/list/page/vo")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Page<AppVO>> listAppVOByPageByAdmin(@RequestBody AppQueryRequest params) {

        var result = appService.listAppVOByPageByAdmin(params);
        return ResultUtils.success(result);
    }

    /**
     * 管理员根据 id 获取应用详情
     *
     * @param id 应用 id
     * @return 应用详情
     */
    @GetMapping("/admin/get/vo")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<AppVO> getAppVOByIdByAdmin(long id) {
        var result = appService.getAppVO(id);
        return ResultUtils.success(result);
    }


}
