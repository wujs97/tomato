package com.tomato.tomatobean.entity.vo;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * @ClassName: SysMenuVo
 * @Author: wujs
 * @Time: 2021/12/12 15:20
 */
@Data
@Getter
@Setter
public class SysMenuVo implements Serializable {
    private Long id;
    private Long parentId;
    private String title;
    private String name;
    private String level;
    private Integer orderNum;
}
