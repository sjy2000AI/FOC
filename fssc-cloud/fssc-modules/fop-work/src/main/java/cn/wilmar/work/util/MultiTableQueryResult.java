package cn.wilmar.work.util;

public class MultiTableQueryResult {
    private boolean exist;
    private String procType;

    public MultiTableQueryResult(boolean exist, String procType) {
        this.exist = exist;
        this.procType = procType;
    }

    public boolean isExist() {
        return exist;
    }

    public String getProcType() {
        return procType;
    }
}
