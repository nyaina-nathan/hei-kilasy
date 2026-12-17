package hei.school.submission;

public sealed interface SubmissionDetail
        permits InProgressSubmissionDetail, SubmittedSubmissionDetail, GradedSubmissionDetail {
}
