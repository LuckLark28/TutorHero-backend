package com.seahigh.tutorheroes.common.vo;

public class BaseVO {

	/**
	 * id
	 */
	protected String id;

	/**
	 * 创建时间
	 */
	protected Long timeCreated;

	/**
	 * 更新时间
	 */
	protected Long timeUpdated;

	protected Long timeDeleted;

	public Long getTimeCreated() {
		return timeCreated;
	}

	public void setTimeCreated(Long timeCreated) {
		this.timeCreated = timeCreated;
	}

	public Long getTimeUpdated() {
		return timeUpdated;
	}

	public void setTimeUpdated(Long timeUpdated) {
		this.timeUpdated = timeUpdated;
	}

	public Long getTimeDeleted() {
		return timeDeleted;
	}

	public void setTimeDeleted(Long timeDeleted) {
		this.timeDeleted = timeDeleted;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	@Override
	public String toString() {
		return "BaseVO{" +
				"timeCreated=" + timeCreated +
				", timeUpdated=" + timeUpdated +
				", timeDeleted=" + timeDeleted +
				'}';
	}
}
