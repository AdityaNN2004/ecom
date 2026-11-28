package com.ecom.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class UserDto {
	private String id;
	@NotBlank
	private String firstName;
	private String middleName;
	@NotBlank
	private String lastName;
	private String email;
	private String phoneNo;
	private AddressDto address;
}
