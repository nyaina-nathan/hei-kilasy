package hei.school.student;

import com.fasterxml.jackson.annotation.JsonProperty;

public record StudentSummary(
        long id,
        String reference,
        @JsonProperty("full_name") String fullName,
        String email,
        String phone,
        String cohort) {
}
