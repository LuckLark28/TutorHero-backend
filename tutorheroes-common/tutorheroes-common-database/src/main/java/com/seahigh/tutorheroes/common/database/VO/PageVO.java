package com.seahigh.tutorheroes.common.database.VO;

import java.util.List;

public class PageVO<T> {

    private Long pageNumber;

    private Long totalCount;

    private List<T> list;

    public Long getPageNumber() {
        return pageNumber;
    }

    public void setPageNumber(Long pageNumber) {
        this.pageNumber = pageNumber;
    }

    public Long getTotalCount() {
        return totalCount;
    }

    public void setTotalCount(Long totalCount) {
        this.totalCount = totalCount;
    }

    public List<T> getList() {
        return list;
    }

    public void setList(List<T> list) {
        this.list = list;
    }

    @Override
    public String toString() {
        return "PageVO{" +
                "pageNumber=" + pageNumber +
                ", totalCount=" + totalCount +
                ", list=" + list +
                '}';
    }
}
