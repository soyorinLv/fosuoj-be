package com.zrx.codesandbox.enums;

import cn.hutool.core.collection.CollectionUtil;
import org.apache.commons.lang3.ObjectUtils;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 代码沙箱运行结果的一个状态
 */
public enum QuestionExecuteResultEnum {

	CompileFailure("编译失败", 6),

	RunException("运行异常", 1),

	ExecuteSuccess("执行成功", 3),

	OutOfTimeException("超时异常", 5);

	private final String text;

	private final Integer value;

	QuestionExecuteResultEnum(String text, Integer value) {
		this.text = text;
		this.value = value;
	}

	/**
	 * 获取值列表
	 * @return
	 */
	public static List<Integer> getValues() {
		return Arrays.stream(values()).map(item -> item.value).collect(Collectors.toList());
	}

	/**
	 * 根据 value 获取枚举
	 * @param value
	 * @return
	 */
	private final static HashSet<Integer> RunTimeErrors= CollectionUtil.newHashSet(7,8,9,10,11,12);

	public static QuestionExecuteResultEnum getEnumByValue(Integer value) {
		if (ObjectUtils.isEmpty(value)) {
			return null;
		}
		// 编译异常：
		if(RunTimeErrors.contains(value)){
			return RunException;
		}
		for (QuestionExecuteResultEnum anEnum : QuestionExecuteResultEnum.values()) {
			if (anEnum.value == value) {
				return anEnum;
			}
		}
		return null;
	}

	public Integer getValue() {
		return value;
	}

	public String getText() {
		return text;
	}

}
