package com.project.library.user.internal.dto.request;

import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.util.Set;

public record UpdateUserRequest(
        @NotBlank(message = "Email không được để trống")
        @Email(message = "Email không đúng định dạng")
        String email,
        @NotBlank(message = "Họ và tên không được để trống")
        @Size(max = 255, message = "Họ và tên không được vượt quá 255 ký tự")
        String fullName,
        @NotBlank(message = "Số điện thoại không được để trống")
        @Pattern(regexp = "^(0|\\+84)[3|5|7|8|9][0-9]{8}$", message = "Số điện thoại không đúng định dạng Việt Nam")
        String phoneNumber,
        @NotBlank(message = "Số CCCD/CMND không được để trống")
        @Pattern(regexp = "^[0-9]{12}$", message = "Số CCCD phải bao gồm đúng 12 chữ số")
        String identityNumber,
        @NotNull(message = "Ngày sinh không được để trống")
        @Past(message = "Ngày sinh phải là một ngày trong quá khứ")
        LocalDate dateOfBirth,
        @Size(max = 1000, message = "Địa chỉ không được vượt quá 1000 ký tự")
        String address,
        @NotEmpty(message = "Danh sách Role không được để trống")
        Set<String> roles
) {
}
