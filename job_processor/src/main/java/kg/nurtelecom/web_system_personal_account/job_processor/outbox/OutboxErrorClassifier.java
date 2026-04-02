package kg.nurtelecom.web_system_personal_account.job_processor.outbox;

import kg.nurtelecom.web_system_personal_account.common.exception.billing.BillingOutboxFailureRules;
import kg.nurtelecom.web_system_personal_account.common.exception.jira.JiraHttpClientException;

public final class OutboxErrorClassifier {

    private OutboxErrorClassifier() {
    }

    public static boolean isPermanent(Throwable throwable) {
        if (throwable == null) {
            return false;
        }

        if (throwable instanceof PermanentOutboxFailure) {
            return true;
        }

        if (throwable instanceof JiraHttpClientException jiraEx) {
            return jiraEx.isPermanent();
        }

        if (throwable instanceof Exception ex) {
            return BillingOutboxFailureRules.isPermanentOutboxFailure(ex);
        }

        return false;
    }
}
