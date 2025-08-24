package com.finledger.service;

public class Errors {
    public static class NotFound extends RuntimeException {
        public NotFound(String msg) { super(msg); }
    }
    public static class BusinessRule extends RuntimeException {
        public BusinessRule(String msg) { super(msg); }
    }
    public static class Conflict extends RuntimeException {
        public Conflict(String msg) { super(msg); }
    }
}
