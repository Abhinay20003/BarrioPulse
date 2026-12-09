package org.chieac.barriopulse.exception;

public class DuplicateEmailException extends RuntimeException {
	private static final long serialVersionUID = 1L;
    public DuplicateEmailException(String message) {
    	
        super(message);
    }
}