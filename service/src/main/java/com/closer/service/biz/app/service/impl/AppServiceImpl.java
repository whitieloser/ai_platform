package com.closer.service.biz.app.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.closer.service.biz.ai.core.AiCodeGeneratorFacade;
import com.closer.service.biz.ai.enums.CodeGenTypeEnum;
import com.closer.service.biz.app.dto.AppAddRequest;
import com.closer.service.biz.app.dto.AppAdminUpdateRequest;
import com.closer.service.biz.app.dto.AppQueryRequest;
import com.closer.service.biz.app.dto.AppUpdateRequest;
import com.closer.service.biz.app.dto.vo.AppVO;
import com.closer.service.biz.app.validator.AppValidator;
import com.closer.service.biz.user.dto.vo.LoginUserVO;
import com.closer.service.biz.user.dto.vo.UserVO;
import com.closer.service.biz.user.entity.User;
import com.closer.service.biz.user.service.UserService;
import com.closer.service.support.common.DeleteRequest;
import com.closer.service.support.constant.AppConstant;
import com.closer.service.support.exception.BusinessException;
import com.closer.service.support.exception.ErrorCode;
import com.closer.service.support.exception.ThrowUtils;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import com.closer.service.biz.app.entity.App;
import com.closer.service.repository.AppMapper;
import com.closer.service.biz.app.service.AppService;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 应用 服务层实现。
 *
 * @author closer
 */
@Service
public class AppServiceImpl extends ServiceImpl<AppMapper, App>  implements AppService{

    private final AppValidator validator;

    private final UserService userService;

    private final AiCodeGeneratorFacade genCode;

    public AppServiceImpl(AppValidator validator, UserService userService,AiCodeGeneratorFacade genCode) {
        this.validator = validator;
        this.userService = userService;
        this.genCode = genCode;
    }


