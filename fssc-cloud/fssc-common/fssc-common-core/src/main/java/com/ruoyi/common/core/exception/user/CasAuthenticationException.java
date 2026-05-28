package com.ruoyi.common.core.exception.user;

public class CasAuthenticationException extends UserException {
    private static final long serialVersionUID = 1L;

    public CasAuthenticationException() {
        super("cas.server.err", (Object[])null);
    }
}
