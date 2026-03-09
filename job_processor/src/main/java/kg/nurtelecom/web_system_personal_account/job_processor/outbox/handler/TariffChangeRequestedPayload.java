package kg.nurtelecom.web_system_personal_account.job_processor.outbox.handler;

public class TariffChangeRequestedPayload {
    private String ban;
    private String pricePlanId;

    public String getBan() {
        return ban;
    }

    public void setBan(String ban) {
        this.ban = ban;
    }

    public String getPricePlanId() {
        return pricePlanId;
    }

    public void setPricePlanId(String pricePlanId) {
        this.pricePlanId = pricePlanId;
    }
}
