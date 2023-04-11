package com.seahigh.tutorheroes.common.database.VO;

import java.util.List;

public class PageVO<T> {

    private Long current;

    private Long total;

    private List<T> list;

    public Long getCurrent() {
        return current;
    }

    public void setCurrent(Long current) {
        this.current = current;
    }

    public Long getTotal() {
        return total;
    }

    public void setTotal(Long total) {
        this.total = total;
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
                "current=" + current +
                ", total=" + total +
                ", list=" + list +
                '}';
    }
}
