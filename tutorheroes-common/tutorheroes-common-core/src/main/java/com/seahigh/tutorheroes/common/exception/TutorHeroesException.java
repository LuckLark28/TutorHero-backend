package com.seahigh.tutorheroes.common.exception;

import com.seahigh.tutorheroes.common.response.ResponseEnum;

/**
 * @author FrozenWatermelon
 * @date 2020/7/11
 */
public class TutorHeroesException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	private Object object;

	private ResponseEnum responseEnum;

	public TutorHeroesException(String msg) {
		super(msg);
	}

	public TutorHeroesException(String msg, Object object) {
		super(msg);
		this.object = object;
	}

	public TutorHeroesException(String msg, Throwable cause) {
		super(msg, cause);
	}


	public TutorHeroesException(ResponseEnum responseEnum) {
		super(responseEnum.getMsg());
		this.responseEnum = responseEnum;
	}

	public TutorHeroesException(ResponseEnum responseEnum, Object object) {
		super(responseEnum.getMsg());
		this.responseEnum = responseEnum;
		this.object = object;
	}


	public Object getObject() {
		return object;
	}

	public ResponseEnum getResponseEnum() {
		return responseEnum;
	}

}
