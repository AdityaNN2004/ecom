package com.ecom.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@AllArgsConstructor@ToString@Setter
@Getter
@SuppressWarnings("serial")
public class EmailAlreadyExistsException extends Exception {
	public EmailAlreadyExistsException(String msg) {
		super(msg);
	}
}
