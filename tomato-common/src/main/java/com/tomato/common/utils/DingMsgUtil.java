package com.tomato.common.utils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.aliyun.dingtalkconnector_1_0.Client;
import com.aliyun.dingtalkconnector_1_0.models.SyncDataRequest;
import com.aliyun.dingtalkconnector_1_0.models.SyncDataResponse;
import com.aliyun.dingtalkoauth2_1_0.models.GetAccessTokenRequest;
import com.aliyun.dingtalkoauth2_1_0.models.GetAccessTokenResponse;
import com.aliyun.tea.*;
import com.aliyun.teautil.models.*;
import com.aliyun.dingtalkconnector_1_0.models.SyncDataRequest.*;
import com.aliyun.dingtalkconnector_1_0.models.*;
import com.aliyun.teaopenapi.models.*;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.net.URLEncoder;
import java.util.Arrays;
import java.util.Date;

import com.tomato.common.constant.RedisConstant;
import org.apache.commons.codec.binary.Base64;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/***
 * @Description: 发送钉钉机器人消息
 * @Author: wujs
 * @Date: 2022-1-27 14:27
 */
@Component
public class DingMsgUtil {
    Logger logger = LoggerFactory.getLogger(DingMsgUtil.class);

    @Autowired
    private RedisUtil redisUtil;

    /*// 微应用ID
    @Value("${ding.app_id}")
    private String APP_ID;

    // 微应用AppKey
    @Value("${ding.app_key}")
    private String APP_KEY;

    // 微应用AppSecret
    @Value("${ding.app_secret}")
    private String APP_SECRET;

    // 连接器触发事件ID
    @Value("${ding.trigger_id}")
    private String TRIGGER_ID;

    // 钉钉机器人发动消息的accessToken
    @Value("${ding.access_token}")
    private String ACCESS_TOKEN;

    //钉钉机器人里面的加签
    @Value("${ding.ding_sign}")
    private String DING_SIGN;*/
    // 微应用ID
    private String APP_ID = "1452085654";
    // 微应用AppKey
    private String APP_KEY = "dingvqhtwenfbxhseon6";
    // 微应用AppSecret
    private String APP_SECRET = "fqECKar5RkNObDGqIoRaqMO44dfzBEzjm1HnqIrOSd5RLE_9AgkpMrlOh3B75AbD";
    // 连接器触发事件ID
    private String TRIGGER_ID = "G-TRI-101965932847213DF5B1000Z";
    // 钉钉机器人发动消息的accessToken
    private String ACCESS_TOKEN = "e7df918a5237b0b7ab8f8f89199ea5185a63d6478d81e63793a447c8660f0d5f";

    //钉钉机器人里面的加签
    private String DING_SIGN = "SECc950fa016f133ed0ee0ae55163417e712962ca6e68e2fe105c099f03176c9a08";



    public void sendMsg(String msg) {
        try {
            sendMSG(APP_ID, getAccessToken(APP_KEY, APP_SECRET), TRIGGER_ID, msg(msg));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * @param appKey：微应用的appKey
     * @param appSecret：微应用的appSecret
     * @return accessToken
     */
    private String getAccessToken(String appKey, String appSecret) throws Exception {
        Object object = redisUtil.get(RedisConstant.DING_APPKEY_APPSECRET + appKey + appSecret);
        if (null == object) {
            Config config = new Config();
            config.protocol = "https";
            config.regionId = "central";
            com.aliyun.dingtalkoauth2_1_0.Client client = new com.aliyun.dingtalkoauth2_1_0.Client(config);
            GetAccessTokenRequest accessTokenRequest = new GetAccessTokenRequest()
                    .setAppKey(appKey)
                    .setAppSecret(appSecret);
            GetAccessTokenResponse accessToken = client.getAccessToken(accessTokenRequest);
            String token = accessToken.getBody().getAccessToken();
            redisUtil.set(RedisConstant.DING_APPKEY_APPSECRET + appKey + appSecret, token, RedisConstant.DING_TOKEN_EXPIRE);
            return token;
        }
        return object.toString();
    }

    /**
     * @param appId：发起调用的微应用ID
     * @param accessToken：接口调用凭证
     * @param sriggerId：触发事件ID
     * @param msg：消息内容
     */
    private void sendMSG(String appId, String accessToken, String sriggerId, String msg) throws Exception {
        Config config = new Config();
        config.protocol = "https";
        config.regionId = "central";
        Client client = new Client(config);
        SyncDataHeaders syncDataHeaders = new SyncDataHeaders();
        syncDataHeaders.xAcsDingtalkAccessToken = accessToken;
        SyncDataRequestTriggerDataList triggerDataList = new SyncDataRequestTriggerDataList()
                .setTriggerId(sriggerId)
                .setJsonData(msg)
                .setDataGmtCreate(new Date().getTime())
                .setDataGmtModified(new Date().getTime())
                .setAction("add");
        SyncDataRequest syncDataRequest = new SyncDataRequest()
                .setTriggerDataList(Arrays.asList(
                        triggerDataList
                ))
                .setAppId(appId);
        try {
            SyncDataResponse response = client.syncDataWithOptions(syncDataRequest, syncDataHeaders, new RuntimeOptions());
            logger.info("钉钉机器人发送成功响应:" + JSON.toJSONString(response, true));
            System.out.println();
        } catch (TeaException err) {
            if (!com.aliyun.teautil.Common.empty(err.code) && !com.aliyun.teautil.Common.empty(err.message)) {
                // err 中含有 code 和 message 属性，可帮助开发定位问题
                logger.error("钉钉机器人发送失败响应:" + JSON.toJSONString(err.getData(), true));
            }
        } catch (Exception _err) {
            TeaException err = new TeaException(_err.getMessage(), _err);
            if (!com.aliyun.teautil.Common.empty(err.code) && !com.aliyun.teautil.Common.empty(err.message)) {
                // err 中含有 code 和 message 属性，可帮助开发定位问题
                logger.error("钉钉机器人发送失败响应:" + JSON.toJSONString(err.getData(), true));

            }
        }
    }

    private String msg(String message) {
        JSONObject msg = new JSONObject();
        JSONObject markdown = new JSONObject();
        markdown.put("text", "## 业务报警    \n" + message);
        markdown.put("title", "业务报警");
        msg.put("accessToken", ACCESS_TOKEN);
        msg.put("msgType", "markdown");
        msg.put("markdown", markdown);
        logger.info("发送消息:" + msg.toJSONString());
        return msg.toJSONString();
    }
}
