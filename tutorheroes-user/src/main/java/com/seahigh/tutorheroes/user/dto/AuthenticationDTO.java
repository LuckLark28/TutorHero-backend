package com.seahigh.tutorheroes.user.dto;

import javax.validation.constraints.NotNull;

/**
 * 用于登陆传递账号密码
 *
 * @author FrozenWatermelon
 * @date 2020/7/1
 */
public class AuthenticationDTO {
	/**
	 * 邮箱
	 */
	protected String email;

	/**
	 * 手机号
	 */
	protected String phone;

	/**
	 * 验证码
	 */
	protected String verificationCode;

	/**
	 * @see com.seahigh.tutorheroes.common.constants.SystemTypeEnum
	 * 系统类型 0.Web 1.app 2.小程序 3.后台管理端
	 */
	@NotNull(message = "sysType不能为空")
	protected Integer sysType;


	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getPhone() {
		return phone;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}

	public Integer getSysType() {
		return sysType;
	}

	public void setSysType(Integer sysType) {
		this.sysType = sysType;
	}

	public String getVerificationCode() {
		return verificationCode;
	}

	public void setVerificationCode(String verificationCode) {
		this.verificationCode = verificationCode;
	}

	@Override
	public String toString() {
		return "AuthenticationDTO{" +
				"email='" + email + '\'' +
				", phone='" + phone + '\'' +
				", verificationCode='" + verificationCode + '\'' +
				", sysType=" + sysType +
				'}';
	}
}
