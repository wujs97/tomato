package com.tomato.tomatoadmin;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.*;
import java.util.stream.Collectors;

@SpringBootTest
class TomatoAdminApplicationTests {

	@Test
	void contextLoads() {
		lotteryTicket(66);
	}


	/**
	 * 向list里生成count个随机数，随机数的范围[start,end)
	 */
	public static void randomNumber(List<Integer> list, int count, int start, int end) {
		Random r = new Random();
		int temp = 0;
		while (temp != count) {
			//生成1个start到end的随机数,不包括end
			int randomNumber = r.ints(1, start, end).findFirst().getAsInt();
			if (!list.contains(randomNumber)) {
				list.add(randomNumber);
				temp++;
			}
		}
	}

	/**
	 * 大乐透模拟号码
	 */
	public static void lotteryTicket(int amount) {
		for (int i = 1; i <= amount; i++) {
			List<Integer> list = new ArrayList<>();
			randomNumber(list, 5, 1, 36);
			Collections.sort(list);
			randomNumber(list, 2, 1, 13);
			if (list.get(5) > list.get(6)) {
				int temp = list.get(5);
				list.set(5, list.get(6));
				list.set(6, temp);
			}
			System.out.println("大乐透第" + i + "注： " + list.stream().map(String::valueOf).collect(Collectors.joining(", ")));
		}
	}

	/**
	 * 双色球模拟号码
	 */
	public static void twoColorBall(int amount) {
		for (int i = 1; i <= amount; i++) {
			List<Integer> list = new ArrayList<>();
			randomNumber(list, 6, 1, 34);
			Collections.sort(list);
			randomNumber(list, 1, 1, 17);
			System.out.println("双色球第" + i + "注：" + list.stream().map(v -> String.valueOf(v)).collect(Collectors.joining(", ")));
		}
	}
}

