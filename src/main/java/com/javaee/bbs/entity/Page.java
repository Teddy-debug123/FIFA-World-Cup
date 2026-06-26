package com.javaee.bbs.entity;

/**
 * @author: tianzihe
 * @date: 2026/4/6 - 14:13
 * @mail: maxtian123@hotmail.com
 * @info:
 */

public class Page {
    private int current =1;
    private int limit=10;
    private int rows;
    private String path;

    public int getCurrent() {
            return current;
        }
    public void setCurrent(int current) {
        if (current >= 1) {
            this.current = current;
        }
    }

    public int getLimit() {
        return limit;
    }

    public void setLimit(int limit) {
        if (limit>=1&&limit<=100) {
            this.limit = limit;
        }
    }

    public int getRows() {
            return rows;
        }

    public void setRows(int rows) {
        if (rows >= 0) {
            this.rows = rows;
        }
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }
    public int getTotal(){
        if (rows%limit==0){
            return rows/limit;
        }else {
            return rows/limit+1;
        }
    }
    public int getFrom(){
        int from=current-2;
        return from < 1 ?1:from;
    }
    public int getTo(){
        int to=current+2;
        int total=getTotal();
        return to>total?total:to;
    }
    public int getOffset(){
        return (current-1)*limit;
    }
}
