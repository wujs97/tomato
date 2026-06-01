package com.tomato.file.service;

import com.aliyun.dysmsapi20170525.models.SendSmsRequest;
import com.aliyun.dysmsapi20170525.models.SendSmsResponse;
import com.tomato.common.api.CommonResult;
import com.tomato.common.constant.RedisConstant;
import com.tomato.common.utils.RedisUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class MessageService {

    @Autowired
    private com.aliyun.dysmsapi20170525.Client messageClient;

    @Autowired
    private RedisUtil redisUtil;

    public CommonResult sendMessage(String phone) {
        String code = ((int) ((Math.random() * 9 + 1) * 100000)) + "";

        SendSmsRequest sendSmsRequest = new SendSmsRequest()
                .setPhoneNumbers(phone)
                .setSignName("wujs")
                .setTemplateCode("SMS_232907192")
                .setTemplateParam("{\"code\":\"" + code + "\"}");
        try {
            SendSmsResponse response = messageClient.sendSms(sendSmsRequest);
            System.out.println(response.body.code);
            if ("OK".equals(response.body.code)) {
                redisUtil.set(RedisConstant.USER_LOGIN_PHONE_CODE + phone, code, RedisConstant.PHONE_CODE_EXPIRE);
                return CommonResult.success("发送成功，请注意接收");
            }
            return CommonResult.failed(response.body.message);
        } catch (Exception e) {
            e.printStackTrace();
            return CommonResult.failed("发送失败");
        }
    }
}