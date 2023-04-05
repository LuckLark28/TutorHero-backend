package com.seahigh.tutorheroes.common.database.DTO;

import com.seahigh.tutorheroes.common.utils.PrincipalUtil;

import javax.validation.constraints.NotNull;
import java.util.Arrays;

public class PageDTO {

    public static final String ASC = "ASC";
    public static final String DESC = "DESC";
    public static final Integer MAX_PAGE_SIZE = 500;

    @NotNull(message = "当前页不能为空")
    private Integer pageNum;

    @NotNull(message = "每页条数不能为空")
    private Integer pageSize;

    /**
     * 排序字段数组，用逗号分割
     */
    private String[] columns;

    /**
     * 排序方式数组，用逗号分割, ASC 正序, DESC 倒序
     */
    private String[] orders;

    public Integer getPageNum() {
        return pageNum;
    }

    public Integer getPageSize() {
        this.pageSize = pageSize > MAX_PAGE_SIZE ? MAX_PAGE_SIZE : pageSize;
        return this.pageSize;
    }

    public String getOrderBy() {
        return order(this.columns, this.orders);
    }

    public void setPageNum(Integer pageNum) {
        this.pageNum = pageNum;
    }

    public void setPageSize(Integer pageSize) {
        this.pageSize = pageSize;
    }

    public void setColumns(String[] columns) {
        this.columns = columns;
    }

    public void setOrders(String[] orders) {
        this.orders = orders;
    }

    public String[] getColumns() {
        return columns;
    }

    public String[] getOrders() {
        return orders;
    }

    public static String order(String[] columns, String[] orders) {

        if (columns == null || columns.length == 0) {
            return "";
        }

        StringBuilder stringBuilder = new StringBuilder();

        for (int x = 0; x < columns.length; x++) {

            String column = columns[x];
            String order;

            if (orders != null && orders.length > x) {
                order = orders[x].toUpperCase();
                if (!(order.equals(ASC) || order.equals(DESC))) {
                    throw new IllegalArgumentException("非法的排序策略：" + column);
                }
            }else {
                order = ASC;
            }

            // 判断列名称的合法性，防止SQL注入。只能是【字母，数字，下划线】
            if (PrincipalUtil.isField(column)) {
                throw new IllegalArgumentException("非法的排序字段名称：" + column);
            }

            // 驼峰转换为下划线
            column = humpConversionUnderscore(column);

            if (x != 0) {
                stringBuilder.append(", ");
            }
            stringBuilder.append("`").append(column).append("` ").append(order);
        }
        return stringBuilder.toString();
    }

    public static String humpConversionUnderscore(String value) {
        StringBuilder stringBuilder = new StringBuilder();
        char[] chars = value.toCharArray();
        for (char character : chars) {
            if (Character.isUpperCase(character)) {
                stringBuilder.append("_");
                character = Character.toLowerCase(character);
            }
            stringBuilder.append(character);
        }
        return stringBuilder.toString();
    }

    @Override
    public String toString() {
        return "PageDTO{" +
                "pageNum=" + pageNum +
                ", pageSize=" + pageSize +
                ", columns=" + Arrays.toString(columns) +
                ", orders=" + Arrays.toString(orders) +
                '}';
    }
}
