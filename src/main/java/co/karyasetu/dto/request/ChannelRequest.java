package co.karyasetu.dto.request;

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
public class ChannelRequest {

    @NotBlank(message = "Channel name zaroori hai")
    @Size(max = 120, message = "Channel name max 120 characters ka ho sakta hai")
    private String name;
}
