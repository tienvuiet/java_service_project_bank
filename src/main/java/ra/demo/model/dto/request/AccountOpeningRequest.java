package ra.demo.model.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class AccountOpeningRequest {
    @NotBlank(message = "Username khong duoc de trong")
    @Size(min = 3, max = 50, message = "Username phai tu 3 den 50 ky tu")
    private String username;

    @NotBlank(message = "Password khong duoc de trong")
    @Size(min = 6, max = 100, message = "Password phai tu 6 den 100 ky tu")
    private String password;

    @NotBlank(message = "PIN giao dich khong duoc de trong")
    @Pattern(regexp = "^[0-9]{6}$", message = "PIN giao dich phai gom 6 chu so")
    private String transactionPin;

    @Email(message = "Email khong hop le")
    @NotBlank(message = "Email khong duoc de trong")
    private String email;

    @NotBlank(message = "So dien thoai khong duoc de trong")
    @Pattern(regexp = "^(0|\\+84)[0-9]{9}$", message = "So dien thoai khong hop le")
    private String phoneNumber;

    @NotBlank(message = "So CCCD/Passport khong duoc de trong")
    @Size(max = 20, message = "So CCCD/Passport khong duoc vuot qua 20 ky tu")
    private String idNumber;

    @NotBlank(message = "Ho ten khong duoc de trong")
    @Size(max = 100, message = "Ho ten khong duoc vuot qua 100 ky tu")
    private String fullName;

    @NotNull(message = "Ngay sinh khong duoc de trong")
    @Past(message = "Ngay sinh phai la ngay trong qua khu")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dob;

    @NotBlank(message = "Gioi tinh khong duoc de trong")
    @Pattern(regexp = "^(MALE|FEMALE|OTHER)$", message = "Gioi tinh chi chap nhan MALE, FEMALE hoac OTHER")
    private String sex;

    @NotBlank(message = "Dia chi khong duoc de trong")
    @Size(max = 255, message = "Dia chi khong duoc vuot qua 255 ky tu")
    private String address;
}
