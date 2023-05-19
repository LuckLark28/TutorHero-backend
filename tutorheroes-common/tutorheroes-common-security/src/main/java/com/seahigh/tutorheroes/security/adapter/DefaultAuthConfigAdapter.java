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
	 * 外部直接调用接口，无需登录权限 unwanted auth
	 */
	private static final String EXTERNAL_URI = "/**/auth/**";

	private static final String[] PAYMENT_NOTIFY = {"/payment/alipay/notify"};


	@Override
	public List<String> pathPatterns() {
		return Collections.singletonList("/*");
	}

	@Override
	public List<String> excludePathPatterns(String... paths) {
		List<String> arrayList = new ArrayList<>();
		arrayList.add(FEIGN_INSIDER_URI);
		arrayList.add(EXTERNAL_URI);
		arrayList.addAll(Arrays.asList(PAYMENT_NOTIFY));
		arrayList.addAll(Arrays.asList(paths));
		return arrayList;
	}
}
