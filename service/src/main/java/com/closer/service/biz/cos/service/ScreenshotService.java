package com.closer.service.biz.cos.service;


public interface ScreenshotService {

   /**
    * 生成并上传截图
    * @param webUrl 网页地址
    * @return 截图URL
    */
    String generateAndUploadScreenshot(String webUrl);
}
