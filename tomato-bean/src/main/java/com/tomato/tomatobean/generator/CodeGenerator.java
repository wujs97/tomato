package com.tomato.tomatobean.generator;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.baomidou.mybatisplus.generator.AutoGenerator;
import com.baomidou.mybatisplus.generator.InjectionConfig;
import com.baomidou.mybatisplus.generator.config.*;
import com.baomidou.mybatisplus.generator.config.po.TableInfo;
import com.baomidou.mybatisplus.generator.config.rules.DateType;
import com.baomidou.mybatisplus.generator.config.rules.NamingStrategy;
import com.baomidou.mybatisplus.generator.engine.FreemarkerTemplateEngine;

import java.util.ArrayList;
import java.util.List;

/**
 * @program: tomato
 * @description: 代码生成器
 * @author: wujs
 * @create: 2021-09-16 14:08
 */
public class CodeGenerator {

	public static void main(String[] args) {
		// 代码生成器
		AutoGenerator mpg = new AutoGenerator();

		// 全局配置
		GlobalConfig gc = new GlobalConfig();
		final String projectPath = System.getProperty("user.dir");
		gc.setOutputDir(projectPath + "/tomato-bean/src/main/java");
		gc.setAuthor("wujs");
		gc.setOpen(false);

		gc.setFileOverride(true);//是否覆盖
		gc.setServiceName("%sService");//去除Service的I前缀
		gc.setIdType(IdType.INPUT);//主键类型
		gc.setDateType(DateType.ONLY_DATE);//日期类型

		// gc.setSwagger2(true); 实体属性 Swagger2 注解
		mpg.setGlobalConfig(gc);

		// 数据源配置
		DataSourceConfig dsc = new DataSourceConfig();
		// dsc.setSchemaName("public");
		dsc.setDriverName("com.mysql.jdbc.Driver");

		dsc.setUrl("jdbc:mysql://rm-2vcn68fi975dnskdl1o.mysql.cn-chengdu.rds.aliyuncs.com:3306/tomato?useUnicode=true&useSSL=false&characterEncoding=utf8");
		dsc.setUsername("root");
		dsc.setPassword("Wujs123@");

	/*	dsc.setUrl("jdbc:mysql://1.14.17.46:3306/tomato-goods?useUnicode=true&useSSL=false&characterEncoding=utf8");
		dsc.setUsername("tomato-goods");
		dsc.setPassword("iz4dwFwsY3zjxxdp");*/


		mpg.setDataSource(dsc);

		// 包配置
		final PackageConfig pc = new PackageConfig();
		pc.setParent("com.tomato.tomatobean");
		mpg.setPackageInfo(pc);

		// 自定义配置
		InjectionConfig cfg = new InjectionConfig() {
			@Override
			public void initMap() {
				// to do nothing
			}
		};

		// 如果模板引擎是 freemarker
		String templatePath = "/templates/mapper.xml.ftl";
		// 如果模板引擎是 velocity
		// String templatePath = "/templates/mapper.xml.vm";

		// 自定义Service模板 文件名
		gc.setServiceName("%sService");

		// 配置模板
		TemplateConfig templateConfig = new TemplateConfig();

		// 关闭原有生成
		templateConfig.setService(null);
		templateConfig.setServiceImpl(null);


		// 下面这行自定义Service类，因为自带模板的是Service接口+实现类，这里只想要Service类，不想要接口，所以自定义Service模板
		String serviceTemplatePath = "/templates/vm/myService.java.vm";

		// 自定义输出配置
		List<FileOutConfig> focList = new ArrayList<FileOutConfig>();
		// 自定义Service类
		focList.add(new FileOutConfig(serviceTemplatePath) {
			@Override
			public String outputFile(TableInfo tableInfo) {
				// 自定义输出文件名 ， 如果你 Entity 设置了前后缀、此处注意 xml 的名称会跟着发生变化！！
				return projectPath + "/tomato-bean/src/main/java/com/tomato/tomatobean/service/" + pc.getModuleName()
						+ "/" + tableInfo.getEntityName() + "Service" + StringPool.DOT_JAVA;

			}
		});
		//xml文件输出位置
		focList.add(new FileOutConfig(templatePath) {
			@Override
			public String outputFile(TableInfo tableInfo) {
				// 自定义输出文件名 ， 如果你 Entity 设置了前后缀、此处注意 xml 的名称会跟着发生变化！！
				return projectPath + "/tomato-bean/src/main/resources/mapper/" + pc.getModuleName()
						+ "/" + tableInfo.getEntityName() + "Mapper" + StringPool.DOT_XML;
			}
		});
        /*
        cfg.setFileCreate(new IFileCreate() {
            @Override
            public boolean isCreate(ConfigBuilder configBuilder, FileType fileType, String filePath) {
                // 判断自定义文件夹是否需要创建
                checkDir("调用默认方法创建的目录，自定义目录用");
                if (fileType == FileType.MAPPER) {
                    // 已经生成 mapper 文件判断存在，不想重新生成返回 false
                    return !new File(filePath).exists();
                }
                // 允许生成模板文件
                return true;
            }
        });
        */
		cfg.setFileOutConfigList(focList);
		mpg.setCfg(cfg);


		// 配置自定义输出模板
		//指定自定义模板路径，注意不要带上.ftl/.vm, 会根据使用的模板引擎自动识别
		// templateConfig.setEntity("templates/entity2.java");
		// templateConfig.setService();
		// templateConfig.setController();

		templateConfig.setXml(null);
		mpg.setTemplate(templateConfig);


		// 策略配置
		StrategyConfig strategy = new StrategyConfig();
		//不做任何改变,不使用驼峰命名
		//strategy.setColumnNaming(NamingStrategy.no_change);
		strategy.setNaming(NamingStrategy.underline_to_camel);
		//strategy.setColumnNaming(NamingStrategy.underline_to_camel);
		//strategy.setSuperEntityClass("你自己的父类实体,没有就不用设置!");
		strategy.setEntityLombokModel(true);//lombak
		strategy.setRestControllerStyle(true);
		// 公共父类
		//strategy.setSuperControllerClass("你自己的父类控制器,没有就不用设置!");
		// 写于父类中的公共字段
		//strategy.setSuperEntityColumns("id");
		strategy.setInclude("ums_member_level");
		//	strategy.setControllerMappingHyphenStyle(true);
		// @TableName注解
		strategy.setEntityTableFieldAnnotationEnable(true);
		mpg.setStrategy(strategy);
		mpg.setTemplateEngine(new FreemarkerTemplateEngine());
		mpg.execute();
	}


}
