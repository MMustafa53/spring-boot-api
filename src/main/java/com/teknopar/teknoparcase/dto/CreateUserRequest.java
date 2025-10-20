package com.teknopar.teknoparcase.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.OffsetDateTime;
import java.util.Set;

@Data
public class CreateUserRequest {
    @Pattern(regexp = "^[1-9]{1}[0-9]{9}[0,2,4,6,8]{1}$", message = "Geçersiz T.C. Kimlik Numarası formatı.")
    private String nationalId;
    private String username;
    private String password;

    @NotBlank(message = "İsim alanı boş olamaz.")
    @Size(min = 2, max = 50, message = "İsim 2 ile 50 karakter arasında olmalıdır.")
    private String firstName;
    @NotBlank(message = "Soyisim alanı boş olamaz.")
    @Size(min = 2, max = 50, message = "İsim 2 ile 50 karakter arasında olmalıdır.")
    private String lastName;

    @Email(message = "Geçerli bir e-posta adresi giriniz.")
    private String email;

    @NotBlank(message = "Telefon alanı boş olamaz.")
    @Size(min = 10, max = 11, message = "10 ile 11 karakter arasında olmalıdır.")
    @Pattern(regexp = "^(0?5\\d{9})$", message = "Geçersiz Telefon Numarası formatı.")
    private String phoneNumber;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
    private Set<String> roles;
}