package com.tomato.common.utils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * @ClassName: ObjectCastUtil
 * @Author: wujs
 * @Time: 2021/12/10 22:33
 */
public class ObjectCastUtil {
    public static <T> List<T> toList(Object obj, Class<T> clazz) {
        List<T> result = new ArrayList<T>();
        if (obj instanceof List<?>) {
            for (Object o : (List<?>) obj) {
                result.add(clazz.cast(o));
            }
            return result;
        }
        return new ArrayList<>();
    }

    /**
     * @param obj
     * @param clazz
     * @return java.util.List<T>
     * @description: Object 转 实体
     * @author wujs
     * @date 2022/1/1 22:55
     */
    public static <T> List<T> toEntityList(Object obj, Class<T> clazz) {

        if (obj == null) {
            return new ArrayList<T>();
        }
        List<T> result = new ArrayList<T>();
        for (Object o : (List<?>) obj) {
            String jsonObject = JSON.toJSONString(o);
            T t = JSONObject.parseObject(jsonObject, clazz);
            result.add(t);
        }
        return result;
    }
}