    @Override
    public long addApp(AppAddRequest params, LoginUserVO loginUser) {

        var initPrompt = params.getInitPrompt();
        ThrowUtils.throwIf(StrUtil.isBlank(initPrompt), ErrorCode.PARAMS_ERROR, "初始化 prompt 不能为空");
        // 构造入库对象
        var app = new App();
        BeanUtil.copyProperties(params, app);
        app.setUserId(loginUser.getId());
        // 应用名称暂时为 initPrompt 前 12 位
        app.setAppName(initPrompt.substring(0, Math.min(initPrompt.length(), 12)));
        // 暂时设置为多文件生成
        app.setCodeGenType(CodeGenTypeEnum.MULTI_FILE.getValue());
        // 插入数据库
        var result =this.save(app);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);
        return app.getId();
    }

    @Override
    public boolean updateApp(AppUpdateRequest params, LoginUserVO loginUser) {
        var oldApp = this.getById(params.getId());
        validator.validateUpdate(params,loginUser.getId(),oldApp);
        var app = new App();
        app.setId(params.getId());
        app.setAppName(params.getAppName());
        //设置编辑时间
        app.setEditTime(LocalDateTime.now());
        var result = this.updateById(app);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);
        return true;
    }

    @Override
    public boolean delete(DeleteRequest params, LoginUserVO loginUser) {
        var oldApp = this.getById(params.getId());
        validator.validateDelete(params,loginUser,oldApp);
        return this.removeById(params.getId());
    }

    @Override
    public AppVO getAppVO(Long id) {
        ThrowUtils.throwIf(id<=0, ErrorCode.PARAMS_ERROR);
        var app = this.getById(id);
        ThrowUtils.throwIf(app==null, ErrorCode.NOT_FOUND_ERROR);
        var appVO = new AppVO();
        BeanUtil.copyProperties(app, appVO);
        // 关联查询用户信息
        var userId = app.getUserId();
        if (userId != null) {
            var user = userService.getById(userId);
            var userVO = userService.getUserVO(user);
            appVO.setUser(userVO);
        }
        return appVO;
    }



    @Override
    public QueryWrapper getQueryWrapper(AppQueryRequest appQueryRequest) {
        if (appQueryRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请求参数为空");
        }
        var id = appQueryRequest.getId();
        var appName = appQueryRequest.getAppName();
        var cover = appQueryRequest.getCover();
        var initPrompt = appQueryRequest.getInitPrompt();
        var codeGenType = appQueryRequest.getCodeGenType();
        var deployKey = appQueryRequest.getDeployKey();
        var priority = appQueryRequest.getPriority();
        var userId = appQueryRequest.getUserId();
        var sortField = appQueryRequest.getSortField();
        var sortOrder = appQueryRequest.getSortOrder();
        return QueryWrapper.create()
                .eq("id", id)
                .like("appName", appName)
                .like("cover", cover)
                .like("initPrompt", initPrompt)
                .eq("codeGenType", codeGenType)
                .eq("deployKey", deployKey)
                .eq("priority", priority)
                .eq("userId", userId)
                .orderBy(sortField, "ascend".equals(sortOrder));
    }

    @Override
    public List<AppVO> getAppVOList(List<App> appList) {
        if (CollUtil.isEmpty(appList)) {
            return new ArrayList<>();
        }
        // 批量获取用户信息，避免 N+1 查询问题
        var userIds = appList.stream()
                .map(App::getUserId)
                .collect(Collectors.toSet());
        var userVOMap = userService.listByIds(userIds).stream()
                .collect(Collectors.toMap(User::getId, userService::getUserVO));
        return appList.stream().map(app -> {
            AppVO appVO = getAppVO(app.getId());
            UserVO userVO = userVOMap.get(app.getUserId());
            appVO.setUser(userVO);
            return appVO;
        }).collect(Collectors.toList());
    }

    @Override
    public Page<AppVO> getMyAppVOByPage(AppQueryRequest params, LoginUserVO loginUser) {
        ThrowUtils.throwIf(params == null, ErrorCode.PARAMS_ERROR);
        //限制每页最大 20 条
        var pageSize = params.getPageSize();
        ThrowUtils.throwIf(params.getPageSize() > 20, ErrorCode.PARAMS_ERROR, "每页最多支持 20 个应用");
        var pageNum = params.getPageNum();
        // 只查询当前用户的应用
        params.setUserId(loginUser.getId());
        var queryWrapper = getQueryWrapper(params);
        var appPage = this.page(Page.of(pageNum, pageSize), queryWrapper);
        Page<AppVO> appVOPage = new Page<>(pageNum, pageSize, appPage.getTotalRow());
        var appVOList = getAppVOList(appPage.getRecords());
        appVOPage.setRecords(appVOList);
        return appVOPage;
    }

    @Override
    public Page<AppVO> getGoodAppVOByPage(AppQueryRequest params) {
        ThrowUtils.throwIf(params == null, ErrorCode.PARAMS_ERROR);
        //限制每页最大 20 条
        var pageSize = params.getPageSize();
        ThrowUtils.throwIf(params.getPageSize() > 20, ErrorCode.PARAMS_ERROR, "每页最多支持 20 个应用");
        var pageNum = params.getPageNum();
        // 只查询精选的应用
        params.setPriority(AppConstant.GOOD_APP_PRIORITY);
        var queryWrapper = getQueryWrapper(params);
        //分页查询
        var appPage = this.page(Page.of(pageNum, pageSize), queryWrapper);
        //数据封装
        Page<AppVO> appVOPage = new Page<>(pageNum, pageSize, appPage.getTotalRow());
        var appVOList = getAppVOList(appPage.getRecords());
        appVOPage.setRecords(appVOList);
        return appVOPage;
    }

    @Override
    public boolean deleteByAdmin(DeleteRequest params) {
        if (params == null || params.getId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        var id = params.getId();
        // 判断是否存在
        var oldApp = this.getById(id);
        ThrowUtils.throwIf(oldApp == null, ErrorCode.NOT_FOUND_ERROR);
        return this.removeById(id);
    }

    @Override
    public boolean updateByAdmin(AppAdminUpdateRequest params) {
        if (params == null || params.getId() == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        long id = params.getId();
        // 判断是否存在
        App oldApp = this.getById(id);
        ThrowUtils.throwIf(oldApp == null, ErrorCode.NOT_FOUND_ERROR);
        App app = new App();
        BeanUtil.copyProperties(params, app);
        // 设置编辑时间
        app.setEditTime(LocalDateTime.now());
        boolean result = this.updateById(app);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);
        return true;
    }

    @Override
    public Page<AppVO> listAppVOByPageByAdmin(AppQueryRequest params) {
        ThrowUtils.throwIf(params == null, ErrorCode.PARAMS_ERROR);
        var pageNum = params.getPageNum();
        var pageSize = params.getPageSize();
        var queryWrapper = this.getQueryWrapper(params);
        var appPage = this.page(Page.of(pageNum, pageSize), queryWrapper);
        // 数据封装
        Page<AppVO> appVOPage = new Page<>(pageNum, pageSize, appPage.getTotalRow());
        var appVOList = this.getAppVOList(appPage.getRecords());
        appVOPage.setRecords(appVOList);
        return appVOPage;
    }

    @Override
    public Flux<String> chatToGenCode(Long appId, String message, LoginUserVO loginUser){
        ThrowUtils.throwIf(appId == null || appId <= 0, ErrorCode.PARAMS_ERROR, "应用 ID 不能为空");
        ThrowUtils.throwIf(StrUtil.isBlank(message), ErrorCode.PARAMS_ERROR, "用户消息不能为空");
        var app = this.getById(appId);
        if (!app.getUserId().equals(loginUser.getId())){
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR,"无权限访问该应用");
        }
        var codeGenType = app.getCodeGenType();
        var codeGenTypeEnum = CodeGenTypeEnum.getEnumByValue(codeGenType);
        if (codeGenTypeEnum == null){
            throw new BusinessException(ErrorCode.SYSTEM_ERROR,"不支持的代码生成类型");
        }
        return genCode.generateAndSaveCodeStream(message,codeGenTypeEnum,appId);
    }

}
