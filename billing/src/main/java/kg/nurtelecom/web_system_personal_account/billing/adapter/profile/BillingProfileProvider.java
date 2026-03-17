package kg.nurtelecom.web_system_personal_account.billing.adapter.profile;

import java.util.List;

public interface BillingProfileProvider {

    BillingBalance getBalance(String billingAccountId);

    BillingTariff getTariff(String billingAccountId);

    List<BillingActiveService> getActiveServices(String billingAccountId, int limit);

    List<BillingTransaction> getRecentTransactions(String billingAccountId, int limit);
}