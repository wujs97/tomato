package com.tomato.tomatobean;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

@SpringBootTest
class TomatoBeanApplicationTests {

	@Test
	void contextLoads() {
/*        List<List<BigDecimal>> lists = dealCategoryIdsToList("[[1],[2,3],[2,5,6]]");
        System.out.println(lists.toString());*/
		/*testSubString("1010");*/
		System.out.println(twoPoint(new BigDecimal(333)));
	}

	private List<List<BigDecimal>> dealCategoryIdsToList(String categoryIds) {

		String str = categoryIds.substring(1, categoryIds.lastIndexOf("]")).replaceAll(" ", "");
		String[] split = str.split("],");
		ArrayList<List<BigDecimal>> list = new ArrayList<>();
		for (String s : split) {
			String ids = s.substring(1, s.length());
			String[] split1 = ids.split(",");
			ArrayList<BigDecimal> bigDecimals = new ArrayList<>();
			for (String s1 : split1) {
				bigDecimals.add(new BigDecimal(s1));
			}
			list.add(bigDecimals);
		}
		return list;
	}

	private void testSubString(String str) {
		System.out.println(str.substring(0, 1));
		System.out.println(str.substring(1, 2));
		System.out.println(str.substring(2, 3));
		System.out.println(str.substring(3, 4));


		System.out.println(str.startsWith("1"));
		System.out.println(str.startsWith("1", 1));
		System.out.println(str.startsWith("1", 2));
		System.out.println(str.endsWith("1"));


	}
	private String twoPoint(Object object) {
		if (null == object) {
			return "";
		}
		if (!(object instanceof BigDecimal)) {
			return object + "";
		}
		DecimalFormat decimalFormat = new DecimalFormat("#.00");
		BigDecimal decimal = new BigDecimal(object.toString());

		return decimalFormat.format(decimal);
	}

}
