package com.seahigh.tutorheroes.security.adapter;

import com.seahigh.tutorheroes.common.feign.FeignInsideAuthConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class DefaultAuthConfigAdapter implements AuthConfigAdapter {

	private static final Logger logger = LoggerFactory.getLogger(DefaultAuthConfigAdapter.class);

	public DefaultAuthConfigAdapter() {
		logger.info("not implement other AuthConfigAdapter, use DefaultAuthConfigAdapter... all url need auth...");
	}

	/**
	 * 内部直接调用接口，无需登录权限
	 */
	private static final String FEIGN_INSIDER_URI = FeignInsideAuthConfig.FEIGN_INSIDE_URL_PREFIX + "/insider/**";

	/**
	 * 后台管理系统调用接口
	 */
	private static final String BACKSTAGE_URI = "/**/backstage/**";

	/**
	 * 外部直接调用接口，无需登录权限 unwanted auth
	 */
	private static final String UA = "/**/ua/**";

	@Override
	public List<String> pathPatterns() {
		return Collections.singletonList("/*");
	}

	@Override
	public List<String> excludePathPatterns(String... paths) {
		List<String> arrayList = new ArrayList<>();
		arrayList.add(FEIGN_INSIDER_URI);
		arrayList.add(UA);
		arrayList.addAll(Arrays.asList(paths));
		return arrayList;
	}

	@Override
	public String backstagePathPattern() {
		return BACKSTAGE_URI;
	}
}
