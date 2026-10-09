package co.karyasetu.dto.request;

import co.karyasetu.model.enums.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegisterRequest {

    @NotBlank(message = "Email zaroori hai")
    @Email(message = "Sahi email format enter karein")
    private String email;

    @NotBlank(message = "Password zaroori hai")
    @Size(min = 6, message = "Password kam se kam 6 characters ka hona chahiye")
    private String password;

    @NotBlank(message = "Full name zaroori hai")
    @Size(max = 120, message = "Name max 120 characters ka ho sakta hai")
    private String fullName;

    private UserRole role;
}
