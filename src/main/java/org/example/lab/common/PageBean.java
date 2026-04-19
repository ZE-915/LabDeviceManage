package org.example.lab.common;

public class PageBean {
    private Integer page = 1;
    private Integer pageSize = 10;
    private Integer total = 0;
    private Object data;

    public PageBean() {
    }

    public PageBean(Integer page, Integer pageSize) {
        this.page = page;
        this.pageSize = pageSize;
    }

    public Integer getPage() {
        return page;
    }

    public void setPage(Integer page) {
        this.page = page;
    }

    public Integer getPageSize() {
        return pageSize;
    }

    public void setPageSize(Integer pageSize) {
        this.pageSize = pageSize;
    }

    public Integer getTotal() {
        return total;
    }

    public void setTotal(Integer total) {
        this.total = total;
    }

    public Object getData() {
        return data;
    }

    public void setData(Object data) {
        this.data = data;
    }

    public Integer getStart() {
        return (page - 1) * pageSize;
    }

    public Integer getTotalPages() {
        if (total == 0) return 1;
        return (total + pageSize - 1) / pageSize;
    }
}
