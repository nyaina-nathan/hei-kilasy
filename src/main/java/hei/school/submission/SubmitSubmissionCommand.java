package hei.school.submission;

public record SubmitSubmissionCommand(Object studentId, String content, String repoUrl) {
}
